package cn.daxpay.open.payment.merchant.service.appinfo;

import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.enums.client.ClientEnum;
import cn.daxpay.open.platform.core.enums.merchant.MchAppStatusEnum;
import cn.daxpay.open.platform.common.i18n.util.I18nUtil;
import cn.daxpay.open.platform.common.mybatisplus.util.MpUtil;
import cn.daxpay.open.platform.core.exception.BizException;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.daxpay.open.platform.core.rest.dto.LabelValue;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import cn.daxpay.open.platform.iam.service.client.ClientCodeService;
import cn.daxpay.open.platform.core.exception.config.ConfigErrorException;
import cn.daxpay.open.platform.core.exception.config.ConfigNotExistException;
import cn.daxpay.open.payment.common.context.PaymentContext;
import cn.daxpay.open.payment.merchant.convert.appinfo.MchAppInfoConvert;
import cn.daxpay.open.payment.merchant.dao.appinfo.MchAppInfoManager;
import cn.daxpay.open.payment.merchant.dao.info.MerchantInfoManager;
import cn.daxpay.open.payment.merchant.entity.appinfo.MchAppInfo;
import cn.daxpay.open.payment.merchant.service.channel.UnsettledBusinessGuard;
import cn.daxpay.open.payment.merchant.entity.info.MerchantInfo;
import cn.daxpay.open.payment.merchant.param.appinfo.MchAppInfoParam;
import cn.daxpay.open.payment.merchant.param.appinfo.MchAppInfoQuery;
import cn.daxpay.open.payment.merchant.result.appinfo.MchAppInfoResult;
import cn.daxpay.open.payment.merchant.result.appinfo.MchAppOptionResult;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/// # 商户应用信息管理
///
@Slf4j
@Service
@RequiredArgsConstructor
public class MchAppInfoService {
    private final UnsettledBusinessGuard unsettledBusinessGuard;

    private final MerchantInfoManager merchantInfoManager;

    private final MchAppInfoManager mchAppInfoManager;

    private final ClientCodeService clientCodeService;

    private final PaymentContext paymentContext;

    /// 添加应用
    ///
    /// 首应用自动设为默认(与 [MchStoreInfoService#add] 对齐);
    /// 显式 `defaultApp=true` 也会设为默认(同商户至多一个, 由 [setDefault] 内部 clearDefault 保证)。
    @Transactional(rollbackFor = Exception.class)
    public void add(MchAppInfoParam param) {
        String mchNo;
        if (clientCodeService.getClientCode().equals(ClientEnum.MERCHANT.getCode())) {
            mchNo = paymentContext.getMchNo();
        } else {
            mchNo = param.getMchNo();
        }
        if (Objects.isNull(mchNo)) {
            // 商户: 数据错误，未发现商户号
            throw new BizInfoException(CommonCode.FAIL_CODE, "error.payment.merchant.dataErrorNoMchNo");
        }
        MerchantInfo merchant = merchantInfoManager.findByMchNo(mchNo)
                // 商户: 商户不存在
                .orElseThrow(() -> new BizException(CommonCode.FAIL_CODE, "error.payment.merchant.mchNotExist"));
        param.setMchNo(mchNo);
        // 首应用或显式 defaultApp: 设为默认(同商户仅一个)
        boolean firstApp = !mchAppInfoManager.existsByMchNo(mchNo);
        boolean wantDefault = firstApp || param.isDefaultApp();
        // 先按非默认入库, 通过 setDefault 保证同商户唯一(避免并发直插默认)
        param.setDefaultApp(false);
        MchAppInfo entity = MchAppInfoConvert.CONVERT.toEntity(param);
        // 生成应用号
        entity.setAppId(this.generateAppId());
        entity.setMchNo(mchNo);
        mchAppInfoManager.save(entity);
        if (wantDefault) {
            this.setDefault(entity.getId());
        }
    }

    /// 为商户创建默认应用（启用 + defaultApp=true；名称按当前请求语言生成）
    ///
    /// @param mchNo         商户号
    /// @param mchShortName  商户简称（用于生成默认应用名）
    public void createDefaultApp(String mchNo, String mchShortName) {
        MchAppInfo mchApp = new MchAppInfo();
        // 默认应用名称（payment.merchant.defaultAppName，{0}=商户简称）
        mchApp.setAppName(I18nUtil.get("payment.merchant.defaultAppName", mchShortName));
        mchApp.setDefaultApp(true);
        mchApp.setStatus(MchAppStatusEnum.ENABLE.getCode());
        mchApp.setAppId(this.generateAppId());
        // 运营端创建无 PaymentContext，必须显式写 mchNo
        mchApp.setMchNo(mchNo);
        mchAppInfoManager.save(mchApp);
    }

    /// 修改
    @Transactional(rollbackFor = Exception.class)
    public void update(MchAppInfoParam param) {
        var mchApp = mchAppInfoManager.findById(param.getId())
                // 商户: 商户应用不存在
                .orElseThrow(() -> new ConfigNotExistException("error.payment.merchant.mchAppNotFound"));
        boolean defaultApp = mchApp.isDefaultApp();
        this.checkApp(mchApp);
        MchAppInfoConvert.CONVERT.copy(param, mchApp);
        mchAppInfoManager.updateById(mchApp);
        if (!Objects.equals(defaultApp, param.isDefaultApp())) {
            if (param.isDefaultApp()) {
                this.setDefault(mchApp.getId());
            } else {
                this.clearDefault(mchApp.getId());
            }
        }
    }

    /// 更新应用码牌默认分账开关
    ///
    /// 按应用号定位后只 set allocation 单字段(lambdaUpdate 定向更新),
    /// 不走整实体 updateById, 避免覆盖同应用其它字段的并发修改。
    @Transactional(rollbackFor = Exception.class)
    public void updateAllocation(String appId, Boolean allocation) {
        MchAppInfo mchApp = mchAppInfoManager.findByAppId(appId)
                // 商户: 商户应用不存在
                .orElseThrow(() -> new DataNotExistException("error.payment.merchant.mchAppNotFound"));
        this.checkApp(mchApp);
        mchAppInfoManager.lambdaUpdate()
                .eq(MchAppInfo::getId, mchApp.getId())
                .set(MchAppInfo::isAllocation, allocation)
                .update();
    }

    /// 设为默认
    @Transactional(rollbackFor = Exception.class)
    public void setDefault(Long id) {
        // 先清除默认应用
        MchAppInfo mchApp = mchAppInfoManager.findById(id)
                // 商户: 商户应用不存在
                .orElseThrow(() -> new DataNotExistException("error.payment.merchant.mchAppNotFound"));
        mchAppInfoManager.clearDefault(mchApp.getMchNo());
        // 已经更新, 需要重新查询
        mchApp = mchAppInfoManager.findById(id)
                // 商户: 商户应用不存在
                .orElseThrow(() -> new DataNotExistException("error.payment.merchant.mchAppNotFound"));
        mchApp.setDefaultApp(true);
        mchAppInfoManager.updateById(mchApp);
    }

    /// 清除默认配置
    @Transactional(rollbackFor = Exception.class)
    public void clearDefault(Long id) {
        MchAppInfo mchApp = mchAppInfoManager.findById(id)
                // 商户: 商户应用不存在
                .orElseThrow(() -> new DataNotExistException("error.payment.merchant.mchAppNotFound"));
        mchApp.setDefaultApp(false);
        mchAppInfoManager.updateById(mchApp);
    }

    /// 分页
    public PageResult<MchAppInfoResult> page(PageParam pageParam, MchAppInfoQuery query) {
        return MpUtil.toPageResult(mchAppInfoManager.page(pageParam, query));
    }

    /// 商户应用下拉选项(远程搜索)
    ///
    /// 供统一应用选择器使用: 关键字同时匹配应用号/应用名称, 只返回识别所需最小字段。
    /// 商户端强制登录态商户号(缺失直接拒绝), 运营端采用入参(可空=跨商户)。
    /// limit 为单次返回上限, 超出 1~50 时夹紧到边界, 防止一次拖全表。
    /// 按创建时间倒序 + 主键倒序兜底, 保证同批次内排序稳定; 返回 total 供前端展示匹配总数。
    public PageResult<MchAppOptionResult> options(String keyword, String mchNo,
                                                  boolean includeDisabled, Integer limit) {
        mchNo = this.resolveOptionsMchNo(mchNo);
        int size = limit == null ? 20 : Math.min(Math.max(limit, 1), 50);
        String kw = StrUtil.trimToNull(keyword);
        LambdaQueryWrapper<MchAppInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StrUtil.isNotBlank(mchNo), MchAppInfo::getMchNo, mchNo)
                .eq(!includeDisabled, MchAppInfo::getStatus, MchAppStatusEnum.ENABLE.getCode());
        if (kw != null) {
            wrapper.and(w -> w.like(MchAppInfo::getAppId, kw)
                    .or().like(MchAppInfo::getAppName, kw));
        }
        wrapper.orderByDesc(MchAppInfo::getCreateTime)
                .orderByDesc(MchAppInfo::getId);
        Page<MchAppInfo> page = new Page<>(1, size);
        page.setSearchCount(true);
        mchAppInfoManager.page(page, wrapper);
        List<MchAppOptionResult> records = page.getRecords().stream()
                .map(app -> new MchAppOptionResult()
                        .setAppId(app.getAppId())
                        .setAppName(app.getAppName())
                        .setMchNo(app.getMchNo())
                        .setStatus(app.getStatus())
                        .setDefaultApp(app.isDefaultApp()))
                .collect(Collectors.toList());
        return new PageResult<MchAppOptionResult>()
                .setRecords(records)
                .setTotal(page.getTotal())
                .setSize(size)
                .setCurrent(1);
    }

    /// 下拉选项商户号解析: 商户端强制登录态商户号(缺失直接拒绝), 运营端采用入参(可空=跨商户)
    private String resolveOptionsMchNo(String paramMchNo) {
        if (!clientCodeService.getClientCode().equals(ClientEnum.MERCHANT.getCode())) {
            return paramMchNo;
        }
        String mchNo = paymentContext.getMchNo();
        if (StrUtil.isBlank(mchNo)) {
            // 商户: 商户上下文未装载, 无法进行数据隔离查询
            throw new BizInfoException(CommonCode.FAIL_CODE, "pay.error.assist.mchContextMissing");
        }
        return mchNo;
    }

    /// 商户应用列表
    public List<MchAppInfoResult> list() {
        String mchNo = paymentContext.getMchNo();
        return mchAppInfoManager.findAllByMchNo(mchNo).stream()
                .map(MchAppInfo::toResult)
                .collect(Collectors.toList());
    }

    /// 根据应用AppId获取应用详情
    public MchAppInfoResult findByAppId(String appId) {
        MchAppInfo mchApp = mchAppInfoManager.findByAppId(appId)
                // 商户: 商户应用不存在
                .orElseThrow(() -> new DataNotExistException("error.payment.merchant.mchAppNotFound"));
        this.checkApp(mchApp);
        return mchApp.toResult();
    }

    /// 获取单条
    public MchAppInfoResult findById(Long id) {
        var mchApp = mchAppInfoManager.findById(id)
                // 商户: 商户应用不存在
                .orElseThrow(() -> new ConfigNotExistException("error.payment.merchant.mchAppNotFound"));
        this.checkApp(mchApp);
        return mchApp.toResult();
    }

    /// 启用应用列表(仅返回启用状态, 下拉选择器用)
    ///
    /// 运营端需显式传 mchNo, 商户端由登录态绑定。
    public List<MchAppInfoResult> enableList(String mchNo) {
        if (clientCodeService.getClientCode().equals(ClientEnum.MERCHANT.getCode())) {
            mchNo = paymentContext.getMchNo();
        }
        return mchAppInfoManager.findEnableByMchNo(mchNo).stream()
                .map(MchAppInfo::toResult)
                .collect(Collectors.toList());
    }

    /// 下拉列表, 仅返回启用状态的应用
    public List<LabelValue> dropdown(String mchNo) {
        if (clientCodeService.getClientCode().equals(ClientEnum.MERCHANT.getCode())) {
            mchNo = paymentContext.getMchNo();
        }
        return mchAppInfoManager.findEnableByMchNo(mchNo).stream()
                .map(o -> new LabelValue(o.getAppName(), o.getAppId()))
                .collect(Collectors.toList());
    }

    /// 删除
    ///
    /// 默认应用禁止删除(与 [MchStoreInfoService#delete] 对齐), 需先调用 [setDefault] 转交默认标记。
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        MchAppInfo mchApp = mchAppInfoManager.lambdaQuery().eq(MchAppInfo::getId, id).last("FOR UPDATE").oneOpt()
                // 商户: 商户应用不存在
                .orElseThrow(() -> new ConfigNotExistException("error.payment.merchant.mchAppNotFound"));
        this.checkApp(mchApp);
        if (mchApp.isDefaultApp()) {
            // 商户: 默认应用不可删除, 请先转交默认标记
            throw new BizInfoException(CommonCode.FAIL_CODE, "error.payment.merchant.defaultAppCannotDelete");
        }
        unsettledBusinessGuard.checkApp(mchApp.getMchNo(), mchApp.getAppId());
        mchAppInfoManager.deleteById(id);
    }

    /// 生成应用号
    public String generateAppId() {
        String appId = "A" + RandomUtil.randomNumbers(16);
        for (int i = 0; i < 10; i++) {
            if (!mchAppInfoManager.existsByAppId(appId)) {
                return appId;
            }
            appId = "A" + RandomUtil.randomNumbers(16);
        }
        // 商户: 应用号生成失败
        throw new BizException(CommonCode.FAIL_CODE, "error.payment.merchant.appNoGenFailed");
    }

    /// 如果和商户不匹配, 抛出错误
    public void checkApp(MchAppInfo mchApp) {
        if (clientCodeService.getClientCode().equals(ClientEnum.MERCHANT.getCode())) {
            if (!mchApp.getMchNo().equals(paymentContext.getMchNo())) {
                // 商户: 商户应用不匹配
                throw new ConfigErrorException("error.payment.merchant.mchAppNoMatch");
            }
        }
    }
}
