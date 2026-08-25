package com.rikkeipay.service;

import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Scope;
import java.math.BigDecimal;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class TransferService {
    private final Tracer tracer;
    private final PiiMasker piiMasker;
    public TransferService(Tracer tracer, PiiMasker piiMasker) { this.tracer = tracer; this.piiMasker = piiMasker; }

    public void processTransfer(String internalUserId, String sessionId, String toAccount, BigDecimal amount) {
        Span span = tracer.spanBuilder("bank-transfer").startSpan();
        try (Scope ignored = span.makeCurrent()) {
            span.setAttribute("langfuse.user.id", piiMasker.userTelemetryId(internalUserId));
            span.setAttribute("langfuse.session.id", sessionId); // session ID ngẫu nhiên, không PII
            span.setAttribute("langfuse.observation.type", "span");
            span.setAttribute("langfuse.observation.input", Map.of(
                    "recipientAccount", PiiMasker.account(toAccount),
                    "amountBand", PiiMasker.amountBand(amount)).toString());
            // Gọi core banking/AI ở đây. Không đưa OTP hoặc số TK đầy đủ vào span/log.
            span.setAttribute("langfuse.observation.output", "{status=ACCEPTED}");
        } catch (RuntimeException ex) {
            span.setStatus(StatusCode.ERROR, "transfer processing failed");
            span.recordException(ex); // exception handler phải scrub PII trước log nếu có message nhạy cảm
            throw ex;
        } finally { span.end(); }
    }
}
