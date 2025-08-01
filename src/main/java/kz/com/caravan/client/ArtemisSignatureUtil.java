package kz.com.caravan.client;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class ArtemisSignatureUtil {
    public static String generateSignature(String secretKey, String method, String path, String appKey) {
        try {
            // Важно: порядок и регистр идентичны Python
            String stringToSign = String.join("\n",
                    method.toUpperCase(),         // POST
                    "*/*",                         // Accept
                    "application/json",            // Content-Type
                    "x-ca-key:" + appKey,          // Canonical header
                    path                           // Path
            );

            System.out.println("🔐 String to Sign:");
            System.out.println(stringToSign);
            System.out.println("------------------");

            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec keySpec = new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(keySpec);
            byte[] rawHmac = mac.doFinal(stringToSign.getBytes(StandardCharsets.UTF_8));

            String signature = Base64.getEncoder().encodeToString(rawHmac);
            System.out.println("✅ Signature: " + signature);
            return signature;
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate signature", e);
        }
    }
}