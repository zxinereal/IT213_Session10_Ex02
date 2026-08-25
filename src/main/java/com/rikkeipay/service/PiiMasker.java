package com.rikkeipay.service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PiiMasker {
    private final byte[] pseudonymizationKey;
    public PiiMasker(@Value("${telemetry.pseudonymization-key}") String key) {
        this.pseudonymizationKey = key.getBytes(StandardCharsets.UTF_8);
    }
    public static String account(String value) {
        if (value == null || value.length() < 4) return "[REDACTED]";
        return "****" + value.substring(value.length() - 4);
    }
    public static String amountBand(BigDecimal amount) {
        return amount.compareTo(new BigDecimal("10000000")) >= 0 ? "GE_10M_VND" : "LT_10M_VND";
    }
    public String userTelemetryId(String internalUserId) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(pseudonymizationKey, "HmacSHA256"));
            return "usr_" + HexFormat.of().formatHex(mac.doFinal(internalUserId.getBytes(StandardCharsets.UTF_8))).substring(0, 24);
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to pseudonymize telemetry ID", ex);
        }
    }
}
