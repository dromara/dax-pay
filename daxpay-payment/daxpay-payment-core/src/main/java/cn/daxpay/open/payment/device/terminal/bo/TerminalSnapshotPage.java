package cn.daxpay.open.payment.device.terminal.bo;

import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.hutool.core.util.StrUtil;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.function.IntFunction;

/// 商户单个报送类型、费率组合的上游分页结果。只有范围和总数一致的完整批次才交给台账。
public record TerminalSnapshotPage(Long total, List<TerminalSnapshot> items) {

    public static List<TerminalSnapshot> collect(String merchantNo, String type, String feeType,
            String outTerminalNo, int pageSize, IntFunction<DaxResult<TerminalSnapshotPage>> fetch) {
        // AdaPay 直连以当前商户 API 凭证查询，首条签名回执锚定上游商户；其余通道必须匹配配置。
        boolean direct = feeType != null;
        if (!direct && StrUtil.isBlank(merchantNo)) {
            throw new BizInfoException("terminal.invalid");
        }
        var rows = new ArrayList<TerminalSnapshot>();
        var seen = new HashSet<String>();
        long total = -1;
        for (int pageNum = 1; ; pageNum++) {
            var response = fetch.apply(pageNum);
            if (response == null || response.getCode() != 0 || response.getData() == null) {
                // 通道终端查询失败，请核对通道配置后重试
                throw new BizInfoException("terminal.invalid");
            }
            var page = response.getData();
            if (page.total == null || page.total < 0 || page.items == null
                    || (pageNum > 1 && total != page.total)
                    || page.items.size() != Math.min(pageSize, page.total - rows.size())) {
                // 通道终端分页不完整，请重新同步
                throw new BizInfoException("terminal.invalid");
            }
            total = page.total;
            if (StrUtil.isNotBlank(outTerminalNo) && total != 1) {
                // 未能唯一匹配原通道终端，请重新同步
                throw new BizInfoException("terminal.invalid");
            }
            for (var item : page.items) {
                if (direct && merchantNo == null && item != null) {
                    merchantNo = item.merchantNo();
                }
                if (item == null || StrUtil.isBlank(merchantNo) || !merchantNo.equals(item.merchantNo()) || !type.equals(item.type())
                        || !Objects.equals(feeType, item.feeType()) || StrUtil.isBlank(item.outTerminalNo())
                        || item.outTerminalNo().length() > 64
                        || (StrUtil.isNotBlank(outTerminalNo) && !outTerminalNo.equals(item.outTerminalNo()))) {
                    // 通道返回的终端号、归属或报送类型不符，请核实
                    throw new BizInfoException("terminal.invalid");
                }
                if (!seen.add(item.outTerminalNo())) {
                    // 通道返回重复终端号，请核实后重新同步
                    throw new BizInfoException("terminal.invalid");
                }
                rows.add(item);
            }
            if (rows.size() == total) {
                return rows;
            }
        }
    }
}
