package cn.daxpay.open.payment.strategy.complaint;

import lombok.Data;
import lombok.experimental.Accessors;

/// # 投诉凭证图片上传上下文
///
/// 上传商家处理凭证图片, 返回通道侧凭证 ID 供回复时引用。
/// 图片以 Base64 传输(前端上传 → 主应用 → 子应用)。
@Data
@Accessors(chain = true)
public class UploadImageContext {

    /// 商户号
    private String mchNo;

    /// 渠道商户号
    private String channelMchNo;

    /// 支付产品形态码(凭证组装分流)
    private String product;

    /// 图片文件名(含扩展名, 通道对格式有要求)
    private String fileName;

    /// 图片内容(Base64)
    private String fileBase64;
}
