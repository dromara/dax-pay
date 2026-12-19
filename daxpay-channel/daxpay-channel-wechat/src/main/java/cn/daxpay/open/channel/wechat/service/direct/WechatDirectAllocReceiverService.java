package cn.daxpay.open.channel.wechat.service.direct;

import cn.daxpay.open.channel.wechat.client.credential.WechatSdkCredential;
import cn.daxpay.open.channel.wechat.client.req.WechatAllocReceiverReq;
import cn.daxpay.open.channel.wechat.dao.direct.WechatDirectAllocReceiverManager;
import cn.daxpay.open.channel.wechat.dao.direct.WechatDirectChannelMerchantManager;
import cn.daxpay.open.channel.wechat.entity.direct.WechatDirectAllocReceiver;
import cn.daxpay.open.channel.wechat.entity.direct.WechatDirectChannelMerchant;
import cn.daxpay.open.channel.wechat.param.direct.WechatDirectAllocReceiverBindParam;
import cn.daxpay.open.channel.wechat.param.direct.WechatDirectAllocReceiverCreateParam;
import cn.daxpay.open.channel.wechat.param.direct.WechatDirectAllocReceiverQuery;
import cn.daxpay.open.channel.wechat.result.direct.WechatDirectAllocReceiverResult;
import cn.daxpay.open.channel.wechat.service.payment.alloc.WechatAllocReceiverChannelService;
import cn.daxpay.open.payment.trade.alloc.AllocReceiverFailSupport;
import cn.daxpay.open.payment.trade.alloc.AllocReceiverDeleteGuard;
import cn.daxpay.open.payment.trade.alloc.enums.AllocReceiverStatusEnum;
import cn.daxpay.open.payment.trade.alloc.enums.AllocReceiverTypeEnum;
import cn.daxpay.open.payment.trade.alloc.enums.AllocRelationTypeEnum;
import cn.daxpay.open.payment.trade.alloc.group.facade.AllocReceiverArchiveView;
import cn.daxpay.open.platform.common.mybatisplus.util.MpUtil;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.code.DaxPayErrorCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.core.rest.result.PageResult;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;

/// # 微信直连分账接收方服务
///
/// 接收方档案 CRUD 与通道侧绑定编排:
/// 新增一步绑定(落库留痕 → 组装凭证 → 调子应用 → 回写状态),
/// 绑定失败记录保留(fail)可修正后重新绑定; 解绑保留记录(unbound)。
///
/// 绑定所用应用([channelAppId])落库, 重新绑定时复用组装凭证。
///
/// 事务边界: 各写方法不开事务, 落库与状态回写独立提交——失败留痕优先于原子性
/// (一步绑定模型无跨记录一致性需求, 事务包裹通道 HTTP 调用反而会把失败留痕整体回滚掉)。
@Slf4j
@Service
@RequiredArgsConstructor
public class WechatDirectAllocReceiverService {

    private final WechatDirectAllocReceiverManager allocReceiverManager;
    private final AllocReceiverDeleteGuard allocReceiverDeleteGuard;
    private final WechatDirectChannelMerchantManager channelMerchantManager;
    private final WechatDirectConfigAssembler wechatDirectConfigAssembler;
    private final WechatAllocReceiverChannelService wechatAllocReceiverChannelService;

    /// 分页查询
    public PageResult<WechatDirectAllocReceiverResult> page(PageParam pageParam, WechatDirectAllocReceiverQuery query) {
        return MpUtil.toPageResult(allocReceiverManager.page(pageParam, query));
    }

    /// 分账接收方下拉选项(仅已绑定)
    ///
    /// 供发起分账与分账组"添加接收方"选择器使用: keyword 同时匹配接收方账号/名称/别名;
    /// 只返回 status=bound 的记录(分账只能选已绑定); 运营端按 mchNo 过滤(可空=跨商户),
    /// 商户端由控制器强制当前登录商户号。
    ///
    /// 账号/名称以 AES-256-GCM(随机 IV)加密落库, 密文不可比较, SQL 层只做归属与状态过滤;
    /// keyword 在读取解密后的内存记录上匹配(单通道商户 bound 记录量小, 一次最多取 500 条)。
    public List<AllocReceiverArchiveView> options(String mchNo, String channelMchNo, String keyword) {
        this.requireChannelMerchant(mchNo, channelMchNo);
        String kw = StrUtil.trimToNull(keyword);
        return allocReceiverManager
                .listLimit(500, q -> q
                        .eq(WechatDirectAllocReceiver::getChannelMchNo, channelMchNo)
                        .eq(StrUtil.isNotBlank(mchNo), WechatDirectAllocReceiver::getMchNo, mchNo)
                        .eq(WechatDirectAllocReceiver::getStatus, AllocReceiverStatusEnum.BOUND.getCode())
                        .orderByDesc(WechatDirectAllocReceiver::getCreateTime))
                .stream()
                .filter(entity -> this.matchesKeyword(entity, kw))
                .map(entity -> new AllocReceiverArchiveView()
                        .setId(entity.getId())
                        .setReceiverType(entity.getReceiverType())
                        .setReceiverAccount(entity.getReceiverAccount())
                        .setReceiverName(entity.getReceiverName())
                        .setChannelAppId(entity.getChannelAppId())
                        .setStatus(entity.getStatus()))
                .toList();
    }

    /// 关键字内存匹配(账号/名称读取时已由加密处理器解密)
    ///
    /// 账号包含、名称包含、别名包含三者任一即命中(大小写不敏感); keyword 为空视为全部命中。
    private boolean matchesKeyword(WechatDirectAllocReceiver entity, String kw) {
        if (kw == null) {
            return true;
        }
        return StrUtil.containsIgnoreCase(entity.getReceiverAccount(), kw)
                || StrUtil.containsIgnoreCase(entity.getReceiverName(), kw)
                || StrUtil.containsIgnoreCase(entity.getAlias(), kw);
    }

    /// 校验通道商户存在性与归属(运营端 mchNo 可空, 商户端恒传登录商户号)
    private void requireChannelMerchant(String mchNo, String channelMchNo) {
        boolean exists = channelMerchantManager.lambdaQuery()
                .eq(WechatDirectChannelMerchant::getChannelMchNo, channelMchNo)
                .eq(StrUtil.isNotBlank(mchNo), WechatDirectChannelMerchant::getMchNo, mchNo)
                .exists();
        if (!exists) {
            // 通道商户不存在或不属于当前商户
            throw new BizInfoException(DaxPayErrorCode.CONFIG_NOT_EXIST,
                    "error.payment.channel.channelMerchantNotExist");
        }
    }

    /// 查询单条(详情页按 id 定位, 归属校验同写操作)
    public WechatDirectAllocReceiverResult findById(Long id) {
        return this.loadAndCheck(id).toResult();
    }

    /// 新增并绑定接收方
    ///
    /// 绑定失败时记录保留(状态 fail + 失败原因), 并向调用方抛出失败异常以便即时提示。
    public void create(WechatDirectAllocReceiverCreateParam param) {
        // 通道商户存在性与归属校验
        WechatDirectChannelMerchant channelMerchant = channelMerchantManager
                .findByChannelMchNo(param.getChannelMchNo())
                .orElseThrow(() -> new BizInfoException(DaxPayErrorCode.CONFIG_NOT_EXIST,
                        "error.payment.channel.channelMerchantNotExist"));
        if (!Objects.equals(channelMerchant.getMchNo(), param.getMchNo())) {
            // 通道商户不存在或与商户号不匹配
            throw new BizInfoException(CommonErrorCode.UN_SUPPORTED_OPERATE,
                    "error.payment.wx.channelMerchantMismatch");
        }
        // 参数校验(类型/关系/名称约束)
        this.validateParam(param.getReceiverType(), param.getReceiverName(), param.getRelationType(),
                param.getCustomRelation());
        // 同通道商户同类型同账号查重(按明文哈希)
        String accountHash = SecureUtil.sha256(param.getReceiverAccount());
        if (allocReceiverManager.existsByChannelMchNoAndTypeAndHash(param.getChannelMchNo(),
                param.getReceiverType(), accountHash)) {
            // 分账接收方已存在
            throw new BizInfoException(CommonErrorCode.REPETITIVE_OPERATION_ERROR,
                    "error.channel.allocReceiverDuplicate");
        }
        WechatDirectAllocReceiver entity = new WechatDirectAllocReceiver()
                .setChannelMchNo(param.getChannelMchNo())
                .setReceiverType(param.getReceiverType())
                .setReceiverAccount(param.getReceiverAccount())
                .setAccountHash(accountHash)
                .setReceiverName(param.getReceiverName())
                .setAlias(StrUtil.trimToNull(param.getAlias()))
                .setRelationType(param.getRelationType())
                .setCustomRelation(param.getCustomRelation())
                .setChannelAppId(param.getChannelAppId())
                .setStatus(AllocReceiverStatusEnum.FAIL.getCode());
        // 运营端不装载商户上下文, 必须显式赋值
        entity.setMchNo(param.getMchNo());
        allocReceiverManager.save(entity);
        this.doBind(entity);
    }

    /// 重新绑定(fail/unbound 状态), 可更换绑定所用应用(留空沿用落库值)
    public void bind(WechatDirectAllocReceiverBindParam param) {
        WechatDirectAllocReceiver entity = this.loadAndCheck(param.getId());
        if (Objects.equals(entity.getStatus(), AllocReceiverStatusEnum.BOUND.getCode())) {
            // 已绑定的接收方无需重复绑定
            throw new BizInfoException(CommonErrorCode.UN_SUPPORTED_OPERATE,
                    "error.channel.allocReceiverAlreadyBound");
        }
        if (StrUtil.isNotBlank(param.getChannelAppId())) {
            // 新应用合法性由 doBind 凭证组装(wxAppFacade.resolve)校验, 失败留痕(fail + 原因)
            entity.setChannelAppId(param.getChannelAppId());
        }
        this.doBind(entity);
    }

    /// 解绑(bound 状态), 成功后保留记录置 unbound
    public void unbind(Long id) {
        WechatDirectAllocReceiver entity = this.loadAndCheck(id);
        if (!Objects.equals(entity.getStatus(), AllocReceiverStatusEnum.BOUND.getCode())) {
            // 仅已绑定的接收方可解绑
            throw new BizInfoException(CommonErrorCode.UN_SUPPORTED_OPERATE,
                    "error.channel.allocReceiverNotBound");
        }
        try {
            WechatSdkCredential credential = wechatDirectConfigAssembler.buildAllocReceiverConfig(
                    entity.getMchNo(), entity.getChannelMchNo(), entity.getChannelAppId());
            wechatAllocReceiverChannelService.unbind(this.buildReq(entity, credential));
        } catch (Exception e) {
            // 失败原因落库(保持 bound), HTTP 网络类异常标注"通道结果未知", 异常上抛提示
            log.warn("微信直连接收方解绑失败: id={}, account={}", entity.getId(), entity.getReceiverAccount(), e);
            entity.setErrorMsg(AllocReceiverFailSupport.recordMessage(e));
            allocReceiverManager.updateById(entity);
            throw AllocReceiverFailSupport.toUserException(e, AllocReceiverFailSupport.KEY_UNBIND_UNKNOWN);
        }
        entity.setStatus(AllocReceiverStatusEnum.UNBOUND.getCode())
                .setUnbindTime(OffsetDateTime.now())
                .setErrorMsg(null);
        allocReceiverManager.updateById(entity);
    }

    /// 删除(仅 fail/unbound, bound 必须先解绑)
    public void delete(Long id) {
        WechatDirectAllocReceiver entity = this.loadAndCheck(id);
        if (Objects.equals(entity.getStatus(), AllocReceiverStatusEnum.BOUND.getCode())) {
            // 已绑定的接收方不可删除, 请先解绑
            throw new BizInfoException(CommonErrorCode.UN_SUPPORTED_OPERATE,
                    "error.channel.allocReceiverBoundCannotDelete");
        }
        allocReceiverDeleteGuard.checkNotReferenced(id);
        allocReceiverManager.deleteById(id);
    }

    /// 修改别名(纯本地字段, 不触发通道调用, 任意绑定状态均可改; 留空即清空)
    public void updateAlias(Long id, String alias) {
        WechatDirectAllocReceiver entity = this.loadAndCheck(id);
        entity.setAlias(StrUtil.trimToNull(alias));
        allocReceiverManager.updateById(entity);
    }

    /// 执行通道侧绑定并回写状态
    private void doBind(WechatDirectAllocReceiver entity) {
        try {
            WechatSdkCredential credential = wechatDirectConfigAssembler.buildAllocReceiverConfig(
                    entity.getMchNo(), entity.getChannelMchNo(), entity.getChannelAppId());
            wechatAllocReceiverChannelService.bind(this.buildReq(entity, credential));
        } catch (Exception e) {
            // 失败留痕(fail + 可读原因), HTTP 网络类异常标注"通道结果未知"
            log.warn("微信直连接收方绑定失败: id={}, account={}", entity.getId(), entity.getReceiverAccount(), e);
            entity.setStatus(AllocReceiverStatusEnum.FAIL.getCode())
                    .setErrorMsg(AllocReceiverFailSupport.recordMessage(e));
            allocReceiverManager.updateById(entity);
            throw AllocReceiverFailSupport.toUserException(e, AllocReceiverFailSupport.KEY_BIND_UNKNOWN);
        }
        entity.setStatus(AllocReceiverStatusEnum.BOUND.getCode())
                .setBindTime(OffsetDateTime.now())
                .setUnbindTime(null)
                .setErrorMsg(null);
        allocReceiverManager.updateById(entity);
    }

    /// 组装通道绑定请求
    private WechatAllocReceiverReq buildReq(WechatDirectAllocReceiver entity, WechatSdkCredential credential) {
        return new WechatAllocReceiverReq()
                .setReceiverType(entity.getReceiverType())
                .setReceiverAccount(entity.getReceiverAccount())
                .setReceiverName(entity.getReceiverName())
                .setRelationType(entity.getRelationType())
                .setCustomRelation(entity.getCustomRelation())
                .setCredential(credential);
    }

    /// 加载并归属校验(运营端按 id 操作, 校验记录与登录商户上下文一致性由权限层保证)
    private WechatDirectAllocReceiver loadAndCheck(Long id) {
        return allocReceiverManager.findById(id)
                .orElseThrow(() -> new BizInfoException(CommonErrorCode.DATA_NOT_EXIST,
                        "error.common.dataNotExist", id));
    }

    /// 微信接收方参数约束校验
    private void validateParam(String receiverType, String receiverName, String relationType, String customRelation) {
        // 类型合法性(直连仅两类)
        if (!Objects.equals(receiverType, AllocReceiverTypeEnum.MERCHANT_ID.getCode())
                && !Objects.equals(receiverType, AllocReceiverTypeEnum.PERSONAL_OPENID.getCode())) {
            // 微信: 不支持的分账接收方类型
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "error.channel.wechat.allocReceiverUnsupportedType", receiverType);
        }
        // 商户号类型必填商户全称
        if (Objects.equals(receiverType, AllocReceiverTypeEnum.MERCHANT_ID.getCode())
                && StrUtil.isBlank(receiverName)) {
            // 微信: 商户号类型接收方必须填写商户全称
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "error.channel.wechat.allocReceiverMchNameRequired");
        }
        // 个人 openid 在分账发起时强制姓名, 注册时同步要求, 避免生成绑定成功但无法分账的档案
        if (Objects.equals(receiverType, AllocReceiverTypeEnum.PERSONAL_OPENID.getCode())
                && StrUtil.isBlank(receiverName)) {
            // 微信: 个人openid类型接收方必须填写姓名
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "error.channel.wechat.allocPersonalNameRequired");
        }
        // 关系类型合法 + CUSTOM 需自定义关系名
        AllocRelationTypeEnum.findByCode(relationType);
        if (Objects.equals(relationType, AllocRelationTypeEnum.CUSTOM.getCode())
                && StrUtil.isBlank(customRelation)) {
            // 自定义关系类型必须填写自定义关系名
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "error.channel.allocReceiverCustomRelationRequired");
        }
    }
}
