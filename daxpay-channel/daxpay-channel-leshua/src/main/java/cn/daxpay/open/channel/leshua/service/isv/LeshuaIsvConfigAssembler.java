package cn.daxpay.open.channel.leshua.service.isv;

import cn.daxpay.open.channel.leshua.client.credential.LeshuaSdkCredential;
import cn.daxpay.open.channel.leshua.dao.isv.LeshuaIsvChannelMerchantManager;
import cn.daxpay.open.channel.leshua.entity.isv.LeshuaIsvChannelMerchant;
import cn.daxpay.open.channel.leshua.entity.isv.LeshuaIsvKeyConfig;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/// # 乐刷服务商通道凭证组装器
///
/// 从服务商密钥配置([LeshuaIsvKeyConfig]) + 通道商户绑定([LeshuaIsvChannelMerchant]) 组装通道调用凭证,
/// 下发给子应用 dax-pay-channel-two 发起乐刷 API 调用。
///
/// 沙箱标识直接读通道商户固化的 [LeshuaIsvChannelMerchant#isSandbox]
/// (创建时按当时产品 activeEnv 写入, 不随产品切换改变), 据此选择对应环境的密钥与网关地址。
///
/// 字段映射(对齐乐刷交易接口):
/// - merchant_id ← [LeshuaIsvChannelMerchant#lsMchNo](商户级, 每商户自己的乐刷商户号)
/// - tradeKey ← [LeshuaIsvKeyConfig#tradeKey](服务商级全局, 交易/进件等接口请求签名)
/// - notifyKey ← [LeshuaIsvKeyConfig#notifyKey](服务商级全局, 异步通知回调验签)
/// - signType ← [LeshuaIsvKeyConfig#signType](服务商级全局)
///
/// 注: 乐刷服务商模式下, 各商户用自己的 merchant_id 收款, 服务商只统一持密钥与签名方式。
@Slf4j
@Service
@RequiredArgsConstructor
public class LeshuaIsvConfigAssembler {

    private final LeshuaIsvChannelMerchantManager leshuaIsvChannelMerchantManager;
    private final LeshuaIsvKeyConfigService leshuaIsvKeyConfigService;

    /// 组装乐刷通道调用凭证(下发给子应用)
    ///
    /// @param mchNo        商户号
    /// @param channelMchNo 通道商户号(乐刷商户绑定主键)
    /// @param capability   支付能力编码(保留参数, 乐刷不按能力路由)
    /// @return 乐刷 SDK 凭证
    public LeshuaSdkCredential buildConfig(String mchNo, String channelMchNo, String capability) {
        // 通道商户绑定(取 sandbox)
        LeshuaIsvChannelMerchant channelMerchant = leshuaIsvChannelMerchantManager.findByChannelMchNo(channelMchNo)
                // 乐刷: 通道商户配置不存在
                .orElseThrow(() -> new DataNotExistException("error.payment.channel.channelMerchantNotExist"));
        // 沙箱标识直接读通道商户固化的快照(创建时按当时产品 activeEnv 写入, 不随产品切换改变)
        boolean sandbox = channelMerchant.isSandbox();
        // 服务商密钥(按 sandbox 分环境取对应密钥, 含 tradeKey + signType)
        LeshuaIsvKeyConfig keyConfig = leshuaIsvKeyConfigService.getByProductForPay(ProductEnum.LESHUA_PAY.getCode(), sandbox);

        LeshuaSdkCredential credential = new LeshuaSdkCredential();
        credential.setLsMchNo(channelMerchant.getLsMchNo());
        credential.setTradeKey(keyConfig.getTradeKey());
        credential.setLsIsvNo(keyConfig.getLsIsvNo());
        credential.setNotifyKey(keyConfig.getNotifyKey());
        credential.setSignType(keyConfig.getSignType());
        credential.setSandbox(sandbox);
        return credential;
    }
}
