package cn.daxpay.open.channel.yeepay.client.req;

import cn.daxpay.open.channel.yeepay.client.credential.YeepaySdkCredential;

import java.util.Map;

/// 易宝投诉子应用请求
public record YeepayComplaintReq(YeepaySdkCredential credential, String operation, Map<String, String> params) {
}
