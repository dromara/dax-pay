package cn.daxpay.open.channel.alipay.client.req;

import cn.daxpay.open.channel.alipay.client.credential.AlipaySdkCredential;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/// # 支付宝投诉留言回复请求
///
/// 与子应用 dax-pay-channel-one 的 `AlipayComplaintReplyReq` 镜像, 经声明式 HTTP 客户端序列化传输, 字段对齐。
@Data
public class AlipayComplaintReplyReq {

    /// 投诉工单ID(支付宝投诉主键)
    private String complaintId;

    /// 留言内容
    private String content;

    /// 留言附件图片(fileUrl/fileKey 对, 经上传接口取得, 可空)
    private List<ImageItem> imageItems;

    /// 通道调用凭证
    private AlipaySdkCredential credential;

    /// 留言附件图片项
    @Data
    @Accessors(chain = true)
    public static class ImageItem {

        /// 图片 URL(上传接口返回 fileUrl)
        private String imgUrl;

        /// 图片标识(上传接口返回 fileKey)
        private String imgUrlKey;
    }
}
