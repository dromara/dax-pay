package cn.daxpay.open.platform.core.code;

/// # web请求attribute键常量
///
/// request attribute 与请求头不同, 无法由客户端伪造, 只能由服务端拦截器/过滤器写入,
/// 适合承载"服务端已核实"语义的信任标记。
public interface WebAttributeCode {

    /// 已核实的身份域编码(值为 [ClientEnum] 的 code), 由身份域守卫拦截器在
    /// 请求头与会话身份域双重校验通过后写入; mch_no 租户隔离的跳过判定只认此标记,
    /// 不信任可伪造的 `x-client-code` 请求头
    String VERIFIED_CLIENT_CODE = "daxpay.verified-client-code";
}
