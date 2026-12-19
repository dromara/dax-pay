package cn.daxpay.open.channel.yeepay.strategy.complaint;

import cn.daxpay.open.channel.yeepay.client.YeepayChannelClient;
import cn.daxpay.open.channel.yeepay.client.credential.YeepaySdkCredential;
import cn.daxpay.open.channel.yeepay.client.req.YeepayComplaintReq;
import cn.daxpay.open.channel.yeepay.service.direct.YeepayDirectConfigAssembler;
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

import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/// # 易宝微信账单投诉
@Service
@RequiredArgsConstructor
public class YeepayComplaintStrategy extends AbsComplaintStrategy {

    private static final String SOURCE = "WECHAT_BILL";
    private static final int LIMIT = 100;
    private static final Set<String> WRITABLE_STATES = Set.of("PENDING", "PROCESSING");

    private final YeepayChannelClient client;
    private final YeepayDirectConfigAssembler directAssembler;
    private final ChannelMerchantManager merchantManager;

    @Value("${daxpay.platform.config.complaint-yeepay-write-enabled:false}")
    private boolean writeEnabled;

    @Override
    public String getChannel() {
        return ChannelEnum.YEE_PAY.getCode();
    }

    @Override
    public boolean supportsProduct(String product) {
        return ProductEnum.YEE_PAY.getCode().equals(product);
    }

    @Override
    public Set<ComplaintPlatformEnum> getPlatforms() {
        return Set.of(ComplaintPlatformEnum.WECHAT);
    }

    @Override
    public Set<ComplaintAbility> getAbilities(ComplaintPlatformEnum platform) {
        if (platform == ComplaintPlatformEnum.WECHAT && !writeEnabled) {
            return Set.of(ComplaintAbility.SYNC, ComplaintAbility.SYNC_ONE, ComplaintAbility.IMAGE);
        }
        return platform == ComplaintPlatformEnum.WECHAT
                ? Set.of(ComplaintAbility.SYNC, ComplaintAbility.SYNC_ONE, ComplaintAbility.REPLY,
                        ComplaintAbility.FINISH, ComplaintAbility.IMAGE)
                : Set.of();
    }

    @Override
    public ComplaintReplyLimit getReplyLimit(ComplaintPlatformEnum platform) {
        return new ComplaintReplyLimit(200, 0);
    }

    @Override
    public List<ComplaintSyncBo> doSyncList(ComplaintSyncContext context) {
        if (!ComplaintPlatformEnum.WECHAT.getCode().equals(context.getPlatform())) {
            // 易宝工单平台不支持处理
            throw failure("pay.complaintExtension.unsupported");
        }
        var credential = credential(context.getMchNo(), context.getChannelMchNo(), context.getProduct());
        var start = context.getStartTime().withOffsetSameInstant(ZoneOffset.ofHours(8)).toLocalDate();
        var end = context.getEndTime().withOffsetSameInstant(ZoneOffset.ofHours(8)).toLocalDate();
        var items = new ArrayList<ComplaintSyncBo>();
        while (!start.isAfter(end)) {
            var windowEnd = start.plusDays(29);
            if (windowEnd.isAfter(end)) {
                windowEnd = end;
            }
            readWindow(credential, start.toString(), windowEnd.toString(), context, items);
            start = windowEnd.plusDays(1);
        }
        return items;
    }

    private void readWindow(YeepaySdkCredential credential, String start, String end, ComplaintSyncContext context,
                            List<ComplaintSyncBo> items) {
        var seen = new HashSet<String>();
        int fetched = 0;
        for (int page = 1; page <= 100; page++) {
            var response = execute(credential, "list", Map.of("startTime", start, "endTime", end,
                    "merchantNo", credential.getMerchantNo(), "complaintSource", SOURCE,
                    "page", Integer.toString(page), "limit", Integer.toString(LIMIT)));
            var rows = response.getJSONArray("list");
            int size = rows == null ? 0 : rows.size();
            Long count = response.getLong("count");
            if (rows == null && !Long.valueOf(0).equals(count)) {
                // 易宝投诉分页未返回列表
                throw failure("pay.complaintExtension.page");
            }
            for (int i = 0; i < size; i++) {
                var row = rows.getJSONObject(i);
                if (row == null) {
                    // 单条工单数据缺失，跳过后继续读取本页。
                    context.reportFailure("pay.complaintExtension.owner", failure("pay.complaintExtension.owner"));
                    continue;
                }
                String id = row.getStr("complaintNo");
                if (StrUtil.isNotBlank(id) && !seen.add(id)) {
                    // 易宝投诉分页返回重复工单
                    throw failure("pay.complaintExtension.page");
                }
                ComplaintSyncBo item;
                try {
                    item = mapComplaint(credential, row);
                } catch (RuntimeException e) {
                    // 工单归属或报文校验失败
                    context.reportFailure("pay.complaintExtension.owner", e);
                    continue;
                }
                if (context.isWithNegos()) {
                    try {
                        item.setNegos(history(credential, id));
                    } catch (RuntimeException e) {
                        // 协商历史查询失败
                        context.reportFailure("pay.complaintExtension.history", e);
                    }
                }
                context.accept(item, items);
            }
            fetched += size;
            if (count != null && fetched >= count || count == null && size < LIMIT) {
                return;
            }
            if (size == 0) {
                // 易宝投诉分页提前返回空页
                throw failure("pay.complaintExtension.page");
            }
        }
        // 易宝投诉分页超出查询上限
        throw failure("pay.complaintExtension.page");
    }

    @Override
    public ComplaintSyncBo doSyncOne(SingleComplaintContext context) {
        if (!ComplaintPlatformEnum.WECHAT.getCode().equals(context.getPlatform())) {
            // 易宝工单平台不支持处理
            throw failure("pay.complaintExtension.unsupported");
        }
        var credential = credential(context.getMchNo(), context.getChannelMchNo(), context.getProduct());
        var item = detail(credential, context.getChannelComplaintId());
        return item.setNegos(history(credential, item.getChannelComplaintId()));
    }

    private ComplaintSyncBo detail(YeepaySdkCredential credential, String id) {
        var row = execute(credential, "details", Map.of("complaintNo", id, "complaintSource", SOURCE));
        if (!id.equals(row.getStr("complaintNo"))) {
            // 易宝投诉详情编号不一致
            throw failure("pay.complaintExtension.owner");
        }
        return mapComplaint(credential, row);
    }

    private ComplaintSyncBo mapComplaint(YeepaySdkCredential credential, JSONObject row) {
        String id = row.getStr("complaintNo");
        if (StrUtil.hasBlank(id, row.getStr("complaintTime"))
                || !credential.getMerchantNo().equals(row.getStr("merchantNo"))) {
            // 易宝投诉回包缺少可验证的商户归属
            throw failure("pay.complaintExtension.owner");
        }
        String rawStatus = row.getStr("complaintState", "");
        var status = switch (rawStatus) {
            case "PROCESSED" -> ComplaintStatusEnum.FINISHED;
            case "PROCESSING" -> ComplaintStatusEnum.PROCESSING;
            default -> ComplaintStatusEnum.PENDING;
        };
        var amount = row.getBigDecimal("amount");
        return new ComplaintSyncBo().setPlatform(ComplaintPlatformEnum.WECHAT.getCode())
                .setChannelComplaintId(id).setChannelStatus(rawStatus).setStatus(status.getCode())
                .setComplaintTime(OffsetDateTimeParseUtil.parse(row.getStr("complaintTime")))
                .setComplaintType(row.getStr("problemType")).setComplaintReason(row.getStr("problemDescription"))
                .setComplaintContent(row.getStr("complaintDetail")).setOutTradeNo(row.getStr("merchantOrderNo"))
                .setAmount(amount == null ? null : amount.movePointRight(2).longValueExact())
                .setImageUrls(listMedia(row));
    }

    private List<String> listMedia(JSONObject row) {
        var groups = row.getJSONArray("complaintMediaDTOList");
        var urls = new ArrayList<String>();
        if (groups != null) {
            for (int i = 0; i < groups.size(); i++) {
                urls.addAll(media(groups.getJSONObject(i)));
            }
        }
        return urls;
    }

    private List<String> media(JSONObject group) {
        var urls = group == null ? null : group.getJSONArray("mediaUrlList");
        return urls == null ? List.of() : urls.toList(String.class);
    }

    private List<ComplaintNegoSyncBo> history(YeepaySdkCredential credential, String id) {
        var rows = execute(credential, "negotiation-history", Map.of("complaintNo", id)).getJSONArray("list");
        var notes = new ArrayList<ComplaintNegoSyncBo>();
        if (rows == null) {
            return notes;
        }
        for (int i = 0; i < rows.size(); i++) {
            var row = rows.getJSONObject(i);
            if (StrUtil.isBlank(row.getStr("logId"))) {
                // 易宝投诉协商历史缺少编号
                throw failure("pay.complaintExtension.owner");
            }
            String type = row.getStr("operateType", "");
            String direction = type.startsWith("MERCHANT_") ? "merchant"
                    : type.startsWith("USER_") && !type.endsWith("_SYSTEM_MESSAGE") ? "user" : "system";
            String time = row.getStr("operateTime");
            notes.add(new ComplaintNegoSyncBo().setChannelNegoId(row.getStr("logId")).setDirection(direction)
                    .setContent(row.getStr("operateDetails")).setImageUrls(media(row.getJSONObject("complaintMediaDTO")))
                    .setNegoTime(OffsetDateTimeParseUtil.parse(time)));
        }
        return notes;
    }

    @Override
    public byte[] doDownloadImage(DownloadImageContext context) {
        var complaint = context.getComplaint();
        var credential = credential(complaint.getMchNo(), complaint.getChannelMchNo(), complaint.getProduct());
        String id = complaint.getChannelComplaintId();
        String url = context.getMediaId();
        if (!detail(credential, id).getImageUrls().contains(url)
                && history(credential, id).stream().noneMatch(n -> n.getImageUrls().contains(url))) {
            // 图片不属于当前易宝投诉
            throw failure("pay.complaintExtension.image");
        }
        String picture = execute(credential, "download-pic", Map.of("complaintNo", id,
                "pictureUrl", url, "fileType", "IMAGE")).getStr("picture");
        if (StrUtil.isBlank(picture)) {
            // 易宝投诉图片返回为空
            throw failure("pay.complaintExtension.image");
        }
        return Base64.getDecoder().decode(picture);
    }

    @Override
    public void doReply(ReplyContext context) {
        String content = context.getContent();
        if (StrUtil.isBlank(content) || content.codePointCount(0, content.length()) > 200
                || context.getImageIds() != null && !context.getImageIds().isEmpty()) {
            // 易宝投诉仅支持 200 字以内的文字回复
            throw failure("pay.complaintExtension.yeepayText");
        }
        var complaint = context.getComplaint();
        var credential = checkOperation(complaint);
        execute(credential, "feedback", Map.of("complaintNo", complaint.getChannelComplaintId(),
                "complaintSource", SOURCE, "feedbackType", "GENERAL", "feedbackContent", content));
    }

    @Override
    public void doFinish(FinishContext context) {
        var complaint = context.getComplaint();
        var credential = checkOperation(complaint);
        execute(credential, "success", Map.of("complaintNo", complaint.getChannelComplaintId()));
    }

    private YeepaySdkCredential checkOperation(PayComplaint complaint) {
        if (!writeEnabled) {
            // 通道投诉处理尚未启用
            throw failure("pay.complaintExtension.unsupported");
        }
        if (!ComplaintPlatformEnum.WECHAT.getCode().equals(complaint.getPlatform())) {
            // 易宝工单平台不支持处理
            throw failure("pay.complaintExtension.unsupported");
        }
        var credential = credential(complaint.getMchNo(), complaint.getChannelMchNo(), complaint.getProduct());
        if (!WRITABLE_STATES.contains(detail(credential, complaint.getChannelComplaintId()).getChannelStatus())) {
            // 当前易宝工单状态不支持处理
            throw failure("pay.complaintExtension.unsupported");
        }
        return credential;
    }

    private YeepaySdkCredential credential(String mchNo, String channelMchNo, String product) {
        merchantManager.findByChannelMchNo(channelMchNo)
                .filter(item -> Objects.equals(mchNo, item.getMchNo()) && Objects.equals(product, item.getProduct()))
                .filter(item -> supportsProduct(item.getProduct()))
                // 易宝投诉商户归属校验失败
                .orElseThrow(() -> failure("pay.complaintExtension.owner"));
        var credential = directAssembler.buildConfig(mchNo, channelMchNo, null);
        if (StrUtil.isBlank(credential.getMerchantNo())) {
            // 缺少易宝商户编号
            throw failure("pay.complaintExtension.owner");
        }
        return credential;
    }

    private JSONObject execute(YeepaySdkCredential credential, String operation, Map<String, String> params) {
        boolean write = "feedback".equals(operation) || "success".equals(operation);
        DaxResult<String> result;
        try {
            result = client.complaint(new YeepayComplaintReq(credential, operation, params));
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
            // 易宝投诉接口调用失败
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
        String code = response.getStr("code");
        // 缺少业务码或仅收到受理回执时，不能认定写操作失败并再次提交。
        if (write && StrUtil.isBlank(code)) {
            throw new ComplaintWriteUncertainException(null);
        }
        if (!"00000".equals(code)) {
            // 投诉通道请求失败
            throw failure("pay.complaintExtension.query");
        }
        return response;
    }

    private BizInfoException failure(String key) {
        return new BizInfoException(CommonCode.FAIL_CODE, key);
    }
}
