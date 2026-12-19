package cn.daxpay.open.channel.alipay.service.direct;

import cn.daxpay.open.channel.alipay.client.AlipayChannelClient;
import cn.daxpay.open.channel.alipay.client.req.AlipayAllocReceiverQueryReq;
import cn.daxpay.open.channel.alipay.client.resp.AlipayAllocReceiverQueryResp;
import cn.daxpay.open.channel.alipay.dao.direct.AlipayDirectAllocReceiverManager;
import cn.daxpay.open.channel.alipay.dao.direct.AlipayDirectAppManager;
import cn.daxpay.open.channel.alipay.dao.direct.AlipayDirectChannelMerchantManager;
import cn.daxpay.open.channel.alipay.entity.direct.AlipayDirectAllocReceiver;
import cn.daxpay.open.channel.alipay.entity.direct.AlipayDirectApp;
import cn.daxpay.open.channel.alipay.entity.direct.AlipayDirectChannelMerchant;
import cn.daxpay.open.channel.alipay.param.direct.AlipayDirectAllocReceiverSyncParam;
import cn.daxpay.open.channel.alipay.result.direct.AlipayDirectAllocReceiverSyncResult;
import cn.daxpay.open.channel.alipay.result.direct.AlipayDirectAllocReceiverSyncResult.Item;
import cn.daxpay.open.payment.trade.alloc.enums.AllocReceiverStatusEnum;
import cn.daxpay.open.payment.trade.alloc.enums.AllocReceiverTypeEnum;
import cn.daxpay.open.payment.trade.alloc.group.dao.AllocGroupMemberManager;
import cn.daxpay.open.payment.trade.alloc.group.entity.AllocGroupMember;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.code.DaxPayErrorCode;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.exception.DataNotExistException;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/// # 支付宝直连分账关系核对
///
/// 只同步本地档案，绝不发起通道绑定、解绑或物理删除。确认时整批重查，逐项独立落库。
@Service
@Slf4j
@RequiredArgsConstructor
public class AlipayDirectAllocReceiverSyncService {

    private final AlipayDirectChannelMerchantManager merchantManager;
    private final AlipayDirectAppManager appManager;
    private final AlipayDirectConfigAssembler assembler;
    private final AlipayChannelClient channelClient;
    private final AlipayDirectAllocReceiverManager receiverManager;
    private final AllocGroupMemberManager memberManager;

    /// 预览时不写库
    public List<Item> preview(String mchNo, String channelMchNo, Long appRefId) {
        return compare(requireApp(mchNo, channelMchNo, appRefId));
    }

    /// 仅处理用户确认且复查后差异未变的记录
    public AlipayDirectAllocReceiverSyncResult apply(AlipayDirectAllocReceiverSyncParam param) {
        var keys = param.getKeys();
        if (keys == null || keys.isEmpty() || keys.size() > 10000 || keys.stream().anyMatch(StrUtil::isBlank)) {
            // 请选择有效的差异项
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "error.common.validateParams", "keys");
        }
        var app = requireApp(param.getMchNo(), param.getChannelMchNo(), param.getAppRefId());
        return applyChanges(keys, compare(app), row -> save(app, row));
    }

    private AlipayDirectApp requireApp(String mchNo, String channelMchNo, Long appRefId) {
        var merchant = merchantManager.lambdaQuery()
                .eq(AlipayDirectChannelMerchant::getChannelMchNo, channelMchNo)
                .eq(StrUtil.isNotBlank(mchNo), AlipayDirectChannelMerchant::getMchNo, mchNo)
                // 通道商户不存在或不属于当前商户
                .oneOpt().orElseThrow(() -> new DataNotExistException("error.payment.channel.channelMerchantNotExist"));
        var app = appManager.findById(appRefId)
                // 分账接收方应用不存在
                .orElseThrow(() -> new DataNotExistException("error.channel.alipay.allocReceiverAppNotExist"));
        checkOwner(merchant.getMchNo(), channelMchNo, app);
        return app;
    }

    static void checkOwner(String mchNo, String channelMchNo, AlipayDirectApp app) {
        if (StrUtil.isBlank(mchNo) || !Objects.equals(mchNo, app.getMchNo())
                || !Objects.equals(channelMchNo, app.getChannelMchNo())) {
            // 应用不属于当前商户或通道商户
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR,
                    "error.channel.alipay.allocReceiverAppNotBelong");
        }
    }

    private List<Item> compare(AlipayDirectApp app) {
        var credential = assembler.assembleCredential(app.getChannelMchNo(), app);
        var result = channelClient.allocReceiverQuery(new AlipayAllocReceiverQueryReq().setCredential(credential));
        if (result == null || result.getCode() != 0 || result.getData() == null) {
            throw incomplete();
        }
        // 同通道商户的其他应用只参与唯一性冲突检测。
        var local = receiverManager.lambdaQuery()
                .eq(AlipayDirectAllocReceiver::getMchNo, app.getMchNo())
                .eq(AlipayDirectAllocReceiver::getChannelMchNo, app.getChannelMchNo()).list();
        var ids = local.stream().filter(row -> app.getId().equals(row.getDirectAppRefId()))
                .map(AlipayDirectAllocReceiver::getId).toList();
        Set<Long> referenced = ids.isEmpty() ? Set.of() : memberManager.lambdaQuery()
                .in(AllocGroupMember::getReceiverRefId, ids).list().stream()
                .map(AllocGroupMember::getReceiverRefId).collect(Collectors.toSet());
        return diff(app, local, result.getData(), referenced);
    }

    /// 与现有接收方唯一索引一致，按类型和账号哈希匹配。无法识别、脱敏或重复的账号均不能推断缺失。
    static List<Item> diff(AlipayDirectApp app, List<AlipayDirectAllocReceiver> local,
                           List<AlipayAllocReceiverQueryResp> remote, Set<Long> referenced) {
        Map<String, AlipayDirectAllocReceiver> existing = new HashMap<>();
        for (var row : local) {
            String key = row.getReceiverType() + ":" + row.getAccountHash();
            if (existing.put(key, row) != null) {
                throw incomplete();
            }
        }
        List<Item> changes = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (var row : remote) {
            if (row == null || StrUtil.isBlank(row.getReceiverAccount()) || row.getReceiverAccount().contains("*")
                    || !(AllocReceiverTypeEnum.USER_ID.getCode().equals(row.getReceiverType())
                    || AllocReceiverTypeEnum.LOGIN_NAME.getCode().equals(row.getReceiverType()))) {
                throw incomplete();
            }
            String key = row.getReceiverType() + ":" + SecureUtil.sha256(row.getReceiverAccount());
            if (!seen.add(key)) {
                throw incomplete();
            }
            var old = existing.get(key);
            String action;
            if (old == null) {
                action = "add";
            } else if (!app.getId().equals(old.getDirectAppRefId())) {
                action = "conflict";
                old = null;
            } else if (AllocReceiverStatusEnum.BOUND.getCode().equals(old.getStatus())) {
                action = "matched";
            } else if (AllocReceiverStatusEnum.FAIL.getCode().equals(old.getStatus())
                    || AllocReceiverStatusEnum.UNBOUND.getCode().equals(old.getStatus())) {
                action = "restore";
            } else {
                throw incomplete();
            }
            changes.add(item(app, action, row.getReceiverType(), row.getReceiverAccount(),
                    row.getReceiverName(), old, referenced));
        }
        for (var row : local) {
            if (app.getId().equals(row.getDirectAppRefId())
                    && AllocReceiverStatusEnum.BOUND.getCode().equals(row.getStatus())
                    && !seen.contains(row.getReceiverType() + ":" + row.getAccountHash())) {
                changes.add(item(app, "unbound", row.getReceiverType(), row.getReceiverAccount(),
                        row.getReceiverName(), row, referenced));
            }
        }
        return changes;
    }

    /// 差异标识包含归属、应用、档案状态、分账组引用以及展示字段，防止旧预览跨范围提交。
    private static Item item(AlipayDirectApp app, String action, String type, String account, String name,
                             AlipayDirectAllocReceiver row, Set<Long> referenced) {
        Long id = row == null ? null : row.getId();
        String status = row == null ? null : row.getStatus();
        boolean inGroup = id != null && referenced.contains(id);
        String key = SecureUtil.sha256(Arrays.asList(app.getMchNo(), app.getChannelMchNo(), app.getId(),
                app.getAliAppId(), action, type, SecureUtil.sha256(account), name, id, status, inGroup).toString());
        return new Item(key, action, type, account, name, id, status, inGroup);
    }

    static AlipayDirectAllocReceiverSyncResult applyChanges(Set<String> selected, List<Item> rows, Predicate<Item> save) {
        int applied = 0;
        int failed = 0;
        for (Item row : rows) {
            if (!selected.contains(row.key()) || !Set.of("add", "restore", "unbound").contains(row.action())) {
                continue;
            }
            try {
                if (save.test(row)) {
                    applied++;
                }
            } catch (RuntimeException e) {
                failed++;
                log.warn("同步支付宝分账接收方失败: id={}, action={}, error={}",
                        row.receiverId(), row.action(), e.getClass().getSimpleName());
            }
        }
        return new AlipayDirectAllocReceiverSyncResult(applied, selected.size() - applied - failed, failed);
    }

    private boolean save(AlipayDirectApp app, Item row) {
        var now = OffsetDateTime.now();
        String hash = SecureUtil.sha256(row.receiverAccount());
        if ("add".equals(row.action())) {
            if (receiverManager.existsByChannelMchNoAndTypeAndHash(app.getChannelMchNo(), row.receiverType(), hash)) {
                return false;
            }
            var receiver = new AlipayDirectAllocReceiver().setChannelMchNo(app.getChannelMchNo())
                    .setDirectAppRefId(app.getId()).setReceiverType(row.receiverType())
                    .setReceiverAccount(row.receiverAccount()).setAccountHash(hash).setReceiverName(row.receiverName())
                    .setBindTime(now).setStatus(AllocReceiverStatusEnum.BOUND.getCode());
            receiver.setMchNo(app.getMchNo());
            return receiverManager.save(receiver) == 1;
        }
        // 条件更新保留档案主键、别名和组成员关系，并发改绑或状态改变则跳过。
        boolean unbound = "unbound".equals(row.action());
        return receiverManager.lambdaUpdate()
                .eq(AlipayDirectAllocReceiver::getId, row.receiverId())
                .eq(AlipayDirectAllocReceiver::getMchNo, app.getMchNo())
                .eq(AlipayDirectAllocReceiver::getChannelMchNo, app.getChannelMchNo())
                .eq(AlipayDirectAllocReceiver::getDirectAppRefId, app.getId())
                .eq(AlipayDirectAllocReceiver::getReceiverType, row.receiverType())
                .eq(AlipayDirectAllocReceiver::getAccountHash, hash)
                .eq(AlipayDirectAllocReceiver::getStatus, row.status())
                .set(AlipayDirectAllocReceiver::getStatus,
                        unbound ? AllocReceiverStatusEnum.UNBOUND.getCode() : AllocReceiverStatusEnum.BOUND.getCode())
                .set(AlipayDirectAllocReceiver::getErrorMsg, null)
                .set(!unbound, AlipayDirectAllocReceiver::getBindTime, now)
                .set(AlipayDirectAllocReceiver::getUnbindTime, unbound ? now : null)
                .update();
    }

    /// 支付宝分账关系查询失败或数据不完整
    private static BizInfoException incomplete() {
        return new BizInfoException(DaxPayErrorCode.TRADE_FAIL, "error.channel.alipay.allocReceiverQueryFailed");
    }
}
