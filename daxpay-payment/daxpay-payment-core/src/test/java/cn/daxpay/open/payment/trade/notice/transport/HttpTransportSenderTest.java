package cn.daxpay.open.payment.trade.notice.transport;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HttpTransportSenderTest {

    @Test
    void truncatedSuccessPrefixIsNotAnAcknowledgment() throws IOException {
        String exactLimit = "SUCCESS" + " ".repeat(2048 - "SUCCESS".length());

        assertTrue(read(200, exactLimit).isSuccess());
        assertFalse(read(200, exactLimit + "X").isSuccess());
        assertFalse(read(302, "SUCCESS").isSuccess());
    }

    private NoticeSendResult read(int status, String response) throws IOException {
        return HttpTransportSender.readResponse(new NoticeSendResult(), status,
                new ByteArrayInputStream(response.getBytes(StandardCharsets.UTF_8)));
    }
}
