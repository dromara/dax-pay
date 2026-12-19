package cn.daxpay.open.channel.ysep.service.config;

import cn.daxpay.open.channel.ysep.dao.YsepKeyConfigManager;
import cn.daxpay.open.channel.ysep.entity.YsepKeyConfig;
import cn.daxpay.open.channel.ysep.param.YsepMerchantParam;
import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.merchant.dao.info.MerchantInfoManager;
import cn.daxpay.open.payment.merchant.entity.channel.ChannelMerchant;
import cn.daxpay.open.payment.merchant.entity.info.MerchantInfo;
import cn.daxpay.open.platform.core.enums.channel.ChannelMerchantSourceEnum;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.daxpay.open.platform.core.util.ChannelMchNoGenerateUtil;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

/// 银盛两产品共用直连商户表，身份仅在建档或编辑基本信息时写入。
@Service
@RequiredArgsConstructor
public class YsepMerchantService {

    private final MerchantInfoManager merchantInfoManager;
    private final ChannelMerchantManager channelMerchantManager;
    private final YsepKeyConfigManager keyManager;
    private final YsepKeyConfigService keyService;

    @Transactional(rollbackFor = Exception.class)
    public String create(YsepMerchantParam param) {
        if (StrUtil.isBlank(param.mchNo()) || StrUtil.isNotBlank(param.channelMchNo())) {
            throw new BizInfoException("error.channel.ysep.invalidIdentity");
        }
        var identity = new YsepKeyConfig().setProduct(param.product());
        identity.setMchNo(param.mchNo());
        setIdentity(identity, param);
        lockAndCheckDuplicate(identity);

        String no = ChannelMchNoGenerateUtil.generate("YSEPAY");
        var merchant = new ChannelMerchant();
        merchant.setMchNo(param.mchNo());
        merchant.setChannelMchNo(no);
        merchant.setChannelMerchantName(param.channelMerchantName().trim());
        merchant.setProduct(param.product());
        merchant.setSource(ChannelMerchantSourceEnum.MANUAL.getCode());
        merchant.setSandbox(false);
        merchant.setEnable(true);
        channelMerchantManager.save(merchant);
        keyManager.save(identity.setChannelMchNo(no));
        return no;
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(YsepMerchantParam param) {
        var merchant = keyService.requireMerchant(param.channelMchNo());
        if (!Objects.equals(merchant.getProduct(), param.product())
                || (StrUtil.isNotBlank(param.mchNo()) && !Objects.equals(param.mchNo(), merchant.getMchNo()))) {
            throw new BizInfoException("error.channel.ysep.invalidIdentity");
        }
        var identity = keyService.readIdentity(merchant);
        setIdentity(identity, param);
        lockAndCheckDuplicate(identity);
        merchant.setChannelMerchantName(param.channelMerchantName().trim());
        if (channelMerchantManager.updateById(merchant) != 1) {
            throw new BizInfoException("error.common.repetitiveOperation");
        }
        keyService.persist(identity);
    }

    /// 两产品的发起方、收款商户号均必填，仅开放平台使用业务代码。
    static void setIdentity(YsepKeyConfig identity, YsepMerchantParam param) {
        boolean standard = ProductEnum.YSEP_PAY.getCode().equals(param.product());
        if ((!standard && !ProductEnum.YSEQT_PAY.getCode().equals(param.product()))
                || StrUtil.isBlank(param.channelMerchantName()) || param.channelMerchantName().length() > 200
                || !valid(param.sponsorMchNo()) || !valid(param.payeeMchNo())
                || (standard && !valid(param.businessCode()))) {
            throw new BizInfoException("error.channel.ysep.invalidIdentity");
        }
        identity.setSponsorMchNo(param.sponsorMchNo().trim())
                .setPayeeMchNo(param.payeeMchNo().trim())
                .setBusinessCode(standard ? param.businessCode().trim() : null);
    }

    private static boolean valid(String value) {
        return StrUtil.isNotBlank(value) && value.length() <= 64;
    }

    /// 同一平台商户的并发建档、改号串行查重，不同商户或不同产品互不占用上游身份。
    private void lockAndCheckDuplicate(YsepKeyConfig identity) {
        merchantInfoManager.lambdaQuery()
                .select(MerchantInfo::getId)
                .eq(MerchantInfo::getMchNo, identity.getMchNo())
                .last("FOR UPDATE").oneOpt()
                .orElseThrow(() -> new DataNotExistException("error.payment.merchant.merchantNotExist"));
        if (keyManager.lambdaQuery()
                .eq(YsepKeyConfig::getMchNo, identity.getMchNo())
                .eq(YsepKeyConfig::getProduct, identity.getProduct())
                .eq(YsepKeyConfig::getSponsorMchNo, identity.getSponsorMchNo())
                .eq(YsepKeyConfig::getPayeeMchNo, identity.getPayeeMchNo())
                .ne(identity.getId() != null, YsepKeyConfig::getId, identity.getId())
                .exists()) {
            throw new BizInfoException("error.channel.ysep.duplicateIdentity");
        }
    }
}
