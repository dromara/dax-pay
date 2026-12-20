package cn.daxpay.open.payment.trade.alloc.service;

import cn.daxpay.open.payment.trade.alloc.convert.AllocOrderConvert;
import cn.daxpay.open.payment.trade.alloc.dao.AllocDetailManager;
import cn.daxpay.open.payment.trade.alloc.entity.AllocDetail;
import cn.daxpay.open.payment.trade.alloc.enums.AllocCapabilityEnum;
import cn.daxpay.open.payment.trade.alloc.result.AllocOrderResult;
import cn.daxpay.open.payment.trade.alloc.runtime.service.AllocCapabilityService;
import cn.daxpay.open.payment.trade.order.result.PayOrderDetailResult;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/// # 分账订单结果装配器
///
/// [AllocOrderResult#details] 为关联字段, 主单 Convert 只做同名字段映射, 详情聚合场景由本装配器批量回填:
/// 按非空 allocNo 去重后一次回查 `pay_alloc_detail`, 避免逐单查询的 N+1; 无明细的分账单回填空列表。
@Service
@RequiredArgsConstructor
public class AllocOrderResultAssembler {

    private final AllocDetailManager allocDetailManager;
    private final AllocCapabilityService capabilityService;

    /// 仅为有分账权限的支付详情填充通道能力，订单状态和操作权限另行判断。
    public void fillCapabilities(PayOrderDetailResult detail, String channel) {
        if (StrUtil.isBlank(channel)) {
            return;
        }
        detail.setMultiAllocSupported(capabilityService.supports(channel, AllocCapabilityEnum.MULTI));
        detail.setFinishAllocSupported(capabilityService.supports(channel, AllocCapabilityEnum.FINISH));
    }

    /// 批量回填分账明细(仅回填入参中的分账单, 明细错误消息按请求语言重译)
    public void fillDetails(List<AllocOrderResult> results) {
        if (results == null || results.isEmpty()) {
            return;
        }
        List<String> allocNos = results.stream()
                .map(AllocOrderResult::getAllocNo)
                .filter(StrUtil::isNotBlank)
                .distinct()
                .toList();
        if (allocNos.isEmpty()) {
            return;
        }
        Map<String, List<AllocDetail>> detailMap = allocDetailManager.findAllByAllocNos(allocNos).stream()
                .collect(Collectors.groupingBy(AllocDetail::getAllocNo));
        results.forEach(result -> result.setDetails(AllocOrderConvert.CONVERT.toDetailResultsWithErrorMsg(
                detailMap.getOrDefault(result.getAllocNo(), List.of()))));
    }
}
