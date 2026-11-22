package cn.daxpay.open.platform.iam.service.permission.resource;

import cn.daxpay.open.platform.core.annotation.PermCode;
import cn.daxpay.open.platform.core.exception.ValidationFailedException;
import cn.daxpay.open.platform.iam.dao.permission.PermCodeManager;
import cn.daxpay.open.platform.iam.dao.permission.PermMenuManager;
import cn.daxpay.open.platform.iam.dao.upms.RoleCodeManager;
import cn.daxpay.open.platform.iam.entity.permission.PermCodeData;
import cn.daxpay.open.platform.iam.entity.permission.PermMenu;
import cn.daxpay.open.platform.iam.param.permission.resource.PermCodeScanParam;
import cn.daxpay.open.platform.iam.result.permission.resource.PermCodeScanResult;
import cn.daxpay.open.platform.iam.service.upms.IamPermCodeCacheService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationContext;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/// # 权限码扫描服务测试
///
/// 覆盖菜单锚点(menuCode)存在性校验:
/// - 锚点菜单存在(任意终端)时扫描通过并正常同步主数据;
/// - 锚点菜单缺失时硬失败, 异常携带完整缺失清单, 且不落库(新增/更新/删除均不执行);
/// - 无菜单锚点的定义(仅动作码)不参与锚点校验;
/// - 注解未声明菜单锚点时, 不接管库中已有的菜单归属。
///
/// 桩控制器经真实 [HandlerMethod] 注册进 mock 的 `requestMappingHandlerMapping`,
/// 走 [PermCodeScanService] 真实扫描链路; 不连库。
@ExtendWith(MockitoExtension.class)
class PermCodeScanServiceTest {

    @Mock
    private ApplicationContext applicationContext;

    @Mock
    private PermCodeManager permCodeManager;

    @Mock
    private RoleCodeManager roleCodeManager;

    @Mock
    private PermMenuManager permMenuManager;

    @Mock
    private IamPermCodeCacheService iamPermCodeCacheService;

    private RequestMappingHandlerMapping handlerMapping;

    private final Map<RequestMappingInfo, HandlerMethod> handlerMethods = new HashMap<>();

    private PermCodeScanService scanService;

    @BeforeEach
    void setUp() {
        this.handlerMapping = mock(RequestMappingHandlerMapping.class);
        when(applicationContext.getBean("requestMappingHandlerMapping", RequestMappingHandlerMapping.class))
                .thenReturn(handlerMapping);
        when(handlerMapping.getHandlerMethods()).thenReturn(handlerMethods);
        this.scanService = new PermCodeScanService(applicationContext, permCodeManager,
                roleCodeManager, permMenuManager, iamPermCodeCacheService);
    }

    /// 扫描桩: 类级 menuCode 锚点 + 方法级动作码 → 完整权限码 trade:order:view
    @PermCode(menuCode = "trade:order")
    static class AnchoredController {

        @PermCode(code = "view")
        public void page() {
        }
    }

    /// 扫描桩: 缺失锚点 ghost:a
    @PermCode(menuCode = "ghost:a")
    static class MissingAnchorAController {

        @PermCode(code = "view")
        public void page() {
        }
    }

    /// 扫描桩: 缺失锚点 ghost:b
    @PermCode(menuCode = "ghost:b")
    static class MissingAnchorBController {

        @PermCode(code = "page")
        public void page() {
        }
    }

    /// 扫描桩: 无菜单锚点(仅动作码, 历史允许的形态)
    static class NoAnchorController {

        @PermCode(code = "view")
        public void page() {
        }
    }

    @Test
    @DisplayName("锚点校验: 菜单存在时扫描通过并同步主数据")
    void scan_menuAnchorExists_passes() {
        this.registerHandler(AnchoredController.class, "page");
        when(permMenuManager.findAll()).thenReturn(List.of(this.menu("trade:order", "merchant")));
        when(permCodeManager.findAll()).thenReturn(List.of());

        PermCodeScanResult result = scanService.scan(new PermCodeScanParam());

        assertEquals(1, result.getAddedCount());
        assertTrue(result.getAddedCodes().contains("trade:order:view"));
        verify(permCodeManager).saveAll(anyList());
    }

    @Test
    @DisplayName("锚点校验: 菜单缺失时硬失败, 异常携带完整缺失清单且不落库")
    void scan_menuAnchorMissing_failsWithMissingList() {
        this.registerHandler(MissingAnchorAController.class, "page");
        this.registerHandler(MissingAnchorBController.class, "page");
        // 库里只有 trade:order 菜单, ghost:a / ghost:b 均无对应菜单
        when(permMenuManager.findAll()).thenReturn(List.of(this.menu("trade:order", "merchant")));

        ValidationFailedException exception = assertThrows(ValidationFailedException.class,
                () -> scanService.scan(new PermCodeScanParam()));

        assertEquals("error.iam.perm.menuAnchorMissing", exception.getMessageKey());
        // 占位符实参为按序拼接的缺失 menuCode 清单
        assertEquals(1, exception.getArgs().length);
        assertEquals("ghost:a, ghost:b", exception.getArgs()[0]);
        // 硬失败: 校验通过前不产生任何主数据写入
        verify(permCodeManager, never()).saveAll(anyList());
        verify(permCodeManager, never()).updateAllById(anyList());
        verify(permCodeManager, never()).deleteByIds(anyList());
        verify(roleCodeManager, never()).deleteByCodeIds(anyList());
    }

    @Test
    @DisplayName("锚点校验: 无菜单锚点的定义不参与校验(历史允许仅动作码)")
    void scan_noAnchorDefinitions_skipAnchorValidation() {
        this.registerHandler(NoAnchorController.class, "page");
        // 全库无任何菜单也不拦截: 空 menuCode 不参与锚点校验(permMenuManager 未被调用)
        when(permCodeManager.findAll()).thenReturn(List.of());

        PermCodeScanResult result = scanService.scan(new PermCodeScanParam());

        assertEquals(1, result.getAddedCount());
        assertTrue(result.getAddedCodes().contains("view"));
        verify(permMenuManager, never()).findAll();
    }

    @Test
    @DisplayName("锚点保持: 注解未声明 menuCode 时不接管库中已有菜单归属")
    void scan_keepExistingMenuAnchor() {
        this.registerHandler(NoAnchorController.class, "page");
        // 存量主数据带菜单归属(i18nKey 已一致), 扫描不应把它清空
        when(permCodeManager.findAll()).thenReturn(List.of(this.existedCode(901L, "view", "perm.view", "trade:order")));

        PermCodeScanResult result = scanService.scan(new PermCodeScanParam());

        // 无变化: 计入跳过, 不产生更新
        assertEquals(1, result.getSkippedCount());
        assertEquals(0, result.getUpdatedCount());
    }

    /// 把桩控制器方法注册进 mock 的 MVC 主映射(键仅作占位, 扫描只消费 HandlerMethod)
    private void registerHandler(Class<?> controllerType, String methodName) {
        try {
            Method method = controllerType.getDeclaredMethod(methodName);
            HandlerMethod handlerMethod = new HandlerMethod(controllerType.getDeclaredConstructor().newInstance(), method);
            handlerMethods.put(RequestMappingInfo.paths("/" + controllerType.getSimpleName()).build(), handlerMethod);
        }
        catch (ReflectiveOperationException e) {
            throw new IllegalStateException("注册扫描桩控制器失败", e);
        }
    }

    /// 构造菜单主数据行
    private PermMenu menu(String menuCode, String clientCode) {
        return new PermMenu().setMenuCode(menuCode).setClientCode(clientCode);
    }

    /// 构造存量权限码主数据行
    private PermCodeData existedCode(Long id, String code, String i18nKey, String menuCode) {
        PermCodeData data = new PermCodeData()
                .setCode(code)
                .setI18nKey(i18nKey)
                .setMenuCode(menuCode)
                .setInternal(true);
        data.setId(id);
        return data;
    }
}
