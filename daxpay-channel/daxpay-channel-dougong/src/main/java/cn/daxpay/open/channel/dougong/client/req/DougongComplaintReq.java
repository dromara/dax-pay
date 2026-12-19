package cn.daxpay.open.channel.dougong.client.req;

import cn.daxpay.open.channel.dougong.client.credential.DougongSdkCredential;

import java.util.Map;

/// 斗拱投诉子应用请求
public record DougongComplaintReq(DougongSdkCredential credential, String operation, Map<String, String> params) {
}
