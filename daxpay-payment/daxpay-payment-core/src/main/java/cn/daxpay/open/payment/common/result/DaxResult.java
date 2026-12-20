package cn.daxpay.open.payment.common.result;

import cn.daxpay.open.payment.common.json.UnipayTimeFormat;
import cn.daxpay.open.platform.core.exception.ChannelResultUnknownException;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.converter.HttpMessageConversionException;
import org.springframework.http.converter.HttpMessageNotWritableException;
import org.springframework.web.client.RestClientException;

import java.time.OffsetDateTime;
import java.util.function.Supplier;

/// # 支付通用响应参数
///
@Data
@NoArgsConstructor
@Schema(title = "支付通用响应参数")
public class DaxResult<T>{

    /// 状态码
    @Schema(description = "状态码")
    private int code;

    /// 提示信息
    @Schema(description = "提示信息")
    private String msg;

    /// 业务内容
    @Schema(description = "业务内容")
    private T data;

    /// 签名
    @Schema(description = "签名")
    private String sign;

    /// 响应时间(全系统统一东八区口径, 格式 yyyy-MM-dd HH:mm:ss, 无时区换算)
    @Schema(description = "响应时间(东八区, yyyy-MM-dd HH:mm:ss)")
    @JsonFormat(pattern = UnipayTimeFormat.PATTERN, timezone = UnipayTimeFormat.ZONE)
    private OffsetDateTime resTime;

    /// 请求ID（回显入参 reqId）
    @Schema(description = "请求ID")
    private String reqId;

    /// 仅支付与退款发起时调用。通道结果待核实，不能按普通业务失败回滚。
    public void throwIfChannelResultUnknown() {
        if (code == ChannelResultUnknownException.RESULT_UNKNOWN_CODE) {
            throw new ChannelResultUnknownException("pay.error.channelResultUnknown", new RuntimeException(msg));
        }
    }

    /// 读取支付或退款发起回执。响应无法解析或缺少成功数据时，保留原交易供查证。
    public static <T> DaxResult<T> readChannelSubmission(Supplier<DaxResult<T>> request) {
        DaxResult<T> result;
        try {
            result = request.get();
        } catch (HttpMessageNotWritableException e) {
            // 请求无法写出，原始异常不应当作通道已受理。
            throw e;
        } catch (RestClientException | HttpMessageConversionException e) {
            throw new ChannelResultUnknownException("pay.error.channelResultUnknown", e);
        }
        if (result == null || (result.getCode() == 0 && result.getData() == null)) {
            throw new ChannelResultUnknownException("pay.error.channelResultUnknown");
        }
        result.throwIfChannelResultUnknown();
        return result;
    }

    public DaxResult(int successCode, T data, String msg) {
        this.code = successCode;
        this.data = data;
        this.msg = msg;
    }

    public DaxResult(int successCode, String msg) {
        this.code = successCode;
        this.msg = msg;
    }
}
