package cn.daxpay.open.payment.app.admin.service.trade;

import cn.daxpay.open.payment.trade.alloc.auto.param.AllocAutoRuleBatchParam;
import cn.daxpay.open.payment.trade.alloc.auto.result.AllocAutoRuleResult;
import cn.daxpay.open.payment.trade.alloc.auto.service.AllocAutoRuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/// # 小程序管理端-自动分账规则服务
///
/// 薄壳转发至 [AllocAutoRuleService], 仅做端侧入口隔离, 不承载业务逻辑。
/// 运营端不装载商户上下文, 商户号由调用方固定传 null(规则归属由通道商户反推)。
@Service
@RequiredArgsConstructor
public class AppAdminAllocAutoRuleService {

    private final AllocAutoRuleService allocAutoRuleService;

    /// 按应用查询自动分账规则列表(运营端)
    public List<AllocAutoRuleResult> listByApp(String appId, String mchNo) {
        return allocAutoRuleService.listByApp(appId, mchNo);
    }

    /// 按应用批量保存自动分账规则(全量覆盖)
    public List<AllocAutoRuleResult> saveBatch(AllocAutoRuleBatchParam param, String mchNo) {
        return allocAutoRuleService.saveBatch(param, mchNo);
    }
}
