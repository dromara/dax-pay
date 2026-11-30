package cn.daxpay.open.payment.app.merchant.service.trade;

import cn.daxpay.open.payment.trade.alloc.auto.param.AllocAutoRuleBatchParam;
import cn.daxpay.open.payment.trade.alloc.auto.result.AllocAutoRuleResult;
import cn.daxpay.open.payment.trade.alloc.auto.service.AllocAutoRuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/// # 商户移动端-自动分账规则服务
///
/// 薄壳转发至 [AllocAutoRuleService], 仅做端侧入口隔离, 不承载业务逻辑。
/// 商户号一律由控制器取自登录上下文后显式传入(参数不参与, 防越权)。
@Service
@RequiredArgsConstructor
public class AppMerchantAllocAutoRuleService {

    private final AllocAutoRuleService allocAutoRuleService;

    /// 按应用查询自动分账规则列表(当前商户)
    public List<AllocAutoRuleResult> listByApp(String appId, String mchNo) {
        return allocAutoRuleService.listByApp(appId, mchNo);
    }

    /// 按应用批量保存自动分账规则(全量覆盖)
    public List<AllocAutoRuleResult> saveBatch(AllocAutoRuleBatchParam param, String mchNo) {
        return allocAutoRuleService.saveBatch(param, mchNo);
    }
}
