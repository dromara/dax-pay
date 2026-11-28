package cn.daxpay.open.platform.iam.controller.user;

import java.util.Optional;

import cn.daxpay.open.platform.core.exception.BizException;
import cn.daxpay.open.platform.iam.dao.user.UserInfoManager;
import cn.daxpay.open.platform.iam.entity.user.UserInfo;
import cn.daxpay.open.platform.iam.service.social.IamUserSocialBindStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/// # 用户三方账号解绑守卫测试
///
/// 内置超管的三方登录绑定属安全凭证, 运营端不可代解绑(与邮箱/手机/2FA 同口径);
/// 普通用户解绑不受影响。
@ExtendWith(MockitoExtension.class)
class UserSocialControllerTest {

    /// 内置超管解绑被拒的 messageKey
    private static final String ADMIN_UNBIND_DENIED_KEY = "error.iam.user.administratorUnbindSocialDenied";

    @Mock
    private IamUserSocialBindStore socialBindStore;

    @Mock
    private UserInfoManager userInfoManager;

    private UserSocialController controller;

    @BeforeEach
    void setUp() {
        this.controller = new UserSocialController(socialBindStore, userInfoManager);
    }

    @Test
    @DisplayName("内置超管禁止解绑三方账号")
    void superAdminUnbindRejected() {
        when(userInfoManager.findById(1L)).thenReturn(Optional.of(new UserInfo().setAdministrator(true)));

        // 控制器抛 BizException 基类(非 ValidationFailedException), 以 messageKey 精确断言拒绝原因
        BizException ex = assertThrows(BizException.class, () -> controller.unbind(1L, "weChat"));
        assertEquals(ADMIN_UNBIND_DENIED_KEY, ex.getMessageKey());
        verify(socialBindStore, never()).removeBind(anyLong(), anyString());
    }

    @Test
    @DisplayName("普通用户可正常解绑三方账号")
    void normalUserUnbindAllowed() {
        when(userInfoManager.findById(2L)).thenReturn(Optional.of(new UserInfo().setAdministrator(false)));

        controller.unbind(2L, "weChat");
        verify(socialBindStore).removeBind(2L, "weChat");
    }
}
