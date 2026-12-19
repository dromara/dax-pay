package cn.daxpay.open.channel.alipay.service.direct;

import cn.daxpay.open.channel.alipay.client.resp.AlipayAllocReceiverQueryResp;
import cn.daxpay.open.channel.alipay.entity.direct.AlipayDirectAllocReceiver;
import cn.daxpay.open.channel.alipay.entity.direct.AlipayDirectApp;
import cn.daxpay.open.platform.core.exception.BizInfoException;
import cn.hutool.crypto.SecureUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

class AlipayDirectAllocReceiverSyncServiceTest {

    @Test
    void restrictsMerchantAndChannel() {
        var app = app();
        AlipayDirectAllocReceiverSyncService.checkOwner("merchant", "channel", app);
        Assertions.assertThrows(BizInfoException.class,
                () -> AlipayDirectAllocReceiverSyncService.checkOwner("other", "channel", app));
        Assertions.assertThrows(BizInfoException.class,
                () -> AlipayDirectAllocReceiverSyncService.checkOwner("merchant", "other", app));
    }

    @Test
    void scopesChangesToOneAppRetainingGroupReferences() {
        var local = List.of(local(1, "bound", 10), local(2, "fail", 10), local(3, "bound", 10),
                local(4, "bound", 11), local(5, "bound", 11), local(6, "unbound", 10));
        var rows = AlipayDirectAllocReceiverSyncService.diff(app(), local,
                List.of(remote(1), remote(2), remote(4), remote(6), remote(7)), Set.of(2L, 3L));
        Assertions.assertEquals(List.of("matched", "restore", "conflict", "restore", "add", "unbound"),
                rows.stream().map(item -> item.action()).toList());
        Assertions.assertTrue(rows.get(1).referenced());
        Assertions.assertEquals(2L, rows.get(1).receiverId());
        Assertions.assertTrue(rows.get(5).referenced());
        Assertions.assertEquals(3L, rows.get(5).receiverId());
        Assertions.assertNull(rows.get(2).receiverId());
        Assertions.assertEquals("bound", local.get(2).getStatus());
    }

    @Test
    void refusesMaskedUnknownOrRepeatedReceivers() {
        var app = app();
        var local = List.of(local(1, "bound", 10));
        for (var remote : List.of(List.of(remote(1), remote(1)), List.of(remote(1).setReceiverAccount("13***")),
                List.of(remote(1).setReceiverType("openId")), List.of(remote(1).setReceiverAccount("")))) {
            Assertions.assertThrows(BizInfoException.class,
                    () -> AlipayDirectAllocReceiverSyncService.diff(app, local, remote, Set.of()));
        }
    }

    @Test
    void skipsStaleAndReadonlyRowsAndContinuesAfterFailure() {
        var app = app();
        var local = List.of(local(1, "bound", 10), local(2, "bound", 11), local(3, "bound", 10));
        var remote = List.of(remote(1), remote(2), remote(4), remote(5), remote(6));
        var selected = new HashSet<String>();
        AlipayDirectAllocReceiverSyncService.diff(app, local, remote, Set.of()).forEach(row -> selected.add(row.key()));
        var rows = AlipayDirectAllocReceiverSyncService.diff(app, local, remote, Set.of(3L));
        var result = AlipayDirectAllocReceiverSyncService.applyChanges(selected, rows, row -> {
            Assertions.assertEquals("add", row.action());
            if ("4".equals(row.receiverAccount())) {
                throw new IllegalStateException();
            }
            return "5".equals(row.receiverAccount());
        });
        Assertions.assertEquals(1, result.applied());
        Assertions.assertEquals(1, result.failed());
        Assertions.assertEquals(4, result.skipped());
        app.setId(12L);
        var other = AlipayDirectAllocReceiverSyncService.diff(app, local, remote, Set.of());
        Assertions.assertTrue(other.stream().noneMatch(row -> selected.contains(row.key())));
    }

    private AlipayDirectApp app() {
        var app = new AlipayDirectApp().setChannelMchNo("channel").setAliAppId("ali-app");
        app.setMchNo("merchant");
        app.setId(10L);
        return app;
    }

    private AlipayDirectAllocReceiver local(long id, String status, long appId) {
        var receiver = new AlipayDirectAllocReceiver().setReceiverType("USER_ID").setReceiverAccount("" + id)
                .setAccountHash(SecureUtil.sha256("" + id)).setDirectAppRefId(appId).setStatus(status);
        receiver.setId(id);
        return receiver;
    }

    private AlipayAllocReceiverQueryResp remote(long id) {
        return new AlipayAllocReceiverQueryResp().setReceiverType("USER_ID").setReceiverAccount("" + id);
    }
}
