package cn.daxpay.open.channel.ums.service.payment.close;

import cn.daxpay.open.channel.ums.client.UmsChannelClient;
import cn.daxpay.open.channel.ums.client.credential.UmsSdkCredential;
import cn.daxpay.open.channel.ums.client.enums.UmsPayMethod;
import cn.daxpay.open.channel.ums.client.req.UmsCloseReq;
import cn.daxpay.open.channel.ums.client.resp.UmsCloseResp;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.trade.order.entity.PayTrade;
import cn.daxpay.open.payment.trade.runtime.service.lookup.PayTradeLookupService;
import cn.daxpay.open.platform.core.code.DaxPayErrorCode;
import cn.daxpay.open.platform.core.enums.pay.pay.CloseTypeEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.net.URI;

/// # 银联商务支付关闭业务服务
///
/// 通过 [UmsChannelClient] 调用子应用关闭银联商务订单。
/// 支付方式(method)由产品执行策略按所属产品决定: 扫码走 bills 关单，被扫走 POSLink 撤销，
/// H5 类(UMS_H5/UMS_JSAPI/UMS_MINI/UMS_APP)走 netpay 关单。
@Slf4j
@Service
@RequiredArgsConstructor
public class UmsCloseService {

    private final UmsChannelClient umsChannelClient;
    private final PayTradeLookupService lookup;

    /// 执行银联商务订单关闭
    public CloseTypeEnum close(PayTrade trade, UmsSdkCredential credential, boolean useCancel, UmsPayMethod method) {
        UmsCloseReq req = new UmsCloseReq();
        req.setOutTradeNo(trade.getTradeNo());
        // 支付方式由产品策略决定(扫码走 bills 关单，被扫走 POSLink 撤销，H5 类走 netpay 关单)
        req.setMethod(method);
        if (method == UmsPayMethod.QRCODE) {
            // bills 使用原支付返回的 billQRCode 链接末段作为二维码编号。
            var ref = lookup.resolveContainer(trade.getMchNo(), trade.getTradeNo(), null, null);
            String payBody = ref.normal() != null ? ref.normal().getPayBody()
                    : ref.gateway() != null ? ref.gateway().getPayBody() : null;
            req.setQrCodeId(qrCodeId(payBody, trade.getTradeNo()));
        }
        req.setCredential(credential);

        DaxResult<UmsCloseResp> result = umsChannelClient.close(req);
        if (result.getCode() != 0) {
            throw new BizInfoException(DaxPayErrorCode.OPERATION_FAIL, "error.channel.ums.closeFailed", result.getMsg());
        }

        return method == UmsPayMethod.BARCODE ? CloseTypeEnum.CANCEL : CloseTypeEnum.CLOSE;
    }

    private static String qrCodeId(String payBody, String tradeNo) {
        if (payBody != null && !payBody.isBlank()) {
            try {
                URI link = URI.create(payBody);
                String path = link.getPath();
                if (link.getHost() != null && path != null) {
                    String id = path.substring(path.lastIndexOf('/') + 1);
                    if (!id.isBlank()) {
                        return id;
                    }
                }
            } catch (IllegalArgumentException ignored) {
                // 原支付链接可能含调起参数，日志只记平台交易号。
            }
        }
        log.warn("银联商务扫码关单缺少二维码编号，tradeNo={}", tradeNo);
        throw new BizInfoException(DaxPayErrorCode.TRADE_STATUS_ERROR, "pay.error.pay.closeFailed");
    }
}
