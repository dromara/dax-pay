package cn.daxpay.open.platform.notify.enums.message;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/// 个人消息收件人类型
///
/// 只声明"发给哪一类主体", 不负责把主体展开成 userId 列表:
/// 商户员工的归属关系是 payment 域的领域知识(表 mch_user),
/// 解析职责放在业务侧收件人解析器, platform 层不感知业务组织模型.
@Getter
@RequiredArgsConstructor
public enum NotifyTargetTypeEnum {

    /// 指定用户(调用方直接给出 userId 列表)
    user("USER", "指定用户"),
    /// 商户管理员(该商户下 administrator=true 的员工)
    mchAdmin("MCH_ADMIN", "商户管理员"),
    /// 商户全部员工
    mchAll("MCH_ALL", "商户全部员工"),
    /// 运营端全部用户(不含内置超管)
    adminAll("ADMIN_ALL", "运营端全部用户"),
    /// 运营端持有指定权限码的用户
    adminPerm("ADMIN_PERM", "运营端指定权限用户");
    private final String code;

    /// 中文名称(展示用)
    private final String name;

    /// 按编码查找(编码大小写不敏感); 未匹配返回 null
    ///
    /// 用于手工发送入参的编码 -> 枚举转换, 避免前端直接传枚举名(枚举名与编码不同域).
    public static NotifyTargetTypeEnum findByCode(String code) {
        if (code == null) {
            return null;
        }
        for (NotifyTargetTypeEnum item : values()) {
            if (item.code.equalsIgnoreCase(code)) {
                return item;
            }
        }
        return null;
    }
}
