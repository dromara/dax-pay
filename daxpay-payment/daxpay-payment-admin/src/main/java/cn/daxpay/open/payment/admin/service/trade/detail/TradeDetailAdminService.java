package cn.daxpay.open.payment.admin.service.trade.detail;

import cn.daxpay.open.payment.admin.service.trade.AbnormalOrderAdminService;
import cn.daxpay.open.payment.admin.service.trade.AllocAdminService;
import cn.daxpay.open.payment.admin.service.trade.ComplaintAdminService;
import cn.daxpay.open.payment.admin.service.trade.FundFlowAdminService;
import cn.daxpay.open.payment.admin.service.trade.GatewayPayOrderAdminService;
import cn.daxpay.open.payment.admin.service.trade.MchNoticeAdminService;
import cn.daxpay.open.payment.admin.service.trade.NormalPayOrderAdminService;
import cn.daxpay.open.payment.admin.service.trade.PayCallbackRecordAdminService;
import cn.daxpay.open.payment.admin.service.trade.PayTradeAdminService;
import cn.daxpay.open.payment.admin.service.trade.RefundOrderAdminService;
import cn.daxpay.open.payment.trade.abnormal.param.AbnormalOrderQuery;
import cn.daxpay.open.payment.trade.abnormal.result.AbnormalOrderResult;
import cn.daxpay.open.payment.trade.alloc.param.AllocOrderQuery;
import cn.daxpay.open.payment.trade.alloc.result.AllocOrderResult;
import cn.daxpay.open.payment.trade.alloc.service.AllocOrderResultAssembler;
import cn.daxpay.open.payment.trade.complaint.param.ComplaintQuery;
import cn.daxpay.open.payment.trade.enums.PayTradeTypeEnum;
import cn.daxpay.open.payment.trade.flow.param.FundFlowQuery;
import cn.daxpay.open.payment.trade.flow.result.FundFlowResult;
import cn.daxpay.open.payment.trade.notice.param.MchNoticeTaskQuery;
import cn.daxpay.open.payment.trade.notice.result.MchNoticeTaskResult;
import cn.daxpay.open.payment.trade.order.dao.GatewayPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.NormalPayOrderManager;
import cn.daxpay.open.payment.trade.order.dao.PayTradeManager;
import cn.daxpay.open.payment.trade.order.entity.GatewayPayOrder;
import cn.daxpay.open.payment.trade.order.entity.NormalPayOrder;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.order.param.RefundOrderQuery;
import cn.daxpay.open.payment.trade.order.result.GatewayPayOrderResult;
import cn.daxpay.open.payment.trade.order.result.NormalPayOrderResult;
import cn.daxpay.open.payment.trade.order.result.PayOrderBriefResult;
import cn.daxpay.open.payment.trade.order.result.PayOrderDetailResult;
import cn.daxpay.open.payment.trade.runtime.service.close.CloseRetryService;
import cn.daxpay.open.payment.trade.order.result.RefundOrderDetailResult;
import cn.daxpay.open.payment.trade.order.result.RefundOrderResult;
import cn.daxpay.open.payment.trade.record.param.PayCallbackRecordQuery;
import cn.daxpay.open.payment.trade.record.result.PayCallbackRecordResult;
import cn.daxpay.open.platform.capability.auth.util.SecurityUtil;
import cn.daxpay.open.platform.core.code.PermCodes;
import cn.daxpay.open.platform.core.entity.UserDetail;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.result.BaseResult;
import cn.daxpay.open.platform.iam.service.upms.UserRolePremService;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/// # 交易详情聚合服务(运营端)
///
/// 支付/退款详情独立路由页的聚合装配: 主单 + 资金交易 + 退款/分账/资金流水/通道回调/商户通知/异常单/投诉工单。
/// 组装全部复用本模块既有服务(转换/商户名称翻译随服务一并完成), 不落 core 避免端模块依赖倒挂。
///
/// 分节权限: 完整权限码 = `menuCode:view`(拼接规则见 [cn.daxpay.open.platform.core.util.PermCodeUtil]),
/// 一次性取当前用户全量权限码后逐节判断; 未通过的分节返回空列表且不登记进 permittedSections。
/// 超管([UserDetail#isAdmin])直接全通过(与 [UserRolePremService#findAllCodesByUser] 的超管全量码口径一致)。
/// 各分节单次最多 50 条、创建时间倒序(详情页只做展示)。
@Service
@RequiredArgsConstructor
public class TradeDetailAdminService {

    /// 分节返回条数上限(详情页只做展示)
    private static final int SECTION_LIMIT = 50;

    /// 分节标识: 资金交易
    private static final String SECTION_TRADE = "trade";

    /// 分节标识: 退款
    private static final String SECTION_REFUND = "refund";

    /// 分节标识: 分账
    private static final String SECTION_ALLOC = "alloc";

    /// 分节标识: 资金流水
    private static final String SECTION_FUND_FLOW = "fundFlow";

    /// 分节标识: 通道回调
    private static final String SECTION_CALLBACK = "callback";

    /// 分节标识: 商户通知
    private static final String SECTION_NOTICE = "notice";

    /// 分节标识: 异常单
    private static final String SECTION_ABNORMAL = "abnormal";

    /// 分节标识: 投诉
    private static final String SECTION_COMPLAINT = "complaint";

    /// 分节 → 所需完整权限码(menuCode:view)
    private static final Map<String, String> SECTION_PERMISSION_CODES = Map.of(
            SECTION_TRADE, PermCodes.Trade.Fund.MENU + ":" + PermCodes.Action.VIEW,
            SECTION_REFUND, PermCodes.Trade.Refund.MENU + ":" + PermCodes.Action.VIEW,
            SECTION_ALLOC, PermCodes.Trade.Alloc.MENU + ":" + PermCodes.Action.VIEW,
            SECTION_FUND_FLOW, PermCodes.Trade.FundFlow.MENU + ":" + PermCodes.Action.VIEW,
            SECTION_CALLBACK, PermCodes.Trade.CallbackRecord.MENU + ":" + PermCodes.Action.VIEW,
            SECTION_NOTICE, PermCodes.Trade.Notice.MENU + ":" + PermCodes.Action.VIEW,
            SECTION_ABNORMAL, PermCodes.Trade.AbnormalOrder.MENU + ":" + PermCodes.Action.VIEW,
            SECTION_COMPLAINT, PermCodes.Trade.Complaint.MENU + ":" + PermCodes.Action.VIEW);

    private final NormalPayOrderAdminService normalPayOrderAdminService;
    private final GatewayPayOrderAdminService gatewayPayOrderAdminService;
    private final RefundOrderAdminService refundOrderAdminService;
    private final PayTradeAdminService payTradeAdminService;
    private final AllocAdminService allocAdminService;
    private final FundFlowAdminService fundFlowAdminService;
    private final PayCallbackRecordAdminService payCallbackRecordAdminService;
    private final MchNoticeAdminService mchNoticeAdminService;
    private final AbnormalOrderAdminService abnormalOrderAdminService;
    private final ComplaintAdminService complaintAdminService;

    private final PayTradeManager payTradeManager;
    private final CloseRetryService closeRetryService;
    private final NormalPayOrderManager normalPayOrderManager;
    private final GatewayPayOrderManager gatewayPayOrderManager;
    private final AllocOrderResultAssembler allocOrderResultAssembler;

    private final UserRolePremService userRolePremService;

    /// 普通支付单聚合详情
    public PayOrderDetailResult normalPayDetail(Long id) {
        NormalPayOrderResult order = normalPayOrderAdminService.findById(id);
        PayOrderDetailResult detail = new PayOrderDetailResult()
                .setOrderType(PayTradeTypeEnum.NORMAL.getCode())
                .setNormalOrder(order);
        // 容器与资金交易 1:1(trade_type 区分形态), 未建交易或无交易时为空
        PayTrade trade = payTradeManager.findByContainerId(id, PayTradeTypeEnum.NORMAL.getCode()).orElse(null);
        this.fillPaySections(detail, order.getOrderNo(), trade);
        return detail;
    }

    /// 网关支付单聚合详情
    public PayOrderDetailResult gatewayPayDetail(Long id) {
        GatewayPayOrderResult order = gatewayPayOrderAdminService.findById(id);
        PayOrderDetailResult detail = new PayOrderDetailResult()
                .setOrderType(PayTradeTypeEnum.GATEWAY.getCode())
                .setGatewayOrder(order);
        // 网关单未支付时无交易(trade=null), 资金类分节全部为空
        PayTrade trade = payTradeManager.findByContainerId(id, PayTradeTypeEnum.GATEWAY.getCode()).orElse(null);
        this.fillPaySections(detail, order.getOrderNo(), trade);
        return detail;
    }

    /// 退款单聚合详情(含原支付交易与原支付单摘要)
    public RefundOrderDetailResult refundDetail(Long id) {
        RefundOrderResult refund = refundOrderAdminService.findById(id);
        RefundOrderDetailResult detail = new RefundOrderDetailResult().setRefund(refund);
        Set<String> permittedCodes = this.currentPermittedCodes();
        List<String> permittedSections = new ArrayList<>();

        // 原支付资金交易 + 原支付单摘要(同一分节权限)
        boolean tradePermitted = this.permitted(permittedCodes, SECTION_TRADE);
        if (tradePermitted) {
            permittedSections.add(SECTION_TRADE);
            PayTrade trade = StrUtil.isBlank(refund.getTradeNo())
                    ? null
                    : payTradeManager.findByTradeNo(refund.getTradeNo()).orElse(null);
            if (trade != null) {
                detail.setTrade(payTradeAdminService.findById(trade.getId()));
                detail.setOrder(this.buildOrderBrief(trade));
            }
        }

        // 退款回调落在 pay_callback_record.trade_no = refundNo
        if (this.permitted(permittedCodes, SECTION_CALLBACK)) {
            permittedSections.add(SECTION_CALLBACK);
            PayCallbackRecordQuery callbackQuery = new PayCallbackRecordQuery().setTradeNo(refund.getRefundNo());
            detail.setCallbacks(payCallbackRecordAdminService.page(this.sectionPage(), callbackQuery).getRecords());
        }

        // 退款通知任务的 bizNo = refundNo
        if (this.permitted(permittedCodes, SECTION_NOTICE)) {
            permittedSections.add(SECTION_NOTICE);
            MchNoticeTaskQuery noticeQuery = new MchNoticeTaskQuery().setBizNo(refund.getRefundNo());
            detail.setNotices(mchNoticeAdminService.pageTask(this.sectionPage(), noticeQuery).getRecords());
        }

        detail.setPermittedSections(permittedSections);
        return detail;
    }

    /// 填充支付单的关联分节(逐节判权, 未通过的不查询不登记)
    private void fillPaySections(PayOrderDetailResult detail, String orderNo, PayTrade trade) {
        Set<String> permittedCodes = this.currentPermittedCodes();
        List<String> permittedSections = new ArrayList<>();
        String tradeNo = trade == null ? null : trade.getTradeNo();

        // 资金交易
        boolean tradePermitted = this.permitted(permittedCodes, SECTION_TRADE);
        if (tradePermitted) {
            permittedSections.add(SECTION_TRADE);
            if (trade != null) {
                detail.setTrade(payTradeAdminService.findById(trade.getId()));
                detail.setCloseRetry(closeRetryService.describe(trade));
            }
        }

        // 退款(退款按原支付 tradeNo 关联; 后续回调/通知按各退款单号二次查询)
        boolean refundPermitted = this.permitted(permittedCodes, SECTION_REFUND);
        List<RefundOrderResult> refunds = List.of();
        if (refundPermitted) {
            permittedSections.add(SECTION_REFUND);
            if (tradeNo != null) {
                refunds = refundOrderAdminService.page(this.sectionPage(),
                        new RefundOrderQuery().setTradeNo(tradeNo)).getRecords();
                detail.setRefunds(refunds);
            }
        }

        // 分账(聚合详情内嵌明细列表, 按当前页非空 allocNo 批量回填避免 N+1)
        boolean allocPermitted = this.permitted(permittedCodes, SECTION_ALLOC);
        if (allocPermitted) {
            permittedSections.add(SECTION_ALLOC);
            if (tradePermitted && trade != null && trade.getAllocStatus() != null) {
                allocOrderResultAssembler.fillCapabilities(detail, trade.getChannel());
            }
            if (tradeNo != null) {
                List<AllocOrderResult> allocs = allocAdminService.page(this.sectionPage(),
                        new AllocOrderQuery().setTradeNo(tradeNo)).getRecords();
                allocOrderResultAssembler.fillDetails(allocs);
                detail.setAllocs(allocs);
            }
        }

        // 资金流水(支付与退款流水均按原支付 tradeNo 关联)
        boolean fundFlowPermitted = this.permitted(permittedCodes, SECTION_FUND_FLOW);
        if (fundFlowPermitted) {
            permittedSections.add(SECTION_FUND_FLOW);
            if (tradeNo != null) {
                detail.setFundFlows(fundFlowAdminService.page(this.sectionPage(),
                        new FundFlowQuery().setTradeNo(tradeNo)).getRecords());
            }
        }

        // 通道回调 = 支付回调(tradeNo) + 各退款单回调(refundNo), 合并后按创建时间倒序截断
        boolean callbackPermitted = this.permitted(permittedCodes, SECTION_CALLBACK);
        if (callbackPermitted) {
            permittedSections.add(SECTION_CALLBACK);
            if (tradeNo != null) {
                detail.setCallbacks(this.collectCallbacks(tradeNo, refunds));
            }
        }

        // 商户通知 = 支付通知(orderNo) + 各退款单通知(refundNo)
        boolean noticePermitted = this.permitted(permittedCodes, SECTION_NOTICE);
        if (noticePermitted) {
            permittedSections.add(SECTION_NOTICE);
            if (tradeNo != null) {
                detail.setNotices(this.collectNotices(orderNo, refunds));
            }
        }

        // 异常单
        boolean abnormalPermitted = this.permitted(permittedCodes, SECTION_ABNORMAL);
        if (abnormalPermitted) {
            permittedSections.add(SECTION_ABNORMAL);
            if (tradeNo != null) {
                detail.setAbnormalOrders(abnormalOrderAdminService.page(this.sectionPage(),
                        new AbnormalOrderQuery().setTradeNo(tradeNo)).getRecords());
            }
        }

        // 投诉工单(同步时按交易号反查回填 tradeNo, 详情按精确匹配关联)
        boolean complaintPermitted = this.permitted(permittedCodes, SECTION_COMPLAINT);
        if (complaintPermitted) {
            permittedSections.add(SECTION_COMPLAINT);
            if (tradeNo != null) {
                detail.setComplaints(complaintAdminService.page(this.sectionPage(),
                        new ComplaintQuery().setTradeNoEq(tradeNo)).getRecords());
            }
        }

        detail.setPermittedSections(permittedSections);
    }

    /// 收集支付回调与各退款单回调, 合并后按创建时间倒序截断
    private List<PayCallbackRecordResult> collectCallbacks(String tradeNo, List<RefundOrderResult> refunds) {
        List<PayCallbackRecordResult> records = new ArrayList<>();
        records.addAll(payCallbackRecordAdminService.page(this.sectionPage(),
                new PayCallbackRecordQuery().setTradeNo(tradeNo)).getRecords());
        for (RefundOrderResult refund : refunds) {
            records.addAll(payCallbackRecordAdminService.page(this.sectionPage(),
                    new PayCallbackRecordQuery().setTradeNo(refund.getRefundNo())).getRecords());
        }
        return this.latest(records);
    }

    /// 收集支付通知与各退款单通知(bizNo=orderNo / refundNo), 合并后按创建时间倒序截断
    private List<MchNoticeTaskResult> collectNotices(String orderNo, List<RefundOrderResult> refunds) {
        List<MchNoticeTaskResult> records = new ArrayList<>(mchNoticeAdminService.pageTask(this.sectionPage(),
                new MchNoticeTaskQuery().setBizNo(orderNo)).getRecords());
        for (RefundOrderResult refund : refunds) {
            records.addAll(mchNoticeAdminService.pageTask(this.sectionPage(),
                    new MchNoticeTaskQuery().setBizNo(refund.getRefundNo())).getRecords());
        }
        return this.latest(records);
    }

    /// 原支付单摘要(容器不存在时返回 null, 不影响退款详情其余分节)
    private PayOrderBriefResult buildOrderBrief(PayTrade trade) {
        if (trade == null || trade.getContainerId() == null) {
            return null;
        }
        if (PayTradeTypeEnum.GATEWAY.getCode().equals(trade.getTradeType())) {
            GatewayPayOrder order = gatewayPayOrderManager.findById(trade.getContainerId()).orElse(null);
            if (order == null) {
                return null;
            }
            return new PayOrderBriefResult()
                    .setId(order.getId())
                    .setOrderType(PayTradeTypeEnum.GATEWAY.getCode())
                    .setOrderNo(order.getOrderNo())
                    .setBizOrderNo(order.getBizOrderNo())
                    .setTitle(order.getTitle())
                    .setAmount(order.getAmount())
                    .setStatus(order.getStatus())
                    .setPayTime(order.getPayTime())
                    .setCreateTime(order.getCreateTime());
        }
        NormalPayOrder order = normalPayOrderManager.findById(trade.getContainerId()).orElse(null);
        if (order == null) {
            return null;
        }
        return new PayOrderBriefResult()
                .setId(order.getId())
                .setOrderType(PayTradeTypeEnum.NORMAL.getCode())
                .setOrderNo(order.getOrderNo())
                .setBizOrderNo(order.getBizOrderNo())
                .setTitle(order.getTitle())
                .setAmount(order.getAmount())
                .setStatus(order.getStatus())
                .setPayTime(order.getPayTime())
                .setCreateTime(order.getCreateTime());
    }

    /// 当前用户可见的完整权限码集合(超管直通全部分节权限码)
    private Set<String> currentPermittedCodes() {
        UserDetail user = SecurityUtil.getCurrentUser().orElse(null);
        if (user == null) {
            return Set.of();
        }
        // 超管直通: 与 UserRolePremService 对管理员返回全量码的口径一致, 避免用户主数据缺失时误判
        if (user.isAdmin()) {
            return new HashSet<>(SECTION_PERMISSION_CODES.values());
        }
        return new HashSet<>(userRolePremService.findAllCodesByUser(user.getId()));
    }

    /// 分节判权
    private boolean permitted(Set<String> permittedCodes, String section) {
        return permittedCodes.contains(SECTION_PERMISSION_CODES.get(section));
    }

    /// 分节查询分页参数(每节固定取前 50 条)
    private PageParam sectionPage() {
        return new PageParam(1, SECTION_LIMIT);
    }

    /// 合并后的分节按创建时间倒序截断(创建时间缺失的排最后)
    private <T extends BaseResult> List<T> latest(List<T> records) {
        return records.stream()
                .sorted((left, right) -> {
                    OffsetDateTime leftTime = left.getCreateTime();
                    OffsetDateTime rightTime = right.getCreateTime();
                    if (leftTime == null) {
                        return rightTime == null ? 0 : 1;
                    }
                    return rightTime == null ? -1 : rightTime.compareTo(leftTime);
                })
                .limit(SECTION_LIMIT)
                .toList();
    }
}
