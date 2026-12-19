package cn.daxpay.open.payment.admin.service.notify;

import cn.daxpay.open.payment.admin.controller.notify.NotifyMessageAdminController;
import cn.daxpay.open.platform.capability.auth.cache.SessionCacheLocal;
import cn.daxpay.open.platform.capability.auth.exception.RouterCheckException;
import cn.daxpay.open.platform.core.entity.UserDetail;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.daxpay.open.platform.core.rest.param.PageParam;
import cn.daxpay.open.platform.iam.handler.PermCodeRouterCheck;
import cn.daxpay.open.platform.iam.service.upms.UserRolePremService;
import cn.daxpay.open.platform.notify.dao.message.NotifyMessageManager;
import cn.daxpay.open.platform.notify.entity.message.NotifyMessage;
import cn.daxpay.open.platform.notify.enums.message.NotifyEventEnum;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.method.HandlerMethod;

import java.time.OffsetDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NotifyMessageAdminEventTest {

    private final NotifyMessageAdminService service = new NotifyMessageAdminService(null, null);

    @AfterEach
    void clearSession() {
        SessionCacheLocal.clear();
    }

    @Test
    void bothRoutesRequireNotificationViewPermissionAndAdminClient() throws ReflectiveOperationException {
        var router = new PermCodeRouterCheck(new UserRolePremService(null, null, null, null, null, null, null, null) {
            @Override
            public List<String> findAllCodesByUser(Long id) {
                return id == 1L ? List.of("system:notify:message:view") : List.of("system:notify:notice:view");
            }
        });
        var controller = new NotifyMessageAdminController(service);
        var catalog = new HandlerMethod(controller, "eventCatalog");
        var deliveries = new HandlerMethod(controller, "eventDeliveryPage",
                PageParam.class, String.class, String.class, Long.class, String.class);
        SessionCacheLocal.putUserInfo(new UserDetail().setClientCode("admin").setId(2L));
        assertFalse(router.check(catalog));
        assertFalse(router.check(deliveries));
        SessionCacheLocal.putUserInfo(new UserDetail().setClientCode("admin").setId(1L));
        assertTrue(router.check(catalog));
        assertTrue(router.check(deliveries));
        assertEquals(NotifyEventEnum.values().length, service.eventCatalog().size());
        SessionCacheLocal.putUserInfo(new UserDetail().setClientCode("merchant").setId(1L));
        assertThrows(RouterCheckException.class, service::eventCatalog);
        assertThrows(RouterCheckException.class,
                () -> service.eventDeliveryPage(new PageParam(), "mch.enabled", null, null, null));
    }

    @Test
    void refusesManualAndUnboundedOrInvalidQueries() {
        SessionCacheLocal.putUserInfo(new UserDetail().setClientCode("admin").setId(1L));
        for (var code : List.of("manual", "trade.", "", "%")) {
            assertThrows(BizInfoException.class, () -> service.eventDeliveryPage(new PageParam(), code, null, null, null));
        }
        assertThrows(BizInfoException.class,
                () -> service.eventDeliveryPage(new PageParam(1, -1), "mch.enabled", null, null, null));
        assertThrows(BizInfoException.class,
                () -> service.eventDeliveryPage(new PageParam(), "mch.enabled", null, null, "other"));
    }

    @Test
    void separatesMissingReadReceiptFromUnreadAndFromMissingReadTime() {
        SessionCacheLocal.putUserInfo(new UserDetail().setClientCode("admin").setId(1L));
        var manager = new NotifyMessageManager() {
            @Override
            public Page<NotifyMessage> pageEventDelivery(PageParam param, NotifyEventEnum event, String bizNo,
                                                          Long userId, String readState) {
                assertEquals(NotifyEventEnum.mchEnabled, event);
                assertEquals("M", bizNo);
                var page = new Page<NotifyMessage>(1, 10, 3);
                page.setRecords(List.of(new NotifyMessage().setIsRead(null),
                        new NotifyMessage().setIsRead(false).setReadTime(OffsetDateTime.now()),
                        new NotifyMessage().setIsRead(true)));
                return page;
            }
        };
        var rows = new NotifyMessageAdminService(null, manager)
                .eventDeliveryPage(new PageParam(), "mch.enabled", " M ", null, null).getRecords();
        assertEquals("unknown", rows.get(0).readState());
        assertEquals("unread", rows.get(1).readState());
        assertNull(rows.get(1).readTime());
        assertEquals("read", rows.get(2).readState());
        assertNull(rows.get(2).readTime());
    }
}
