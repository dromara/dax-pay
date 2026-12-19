package cn.daxpay.open.payment.merchant.service.trade;

import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.trade.record.convert.PayCallbackRecordConvert;
import cn.daxpay.open.payment.trade.record.dao.PayCallbackRecordManager;
import cn.daxpay.open.payment.trade.record.entity.PayCallbackRecord;
import cn.daxpay.open.payment.trade.record.param.PayCallbackRecordQuery;
import cn.daxpay.open.payment.trade.record.result.PayCallbackRecordResult;
import cn.daxpay.open.platform.capability.auth.exception.RouterCheckException;
import cn.daxpay.open.platform.capability.auth.util.SecurityUtil;
import cn.daxpay.open.platform.common.i18n.util.I18nUtil;
import cn.daxpay.open.payment.trade.record.service.TradeBizLocator;
import cn.daxpay.open.platform.common.translate.service.TransService;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.code.PermCodes;
import cn.daxpay.open.platform.core.entity.UserDetail;
import cn.daxpay.open.platform.core.enums.pay.notice.CallbackStatusEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import cn.daxpay.open.platform.iam.service.upms.UserRolePremService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/// # 通道入站回调记录(商户端)
///
/// 强制按 [PaymentContext#getMchNo] 过滤；行级隔离另由 TenantLine 兜底。
/// 原始回调报文(notifyInfo)/冗余字段不下发, 异常状态错误信息受控化, 详见 [#sanitizeForMerchant]。
/// 报文改由独立端点 [#getNotifyInfo] 按商户角色权限码 `trade:callback-record:notify` 按需返回,
/// 详情仅回填 `notifyViewable`(反转 07-25 商户端不下发原始报文的口径变更, 由商户角色权限码控制)。
@Slf4j
@Service
@RequiredArgsConstructor
public class MchPayCallbackRecordService {

    /// 商户端查看原始报文的完整权限码
    private static final String NOTIFY_PERM_CODE =
            PermCodes.Trade.CallbackRecord.MENU + ":" + PermCodes.Action.NOTIFY;

    private final PaymentContext paymentContext;
    private final PayCallbackRecordManager callbackRecordManager;
    private final TransService transService;
    private final TradeBizLocator tradeBizLocator;
    private final UserRolePremService userRolePremService;

    /// 分页查询
    public PageResult<PayCallbackRecordResult> page(PageParam pageParam, PayCallbackRecordQuery query) {
        forceMchNo(query);
        Page<PayCallbackRecord> page = callbackRecordManager.page(pageParam, query);
        var records = page.getRecords().stream()
                .map(PayCallbackRecordConvert.CONVERT::toResultWithErrorMsg)
                .toList();
        tradeBizLocator.fillCallbacks(records);
        // 翻译通道商户名称等 @Trans 字段(与运营端对齐), 须在裁剪前执行
        transService.translate(records);
        // 原始报文/冗余字段裁剪, 异常状态错误信息受控化
        var sanitized = records.stream()
                .map(this::sanitizeForMerchant)
                .toList();
        // 支付和退款详情也复用分页结果，批量回填权限标志，报文仍只通过独立接口返回
        if (!sanitized.isEmpty()) {
            boolean viewable = hasNotifyPermission();
            sanitized.forEach(record -> record.setNotifyViewable(viewable));
        }
        return new PageResult<PayCallbackRecordResult>()
                .setRecords(sanitized)
                .setTotal(page.getTotal())
                .setSize(page.getSize())
                .setCurrent(page.getCurrent());
    }

    /// 详情
    public PayCallbackRecordResult findById(Long id) {
        String mchNo = requireMchNo();
        PayCallbackRecord record = callbackRecordManager.findByIdAndMchNo(id, mchNo)
                .orElseThrow(() -> new DataNotExistException("error.payment.order.callbackRecordNotExist"));
        PayCallbackRecordResult result = PayCallbackRecordConvert.CONVERT.toResultWithErrorMsg(record);
        tradeBizLocator.fillCallbacks(List.of(result));
        // 翻译通道商户名称等 @Trans 字段(与运营端对齐), 须在裁剪前执行
        transService.translate(result);
        PayCallbackRecordResult sanitized = sanitizeForMerchant(result);
        // 详情仅回填报文可见标志, 报文本体经 [#getNotifyInfo] 按权限按需获取
        sanitized.setNotifyViewable(this.hasNotifyPermission());
        return sanitized;
    }

    /// 回调原始报文(独立权限点)
    ///
    /// 反转 07-25 商户端不下发原始报文的口径变更: 由商户角色权限码 `trade:callback-record:notify`
    /// 控制, 仅返回报文字段本身; 强制按当前商户过滤, 越权访问按记录不存在处理。
    public String getNotifyInfo(Long id) {
        String mchNo = requireMchNo();
        if (!this.hasNotifyPermission()) {
            // 无报文查看权限
            throw new RouterCheckException();
        }
        PayCallbackRecord record = callbackRecordManager.findByIdAndMchNo(id, mchNo)
                .orElseThrow(() -> new DataNotExistException("error.payment.order.callbackRecordNotExist"));
        return record.getNotifyInfo() == null ? "" : record.getNotifyInfo();
    }

    /// 当前操作员是否持有商户端回调报文权限码
    boolean hasNotifyPermission() {
        return SecurityUtil.getCurrentUser()
                .map(UserDetail::getId)
                .map(userRolePremService::findAllCodesByUser)
                .map(codes -> codes.contains(NOTIFY_PERM_CODE))
                .orElse(false);
    }

    /// 商户端字段裁剪: 原始报文/冗余字段不下发, 异常状态错误信息受控化
    private PayCallbackRecordResult sanitizeForMerchant(PayCallbackRecordResult result) {
        // 原始回调报文含买家PII/通道签名/请求头等, 不下发
        result.setNotifyInfo(null);
        // 冗余字段不下发(最小披露原则); mchNo 在父类单独赋值, 避免链式返回类型陷阱
        result.setMchName(null);
        result.setAppId(null);
        result.setMchNo(null);
        // 异常状态错误信息可能含内部堆栈/路径, 替换为受控文案
        if (CallbackStatusEnum.EXCEPTION.getCode().equals(result.getStatus())) {
            result.setErrorMsg(I18nUtil.get("pay.error.callback.abnormal"));
        }
        return result;
    }

    private void forceMchNo(PayCallbackRecordQuery query) {
        query.setMchNo(requireMchNo());
    }

    private String requireMchNo() {
        String mchNo = paymentContext.getMchNo();
        if (Objects.isNull(mchNo) || mchNo.isBlank()) {
            // 商户: 数据错误未发现商户号
            throw new BizInfoException(CommonCode.FAIL_CODE, "error.payment.merchant.dataErrorNoMchNo");
        }
        return mchNo;
    }
}
