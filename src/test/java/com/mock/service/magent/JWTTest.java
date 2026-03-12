package com.mock.service.magent;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import javax.crypto.Cipher;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

public class JWTTest {
    private static final String PUBLIC_KEY_PEM = """
        -----BEGIN PUBLIC KEY-----
        MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAkvDFFxC6mMJzL3YvFrOs
        AzHlldiFdxaGJnaHj26dwZVq5uFHFfP0dQ0Ne01PeeOJyS8wq2ytBU3GoKdmHp6f
        rK4Iy6DxnuaSeGrq3FcFsFPFyQCxH51a4uM77VG09h4KwoGUh4tmXyV6GabFUfka
        W62dFqDxT1qhyMQ0/DR7c9D4y9vW7xW8o9UA7nNhQfbU+QfQPb/DgBevnCxHvp8g
        IHSwglKUafY3Le3/qxc0Vdoy/u3vzSjpvIYBIvA/FxtkGE1CEhfeptLZ2a2E/vke
        Ma02OqQMXv/uXa9pSDXHk0R2ep2WcAlvJc4PY0e2J/O7qhkhLdYWP8M3R6UzFynT
        rQIDAQAB
        -----END PUBLIC KEY-----
        """;

    private static final String TOKEN = """
            leuSDBNetd9H+Mnnf/jPzbHlZeKFMTW5izwmg1WkFG/G9qLkMgS06dU5bvSrjf6kqZrtYArR7FPWcExtZMTNlpjsqVkeTvSrJSLK7HDjU5yuxdW1dG6nOsA7nAV011cVwnquzgffh3yl+RXjN+gtWA==.avOVSt8cUdeIfn3gDUGfJg==; _ga_V3FCCWJCX5=GS2.1.s1751356196$o265$g0$t1751356196$j60$l0$h0
            """;

    @Test
    public void shouldDecodeSecureTokenAndPrintClaims() throws Exception {
        JwtDecoder decoder = buildDecoder(PUBLIC_KEY_PEM);
        Jwt jwt = decoder.decode(TOKEN);

        System.out.println("=== JWT Claims ===");
        jwt.getClaims().forEach((key, value) -> {
            System.out.println(key + ": " + value);
        });
    }

    private JwtDecoder buildDecoder(String publicKeyPem) throws Exception {
        String clean = publicKeyPem
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "");
        byte[] keyBytes = Base64.getMimeDecoder().decode(clean);
        X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
        RSAPublicKey publicKey = (RSAPublicKey) KeyFactory.getInstance("RSA").generatePublic(spec);
        return NimbusJwtDecoder.withPublicKey(publicKey).build();
    }
}
