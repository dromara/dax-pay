package cn.daxpay.open.payment.common.util;

import cn.daxpay.open.platform.common.json.util.JacksonUtil;
import cn.daxpay.open.platform.common.spring.util.WebServletUtil;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.code.CommonErrorCode;
import cn.daxpay.open.platform.core.util.RsaSignUtil;
import cn.hutool.core.util.StrUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.experimental.UtilityClass;

import java.util.Locale;

/// # 如果需要进行签名,
///
/// 1. 参数名ASCII码从小到大排序（字典序）
/// 2. 如果参数的值为空不参与签名
/// 3. 嵌套参数进行平铺
///
/// ## 不变量: 签名串 == 报文规范字面量
///
/// 出参与入参**共用同一条序列化链路**([JacksonUtil], 与 HTTP 报文同一个 ObjectMapper):
/// - 出参签名: 对象 → 同源序列化 → 规范化 → 签名, 故调用方按收到的报文即可验签;
/// - 入参验签: 对象 → 同源序列化 → 规范化 → 比对, 即校验调用方按**平台规范字面量**构造的签名串。
///
/// 禁止改回 hutool `JsonUtil` 重序列化: 它的时间格式与报文序列化器不一致
/// (无法处理无时区时间, 且会改写时间精度), 是历史上验签失败的根因。
///
/// ## 待签串的两代口径(过渡期服务端双轨兼容)
/// - 旧口径: 只对请求体(去 sign 后的扁平串)生成待签串;
/// - 新口径: `HTTP方法大写 + "\n" + 请求路径(不含 query 与 contextPath) + "\n" + 旧待签串`。
///
/// 旧口径不绑定请求目标, 同一份报文换一个端点仍能验过(跨接口重放), 新口径把方法与路径纳入签名。
/// 过渡期服务端**两种都接受**(先旧后新, 任一通过即通过), SDK 升级到新口径后再收紧为只认新口径。
@UtilityClass
public class PaySignUtil {

    private final String FIELD_SIGN  = "sign";

    /// 新口径待签串的分行分隔符: 方法 → 路径 → 旧待签串 之间各一个
    private final String SIGN_LINE_SEPARATOR = "\n";

    /// 签名操作
    /// @param param 签名对象
    /// @param privateKeyContent 私钥(文本格式)
    /// @return 签名
    public String sign(Object param, String privateKeyContent){
        String signStr = buildSignStr(param);
        return RsaSignUtil.sign(signStr, privateKeyContent);
    }

    /// 生成待签名字符串(对象 → 同源序列化 → 扁平化排序拼接)
    ///
    /// 与报文使用同一个 ObjectMapper, 故字段级 @JsonFormat(如 unipay 契约的北京时间)
    /// 对签名串同样生效, 无需再维护第二套格式化逻辑。
    /// @param param 签名对象
    public String buildSignStr(Object param) {
        // 与 HTTP 出参/通知报文同一个 mapper(非忽略空值版本), 保证序列化行为完全一致
        String json = JacksonUtil.toJson(param, false);
        return JsonSignStrUtil.buildSignStr(json);
    }

    /// 验签操作(对象, 按平台规范字面量; 旧口径: 只签请求体)
    ///
    /// 与 [#sign] 使用同一条序列化链路, 因此调用方必须按其自身语言的等价格式构造签名串
    /// (如时间字段用东八区 `yyyy-MM-dd HH:mm:ss` 字面量), 详见接口文档「签名机制」。
    /// @param param 验签对象(其中的 sign 字段不参与签名计算)
    /// @param sign 签名值(Base64)
    /// @param publicKeyContent 公钥(文本格式)
    public boolean verify(Object param, String sign, String publicKeyContent) {
        if (StrUtil.isBlank(sign)) {
            // 签名缺失视同验签失败, 由调用方抛出统一的验签异常
            return false;
        }
        String signStr = buildSignStr(param);
        return RsaSignUtil.verify(signStr, sign, publicKeyContent);
    }

    /// 双轨验签: 先按旧口径(只签请求体)验, 不匹配再按新口径(方法 + 路径 + 旧待签串)验
    ///
    /// 旧口径仍保持「对象 → 同源序列化 → 扁平化排序拼接」的原样逻辑, 新口径只是在它外面
    /// 前置方法与路径两行, 不改变各字段字面量。
    ///
    /// 只有「签名与待签串不匹配」才落新口径; 公钥非法/签名非法 Base64 等异常由
    /// [RsaSignUtil#verify] 直接抛出(@SneakyThrows), 此处不捕获、原样上抛,
    /// 避免把「密钥/格式错误」吞成新口径失败(两类错误与待签串无关, 新口径必然同样失败)。
    /// 方法与路径任一为空时无新口径可比, 等价于旧口径单轨。
    /// @param param 验签对象(其中的 sign 字段不参与签名计算)
    /// @param sign 签名值(Base64)
    /// @param publicKeyContent 公钥(文本格式)
    /// @param httpMethod HTTP 方法(小写会自动转大写)
    /// @param requestPath 请求路径(不含 query 与 contextPath)
    public boolean verify(Object param, String sign, String publicKeyContent, String httpMethod, String requestPath) {
        if (StrUtil.isBlank(sign)) {
            // 签名缺失视同验签失败, 由调用方抛出统一的验签异常
            return false;
        }
        String signStr = buildSignStr(param);
        // 旧口径优先: 存量 SDK / 手写对接全部是旧口径签名
        if (RsaSignUtil.verify(signStr, sign, publicKeyContent)) {
            return true;
        }
        if (StrUtil.isBlank(httpMethod) || StrUtil.isBlank(requestPath)) {
            return false;
        }
        String requestSignStr = httpMethod.toUpperCase(Locale.ROOT)
                + SIGN_LINE_SEPARATOR + requestPath
                + SIGN_LINE_SEPARATOR + signStr;
        return RsaSignUtil.verify(requestSignStr, sign, publicKeyContent);
    }

    /// 双轨验签(方法与路径自动取当前 HTTP 请求)
    ///
    /// 用于开放 API 入口: 方法取 `request.getMethod()` 转大写, 路径取 `request.getRequestURI()`
    /// 去掉 `request.getContextPath()` 且不含 query string。
    /// 非 web 请求线程(单测/内部调用/MQ 消费)取不到请求时退化为旧口径单轨, 不抛 NPE。
    /// @param param 验签对象(其中的 sign 字段不参与签名计算)
    /// @param sign 签名值(Base64)
    /// @param publicKeyContent 公钥(文本格式)
    public boolean verifyWithCurrentRequest(Object param, String sign, String publicKeyContent) {
        HttpServletRequest request = WebServletUtil.getRequest();
        if (request == null) {
            return verify(param, sign, publicKeyContent);
        }
        return verify(param, sign, publicKeyContent, request.getMethod(), resolveRequestPath(request));
    }

    /// 解析参与新口径签名的请求路径
    ///
    /// requestURI 含 context path, 先剥离(根路径 "/" 不作为前缀剥离); servlet 的 requestURI
    /// 本身不含 query string, 这里再兜底截断一次。路径大小写与末尾斜杠保持请求原样, 不做归一,
    /// 否则两端算出的待签串可能不一致。
    private String resolveRequestPath(HttpServletRequest request) {
        String requestUri = request.getRequestURI();
        if (StrUtil.isBlank(requestUri)) {
            return requestUri;
        }
        String contextPath = request.getContextPath();
        if (StrUtil.isNotBlank(contextPath) && !"/".equals(contextPath) && requestUri.startsWith(contextPath)) {
            requestUri = requestUri.substring(contextPath.length());
        }
        int queryIndex = requestUri.indexOf('?');
        if (queryIndex >= 0) {
            requestUri = requestUri.substring(0, queryIndex);
        }
        return requestUri;
    }

    /// 验签操作(原始报文)
    ///
    /// 用于调用方原样转发的报文场景(如回调测试), 按报文字面量验签。
    /// @param json 调用方发送的原始报文(未做任何改写)
    /// @param publicKeyContent 公钥(文本格式)
    public boolean verify(String json, String publicKeyContent) {
        var map = JsonSignStrUtil.buildSortedMap(json);
        var sign = map.remove(FIELD_SIGN);
        String signStr = JsonSignStrUtil.buildSignStr(map);
        try {
            return RsaSignUtil.verify(signStr, sign, publicKeyContent);
        } catch (Exception e){
            // 验签失败
            throw new BizInfoException(CommonErrorCode.VALIDATE_PARAMETERS_ERROR, "pay.error.assist.signVerifyFailDetail", e.getMessage());
        }
    }
}
