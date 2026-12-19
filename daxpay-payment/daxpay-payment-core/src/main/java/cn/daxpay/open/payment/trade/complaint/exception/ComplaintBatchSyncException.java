package cn.daxpay.open.payment.trade.complaint.exception;

import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import lombok.Getter;

/// 投诉批量查询或保存未全部成功，保留已写入的数量
@Getter
public class ComplaintBatchSyncException extends BizInfoException {

    private final int savedCount;
    private final boolean successfulPlatform;

    public ComplaintBatchSyncException(int savedCount, boolean successfulPlatform, String details) {
        // 投诉同步未全部成功，报告已保存数量和原因
        super(CommonCode.FAIL_CODE, "pay.complaintExtension.partial", savedCount, details);
        this.savedCount = savedCount;
        this.successfulPlatform = successfulPlatform;
    }
}
