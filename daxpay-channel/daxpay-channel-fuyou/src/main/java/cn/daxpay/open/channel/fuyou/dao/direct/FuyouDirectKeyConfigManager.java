package cn.daxpay.open.channel.fuyou.dao.direct;

import cn.daxpay.open.channel.fuyou.entity.direct.FuyouDirectKeyConfig;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/// # 富友直连商户密钥配置 Manager
@Slf4j
@Service
public class FuyouDirectKeyConfigManager extends BaseManager<FuyouDirectKeyConfigMapper, FuyouDirectKeyConfig> {

    /// 根据通道商户号查询
    public Optional<FuyouDirectKeyConfig> findByChannelMchNo(String channelMchNo) {
        return lambdaQuery()
                .eq(FuyouDirectKeyConfig::getChannelMchNo, channelMchNo)
                .oneOpt();
    }

    /// 校验同一商户号下富友商户号是否重复
    public boolean existsByMchNoAndMchntCd(String mchNo, String mchntCd) {
        return lambdaQuery()
                .eq(FuyouDirectKeyConfig::getMchNo, mchNo)
                .eq(FuyouDirectKeyConfig::getMchntCd, mchntCd)
                .exists();
    }

    /// 根据通道商户号集合批量查询(通道商户号全局唯一, 只读, 配置完整性检查用)
    public List<FuyouDirectKeyConfig> listByChannelMchNos(Collection<String> channelMchNos) {
        return lambdaQuery()
                .in(FuyouDirectKeyConfig::getChannelMchNo, channelMchNos)
                .list();
    }

    /// 删除前脱敏: 清空密钥字段(逻辑删前置动作, 防库内残留)
    public void sanitizeByChannelMchNo(String channelMchNo) {
        lambdaUpdate()
                .set(FuyouDirectKeyConfig::getMchntKey, null)
                .eq(FuyouDirectKeyConfig::getChannelMchNo, channelMchNo)
                .update();
    }
}
