package cn.daxpay.open.channel.alipay.dao.direct;

import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import cn.daxpay.open.channel.alipay.entity.direct.AlipayDirectApp;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Objects;

/// # 支付宝直连商户应用
///
/// - 配置态 CRUD: [#listByMchNoAndChannelMchNo]、[#existsByChannelMchNoAndAliAppId]、[#findFirstByMchNo]
/// - 支付/回调（已装载 mchNo）: 租户内 [#findFirstByChannelMchNo]、[#findFirstByChannelMchNoAndAppType]
///
@Slf4j
@Service
@RequiredArgsConstructor
public class AlipayDirectAppManager extends BaseManager<AlipayDirectAppMapper, AlipayDirectApp> {

    /// 根据商户号和通道商户号查询应用列表（按创建时间升序）
    public List<AlipayDirectApp> listByMchNoAndChannelMchNo(String mchNo, String channelMchNo) {
        return lambdaQuery()
                .eq(AlipayDirectApp::getMchNo, mchNo)
                .eq(AlipayDirectApp::getChannelMchNo, channelMchNo)
                .orderByAsc(AlipayDirectApp::getCreateTime)
                .orderByAsc(AlipayDirectApp::getId)
                .list();
    }

    /// 根据通道商户号集合批量查询应用列表(只读, 配置完整性检查用, 按创建时间升序)
    public List<AlipayDirectApp> listByChannelMchNos(Collection<String> channelMchNos) {
        return lambdaQuery()
                .in(AlipayDirectApp::getChannelMchNo, channelMchNos)
                .orderByAsc(AlipayDirectApp::getCreateTime)
                .orderByAsc(AlipayDirectApp::getId)
                .list();
    }

    /// 校验同一通道商户下aliAppId是否已存在(排除自身)
    public boolean existsByChannelMchNoAndAliAppId(String mchNo, String channelMchNo, String aliAppId, Long excludeId) {
        return lambdaQuery()
                .eq(AlipayDirectApp::getMchNo, mchNo)
                .eq(AlipayDirectApp::getChannelMchNo, channelMchNo)
                .eq(AlipayDirectApp::getAliAppId, aliAppId)
                .ne(Objects.nonNull(excludeId), AlipayDirectApp::getId, excludeId)
                .exists();
    }

    /// 按通道商户号与 aliAppId 定位唯一应用(订单快照/显式指定应用时使用, 同通道商户下 aliAppId 唯一)
    public Optional<AlipayDirectApp> findByChannelMchNoAndAliAppId(String channelMchNo, String aliAppId) {
        return firstOpt(q -> q
                .eq(AlipayDirectApp::getChannelMchNo, channelMchNo)
                .eq(AlipayDirectApp::getAliAppId, aliAppId));
    }

    /// 根据商户号查询首个直连应用(单应用场景, 按创建时间升序取第一条)
    public Optional<AlipayDirectApp> findFirstByMchNo(String mchNo) {
        return firstOpt(q -> q
                .eq(AlipayDirectApp::getMchNo, mchNo)
                .orderByAsc(AlipayDirectApp::getCreateTime)
                .orderByAsc(AlipayDirectApp::getId));
    }

    /// 根据通道商户号与应用类型查询首个应用（支付/回调，租户内）
    public Optional<AlipayDirectApp> findFirstByChannelMchNoAndAppType(String channelMchNo, String appType) {
        return firstOpt(q -> q
                .eq(AlipayDirectApp::getChannelMchNo, channelMchNo)
                .eq(AlipayDirectApp::getAppType, appType)
                .orderByAsc(AlipayDirectApp::getCreateTime)
                .orderByAsc(AlipayDirectApp::getId));
    }

    /// 根据通道商户号与应用类型查询全部应用，供应用解析做唯一性判断
    public List<AlipayDirectApp> listByChannelMchNoAndAppType(String channelMchNo, String appType) {
        return lambdaQuery()
                .eq(AlipayDirectApp::getChannelMchNo, channelMchNo)
                .eq(AlipayDirectApp::getAppType, appType)
                .orderByAsc(AlipayDirectApp::getCreateTime)
                .orderByAsc(AlipayDirectApp::getId)
                .list();
    }

    /// 根据通道商户号查询首个应用（支付/回调，租户内）
    public Optional<AlipayDirectApp> findFirstByChannelMchNo(String channelMchNo) {
        return firstOpt(q -> q
                .eq(AlipayDirectApp::getChannelMchNo, channelMchNo)
                .orderByAsc(AlipayDirectApp::getCreateTime)
                .orderByAsc(AlipayDirectApp::getId));
    }

}
