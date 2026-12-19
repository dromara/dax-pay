package cn.daxpay.open.payment.device.terminal.dao;

import java.util.Optional;
import cn.daxpay.open.payment.device.terminal.entity.DeviceChannelTerminal;
import cn.daxpay.open.payment.device.terminal.param.ChannelTerminalQuery;
import cn.daxpay.open.platform.common.mybatisplus.impl.BaseManager;
import cn.daxpay.open.platform.common.mybatisplus.query.generator.QueryGenerator;
import cn.daxpay.open.platform.common.mybatisplus.util.MpUtil;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;

/// # 通道终端台账管理
@Slf4j
@Repository
@RequiredArgsConstructor
public class ChannelTerminalManager extends BaseManager<ChannelTerminalMapper, DeviceChannelTerminal> {

    /// 分页
    public Page<DeviceChannelTerminal> page(PageParam pageParam, ChannelTerminalQuery query) {
        Page<DeviceChannelTerminal> mpPage = MpUtil.getMpPage(pageParam);
        QueryWrapper<DeviceChannelTerminal> wrapper = QueryGenerator.generator(query);
        return this.page(mpPage, wrapper);
    }

    /// 商户下全部通道终端
    public List<DeviceChannelTerminal> findAllByMchNo(String mchNo) {
        return lambdaQuery()
                .eq(DeviceChannelTerminal::getMchNo, mchNo)
                .list();
    }

    /// 同一终端的报备、注销、状态回写与手工操作串行，防止并发发起。
    public Optional<DeviceChannelTerminal> findForUpdate(Long id) {
        return lambdaQuery().eq(DeviceChannelTerminal::getId, id).last("FOR UPDATE").oneOpt();
    }

    /// 以商户及通道商户限定范围，不跨商户复用终端号。
    public List<DeviceChannelTerminal> listReported(String mchNo, String channelMchNo) {
        return lambdaQuery().eq(DeviceChannelTerminal::getMchNo, mchNo)
                .eq(DeviceChannelTerminal::getChannelMchNo, channelMchNo)
                .isNotNull(DeviceChannelTerminal::getOutTerminalNo).list();
    }
}
