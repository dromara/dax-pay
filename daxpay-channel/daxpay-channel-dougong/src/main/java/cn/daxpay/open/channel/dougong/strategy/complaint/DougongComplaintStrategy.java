package cn.daxpay.open.channel.dougong.strategy.complaint;

import cn.daxpay.open.channel.dougong.client.DougongChannelClient;
import cn.daxpay.open.channel.dougong.client.credential.DougongSdkCredential;
import cn.daxpay.open.channel.dougong.client.req.DougongComplaintReq;
import cn.daxpay.open.channel.dougong.service.isv.DougongIsvConfigAssembler;
import cn.daxpay.open.payment.common.result.DaxResult;
import cn.daxpay.open.payment.merchant.dao.channel.ChannelMerchantManager;
import cn.daxpay.open.payment.strategy.complaint.AbsComplaintStrategy;
import cn.daxpay.open.payment.strategy.complaint.ComplaintAbility;
import cn.daxpay.open.payment.strategy.complaint.DownloadImageContext;
import cn.daxpay.open.payment.strategy.complaint.FinishContext;
import cn.daxpay.open.payment.strategy.complaint.ComplaintReplyLimit;
import cn.daxpay.open.payment.strategy.complaint.ReplyContext;
import cn.daxpay.open.payment.strategy.complaint.SingleComplaintContext;
import cn.daxpay.open.payment.strategy.complaint.ComplaintSyncContext;
import cn.daxpay.open.payment.trade.complaint.bo.ComplaintSyncBo;
import cn.daxpay.open.payment.trade.complaint.exception.ComplaintWriteUncertainException;
import cn.daxpay.open.payment.trade.complaint.bo.ComplaintNegoSyncBo;
import cn.daxpay.open.payment.trade.complaint.dao.PayComplaintManager;
import cn.daxpay.open.payment.trade.complaint.entity.PayComplaint;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintPlatformEnum;
import cn.daxpay.open.payment.trade.complaint.enums.ComplaintStatusEnum;
import cn.daxpay.open.platform.common.json.util.OffsetDateTimeParseUtil;
import cn.daxpay.open.platform.core.code.CommonCode;
import cn.daxpay.open.platform.core.enums.pay.channel.ChannelEnum;
import cn.daxpay.open.platform.core.enums.pay.channel.ProductEnum;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/// # 斗拱投诉同步和处理
@Service
@RequiredArgsConstructor
public class DougongComplaintStrategy extends AbsComplaintStrategy {

    private static final int PAGE_SIZE = 50;
    private static final int MAX_PAGES = 100;
    private static final Set<String> WECHAT_WRITABLE = Set.of("PENDING", "PROCESSING");
    private static final Set<String> ALIPAY_FINISHED = Set.of(
            "A-PROCESSED", "A-OVERDUE_PROCESSED", "A-DROP_COMPLAIN", "A-DROP_OVERDUE_COMPLAIN",
            "A-DROP_PROCESSED", "A-DROP_OVERDUE_PROCESSED");

    private final DougongChannelClient client;
    private final DougongIsvConfigAssembler configAssembler;
    private final ChannelMerchantManager merchantManager;

    @Value("${daxpay.platform.config.complaint-dougong-write-enabled:false}")
    private boolean writeEnabled;
    private final PayComplaintManager complaintManager;

    @Override
    public String getChannel() {
        return ChannelEnum.HUIFU.getCode();
    }

    @Override
    public boolean supportsProduct(String product) {
        return ProductEnum.DOUGONG_PAY.getCode().equals(product);
    }

    @Override
    public Set<ComplaintPlatformEnum> getPlatforms() {
        return Set.of(ComplaintPlatformEnum.WECHAT, ComplaintPlatformEnum.ALIPAY);
    }

    @Override
    public Set<ComplaintAbility> getAbilities(ComplaintPlatformEnum platform) {
        if (platform == ComplaintPlatformEnum.WECHAT && !writeEnabled) {
            return Set.of(ComplaintAbility.SYNC, ComplaintAbility.SYNC_ONE, ComplaintAbility.IMAGE);
        }
        if (platform == ComplaintPlatformEnum.WECHAT) {
            return Set.of(ComplaintAbility.SYNC, ComplaintAbility.SYNC_ONE, ComplaintAbility.REPLY,
                    ComplaintAbility.FINISH, ComplaintAbility.IMAGE);
        }
        return platform == ComplaintPlatformEnum.ALIPAY ? Set.of(ComplaintAbility.SYNC, ComplaintAbility.SYNC_ONE) : Set.of();
    }

    @Override
    public ComplaintReplyLimit getReplyLimit(ComplaintPlatformEnum platform) {
        return new ComplaintReplyLimit(ComplaintReplyLimit.DEFAULT.maxContentLength(), 0);
    }

    @Override
    public List<ComplaintSyncBo> doSyncList(ComplaintSyncContext context) {
        var credential = credential(context.getMchNo(), context.getChannelMchNo(), context.getProduct());
        var platform = ComplaintPlatformEnum.findByCodeOrNull(context.getPlatform());
        if (platform == null || !getPlatforms().contains(platform)) {
            // 斗拱投诉平台无效
            throw failure("pay.complaintExtension.owner");
        }
        var complaints = new ArrayList<ComplaintSyncBo>();
        readWindow(credential, platform, context.getStartTime().withOffsetSameInstant(ZoneOffset.ofHours(8)).toLocalDate().toString(),
                context.getEndTime().withOffsetSameInstant(ZoneOffset.ofHours(8)).toLocalDate().toString(), context, complaints);
        return complaints;
    }

    @Override
    public ComplaintSyncBo doSyncOne(SingleComplaintContext context) {
        var existing = complaintManager.findByChannelAndPlatformAndChannelComplaintId(
                        getChannel(), context.getPlatform(), context.getChannelComplaintId())
                .filter(item -> Objects.equals(item.getMchNo(), context.getMchNo())
                        && Objects.equals(item.getChannelMchNo(), context.getChannelMchNo()))
                // 未找到斗拱投诉原始日期
                .orElseThrow(() -> failure("pay.complaintExtension.owner"));
        var credential = credential(context.getMchNo(), context.getChannelMchNo(), context.getProduct());
        var platform = ComplaintPlatformEnum.findByCodeOrNull(context.getPlatform());
        if (platform == null || !getPlatforms().contains(platform) || existing.getComplaintTime() == null) {
            // 斗拱投诉平台或原始日期无效
            throw failure("pay.complaintExtension.owner");
        }
        String date = existing.getComplaintTime().withOffsetSameInstant(ZoneOffset.ofHours(8)).toLocalDate().toString();
        String operation = platform == ComplaintPlatformEnum.WECHAT ? "wechat-list" : "alipay-list";
        var response = execute(credential, operation, Map.of("huifu_id", credential.getMerchantNo(),
                "begin_date", date, "end_date", date, "complaint_id", context.getChannelComplaintId()));
        var rows = response.getJSONArray("complaint_list");
        if (rows == null || rows.size() != 1
                || !context.getChannelComplaintId().equals(rows.getJSONObject(0).getStr("complaint_id"))) {
            // 斗拱投诉回查未返回指定工单
            throw failure("pay.complaintExtension.owner");
        }
        return mapOwnedComplaint(credential, rows.getJSONObject(0), platform, true);
    }

    private void readWindow(DougongSdkCredential credential, ComplaintPlatformEnum platform, String start, String end,
                            ComplaintSyncContext context, List<ComplaintSyncBo> complaints) {
        var seen = new HashSet<String>();
        int offset = 0;
        String operation = platform == ComplaintPlatformEnum.WECHAT ? "wechat-list" : "alipay-list";
        for (int page = 0; page < MAX_PAGES; page++) {
            var response = execute(credential, operation, Map.of("huifu_id", credential.getMerchantNo(),
                    "begin_date", start, "end_date", end,
                    "offset", Integer.toString(offset), "limit", Integer.toString(PAGE_SIZE)));
            var rows = response.getJSONArray("complaint_list");
            int size = rows == null ? 0 : rows.size();
            Long total = response.getLong("total_count");
            if (rows == null && !Long.valueOf(0).equals(total)) {
                // 斗拱投诉分页未返回列表
                throw failure("pay.complaintExtension.page");
            }
            for (int i = 0; i < size; i++) {
                var row = rows.getJSONObject(i);
                if (row == null) {
                    // 单条工单数据缺失，跳过后继续读取本页。
                    context.reportFailure("pay.complaintExtension.owner", failure("pay.complaintExtension.owner"));
                    continue;
                }
                String id = row.getStr("complaint_id");
                if (StrUtil.isBlank(id)) {
                    // 工单缺少投诉编号
                    context.reportFailure("pay.complaintExtension.owner", failure("pay.complaintExtension.owner"));
                    continue;
                }
                if (!seen.add(id)) {
                    // 斗拱投诉分页出现重复记录
                    throw failure("pay.complaintExtension.page");
                }
                ComplaintSyncBo item;
                try {
                    item = mapOwnedComplaint(credential, row, platform, false);
                } catch (RuntimeException e) {
                    // 工单归属或报文校验失败
                    context.reportFailure("pay.complaintExtension.owner", e);
                    continue;
                }
                if (context.isWithNegos() && platform == ComplaintPlatformEnum.WECHAT
                        && StrUtil.isNotBlank(row.getStr("mchid"))) {
                    try {
                        item.setNegos(history(credential, id, row.getStr("mchid")));
                    } catch (RuntimeException e) {
                        // 协商历史查询失败
                        context.reportFailure("pay.complaintExtension.history", e);
                    }
                }
                context.accept(item, complaints);
            }
            offset += size;
            if (total != null && offset >= total || total == null && size < PAGE_SIZE) {
                return;
            }
            if (size == 0) {
                // 斗拱投诉分页提前返回空页
                throw failure("pay.complaintExtension.page");
            }
        }
        // 斗拱投诉分页超出查询上限
        throw failure("pay.complaintExtension.page");
    }

    private ComplaintSyncBo mapOwnedComplaint(DougongSdkCredential credential, JSONObject row,
                                               ComplaintPlatformEnum platform, boolean withNegos) {
        if (StrUtil.isBlank(row.getStr("complaint_time"))
                || !credential.getMerchantNo().equals(row.getStr("huifu_id"))) {
            // 斗拱投诉回包缺少可验证的商户归属
            throw failure("pay.complaintExtension.owner");
        }
        String rawStatus = row.getStr("complaint_state", "");
        boolean finished = platform == ComplaintPlatformEnum.WECHAT
                ? "PROCESSED".equals(rawStatus) : ALIPAY_FINISHED.contains(rawStatus);
        var status = finished ? ComplaintStatusEnum.FINISHED
                : "PROCESSING".equals(rawStatus) ? ComplaintStatusEnum.PROCESSING : ComplaintStatusEnum.PENDING;
        var item = new ComplaintSyncBo()
                .setPlatform(platform.getCode())
                .setChannelComplaintId(row.getStr("complaint_id"))
                .setStatus(status.getCode())
                .setChannelStatus(rawStatus)
                .setComplaintTime(parseTime(row.getStr("complaint_time")))
                .setComplaintType(row.getStr("problem_type"))
                .setComplaintReason(row.getStr("problem_description"))
                .setComplaintContent(row.getStr("complaint_detail"))
                .setAmount(row.getLong("amount"))
                .setOutTradeNo(row.getStr("out_trade_no"))
                .setRawJson(new JSONObject().set("huifu_id", row.getStr("huifu_id"))
                        .set("complainted_mchid", row.getStr("complainted_mchid"))
                        .set("mchid", row.getStr("mchid")).toString());
        if (platform == ComplaintPlatformEnum.WECHAT) {
            item.setImageUrls(mediaUrls(row, "complaint_media_list"));
            if (withNegos && StrUtil.isNotBlank(row.getStr("mchid"))) {
                item.setNegos(history(credential, item.getChannelComplaintId(), row.getStr("mchid")));
            }
        }
        return item;
    }

    private List<ComplaintNegoSyncBo> history(DougongSdkCredential credential, String id, String mchid) {
        var notes = new ArrayList<ComplaintNegoSyncBo>();
        var seen = new HashSet<String>();
        int offset = 0;
        int limit = 40;
        for (int page = 0; page < MAX_PAGES; page++) {
            var response = execute(credential, "history", Map.of("complaint_id", id, "mch_id", mchid,
                    "offset", Integer.toString(offset), "limit", Integer.toString(limit)));
            var rows = response.getJSONArray("complaint_history_list");
            int size = rows == null ? 0 : rows.size();
            Long total = response.getLong("total_count");
            if (rows == null && !Long.valueOf(0).equals(total)) {
                // 斗拱投诉分页未返回列表
                throw failure("pay.complaintExtension.page");
            }
            for (int i = 0; i < size; i++) {
                var row = rows.getJSONObject(i);
                String logId = row.getStr("log_id");
                if (StrUtil.isBlank(logId) || !seen.add(logId)) {
                    // 斗拱投诉协商分页出现空编号或重复记录
                    throw failure("pay.complaintExtension.page");
                }
                String type = row.getStr("operate_type", "");
                String direction = type.startsWith("MERCHANT_") ? "merchant"
                        : type.startsWith("USER_") && !type.endsWith("_SYSTEM_MESSAGE") ? "user" : "system";
                notes.add(new ComplaintNegoSyncBo().setChannelNegoId(logId).setDirection(direction)
                        .setContent(row.getStr("operate_details")).setNegoTime(parseTime(row.getStr("operate_time")))
                        .setImageUrls(mediaUrls(row, "complaint_media_list")));
            }
            offset += size;
            if (total != null && offset >= total || total == null && size < limit) {
                return notes;
            }
            if (size == 0) {
                // 斗拱投诉协商分页提前返回空页
                throw failure("pay.complaintExtension.page");
            }
        }
        // 斗拱投诉协商分页超出查询上限
        throw failure("pay.complaintExtension.page");
    }

    private OffsetDateTime parseTime(String value) {
        // 斗拱带偏移量的时间可能在偏移前补空格，无偏移的时间由公共解析器按东八区解释。
        return OffsetDateTimeParseUtil.parse(value.replace(" +", "+").replace(" -", "-"));
    }

    private List<String> mediaUrls(JSONObject row, String key) {
        var groups = row.getJSONArray(key);
        var urls = new ArrayList<String>();
        if (groups != null) {
            for (int i = 0; i < groups.size(); i++) {
                var media = groups.getJSONObject(i).getJSONArray("media_url");
                if (media != null) {
                    urls.addAll(media.toList(String.class));
                }
            }
        }
        return urls;
    }

    @Override
    public byte[] doDownloadImage(DownloadImageContext context) {
        var complaint = context.getComplaint();
        var item = syncCurrent(complaint);
        String url = context.getMediaId();
        if (!item.getImageUrls().contains(url) && item.getNegos().stream().noneMatch(n -> n.getImageUrls().contains(url))) {
            // 图片不属于当前斗拱投诉
            throw failure("pay.complaintExtension.image");
        }
        var credential = credential(complaint.getMchNo(), complaint.getChannelMchNo(), complaint.getProduct());
        var response = execute(credential, "image", Map.of("complaint_id", complaint.getChannelComplaintId(),
                "media_url", url));
        String encoded = response.getStr("media_data");
        if (StrUtil.isBlank(encoded)) {
            // 斗拱投诉图片返回为空
            throw failure("pay.complaintExtension.image");
        }
        return Base64.getDecoder().decode(encoded);
    }

    private ComplaintSyncBo syncCurrent(PayComplaint complaint) {
        return doSyncOne(new SingleComplaintContext().setMchNo(complaint.getMchNo())
                .setChannelMchNo(complaint.getChannelMchNo()).setProduct(complaint.getProduct())
                .setPlatform(complaint.getPlatform()).setChannelComplaintId(complaint.getChannelComplaintId()));
    }

    @Override
    public void doReply(ReplyContext context) {
        if (StrUtil.isBlank(context.getContent())
                || context.getContent().codePointCount(0, context.getContent().length()) > ComplaintReplyLimit.DEFAULT.maxContentLength()
                || context.getImageIds() != null && !context.getImageIds().isEmpty()) {
            // 斗拱投诉暂只支持文字回复
            throw failure("pay.complaintExtension.dougongText");
        }
        operate(context.getComplaint(), "reply", context.getContent());
    }

    @Override
    public void doFinish(FinishContext context) {
        operate(context.getComplaint(), "complete", null);
    }

    private void operate(PayComplaint complaint, String operation, String content) {
        if (!writeEnabled) {
            // 通道投诉处理尚未启用
            throw failure("pay.complaintExtension.unsupported");
        }
        if (!ComplaintPlatformEnum.WECHAT.getCode().equals(complaint.getPlatform())) {
            // 当前斗拱工单状态不支持处理
            throw failure("pay.complaintExtension.unsupported");
        }
        var current = syncCurrent(complaint);
        if (!WECHAT_WRITABLE.contains(current.getChannelStatus())) {
            // 当前斗拱工单状态不支持处理
            throw failure("pay.complaintExtension.unsupported");
        }
        var credential = credential(complaint.getMchNo(), complaint.getChannelMchNo(), complaint.getProduct());
        var identity = JSONUtil.parseObj(current.getRawJson());
        String complainedMchid = identity.getStr("complainted_mchid");
        String mchid = identity.getStr("mchid");
        if (!credential.getMerchantNo().equals(identity.getStr("huifu_id"))
                || StrUtil.hasBlank(complainedMchid, mchid)) {
            // 斗拱投诉缺少已验证的商户身份
            throw failure("pay.complaintExtension.owner");
        }
        var params = new HashMap<>(Map.of("complaint_id", complaint.getChannelComplaintId(),
                "complainted_mchid", complainedMchid, "mch_id", mchid));
        if ("reply".equals(operation)) {
            params.put("response_content", content);
        }
        execute(credential, operation, params);
    }

    private DougongSdkCredential credential(String mchNo, String channelMchNo, String product) {
        var merchant = merchantManager.findByChannelMchNo(channelMchNo)
                .filter(item -> Objects.equals(mchNo, item.getMchNo()) && Objects.equals(product, item.getProduct()))
                // 斗拱通道商户归属校验失败
                .orElseThrow(() -> failure("pay.complaintExtension.owner"));
        if (!supportsProduct(merchant.getProduct())) {
            // 当前产品不支持斗拱投诉
            throw failure("pay.complaintExtension.unsupported");
        }
        var credential = configAssembler.buildConfig(mchNo, channelMchNo, null);
        if (StrUtil.isBlank(credential.getMerchantNo())) {
            // 缺少汇付商户号
            throw failure("pay.complaintExtension.owner");
        }
        return credential;
    }

    private JSONObject execute(DougongSdkCredential credential, String operation, Map<String, String> params) {
        boolean write = "reply".equals(operation) || "complete".equals(operation);
        DaxResult<String> result;
        try {
            result = client.complaint(new DougongComplaintReq(credential, operation, params));
        } catch (RuntimeException e) {
            if (write) {
                throw new ComplaintWriteUncertainException(e);
            }
            throw e;
        }
        if (result == null || result.getCode() != 0 || StrUtil.isBlank(result.getData())
                || !JSONUtil.isTypeJSONObject(result.getData())) {
            if (write) {
                throw new ComplaintWriteUncertainException(null);
            }
            // 斗拱投诉接口调用失败
            throw failure("pay.complaintExtension.query");
        }
        JSONObject response;
        try {
            response = JSONUtil.parseObj(result.getData());
        } catch (RuntimeException e) {
            if (write) {
                throw new ComplaintWriteUncertainException(e);
            }
            throw e;
        }
        String code = response.getStr("resp_code");
        // 缺少业务码或仅收到受理回执时，不能认定写操作失败并再次提交。
        if (write && (StrUtil.isBlank(code) || "00000100".equals(code))) {
            throw new ComplaintWriteUncertainException(null);
        }
        if (!"00000000".equals(code)) {
            // 投诉通道请求失败
            throw failure("pay.complaintExtension.query");
        }
        return response;
    }

    private BizInfoException failure(String key) {
        return new BizInfoException(CommonCode.FAIL_CODE, key);
    }
}
