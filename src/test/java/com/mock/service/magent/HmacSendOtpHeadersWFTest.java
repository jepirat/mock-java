package com.mock.service.magent;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Отправляем:
 *   - phone в query: ?phone=...
 *   - подпись и метаданные в заголовках:
 *     x-sgn-h, x-req-time-h, x-method-h, x-path-h, x-timestamp-h, x-nonce-h, x-app-id-h
 *
 * Каноническая строка: method \n path(см. SIGN_INCLUDE_QUERY) \n bodySha256 \n timestamp \n nonce \n appId
 */
public class HmacSendOtpHeadersWFTest {

    // --- стенд ---
    private static final String BASE  = "http://localhost:8082";
    private static final String PATH  = "/api/password-recovery/send-otp";
    private static final String PHONE = "996558734668";

    // Включи true, если сервер ВКЛЮЧАЕТ ?phone=... в x-path-h/канонизацию:
    private static final boolean SIGN_INCLUDE_QUERY = false;

    // Если сервер проверяет bodySha256 — поставь true (у нас будет sha256("phone=<val>")):
    private static final boolean USE_BODY_SHA256 = false;

    // Base64 ключ из обсуждения -> байты
    private static final byte[] SECRET_BYTES = Base64.getDecoder()
            .decode("r5k1qZCz8m1O0uEotv1s4mAf3C2b4y2b1P2a6pTQm9E=");

    private static final String APP_ID = "client-A";
    private static final long   SKEW   = 300;

    // header names
    private static final String H_SIG         = "x-sgn-h";
    private static final String H_REQTIME     = "x-req-time-h";   // nowEpochSeconds клиента
    private static final String H_METHOD      = "x-method-h";
    private static final String H_PATH        = "x-path-h";
    private static final String H_TIMESTAMP   = "x-timestamp-h";  // что подписывается
    private static final String H_NONCE       = "x-nonce-h";
    private static final String H_APPID       = "x-app-id-h";
    private static final String H_BODY_SHA256 = "x-body-sha256-h"; // опционально, если бэк читает

    private final WebClient client = WebClient.builder()
            .baseUrl(BASE)
            .build();

    // ========== ТЕСТЫ ==========

    @Test
    void ok_whenValidSignature_andFresh_andNotReplayed() {
        var headers = signedHeaders("POST", PATH, PHONE, now(), nonce(), APP_ID, SECRET_BYTES);

        Mono<Integer> mono = client.post()
                .uri(b -> b.path(PATH).queryParam("phone", PHONE).build())
                .headers(h -> h.addAll(headers))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("")  // тело не нужно; можно убрать .contentType/.bodyValue если сервер разрешает
                .exchangeToMono(resp -> Mono.just(resp.statusCode().value()))
                .onErrorResume(WebClientResponseException.class, ex -> Mono.just(ex.getStatusCode().value()));

        StepVerifier.create(mono)
                .assertNext(status -> assertEquals(200, status))
                .verifyComplete();
    }

    @Test
    void badRequest_whenInvalidSignature() {
        var headers = signedHeaders("POST", PATH, PHONE, now(), nonce(), APP_ID, SECRET_BYTES);
        // портим подпись
        headers.set(H_SIG, flipLastHex(headers.getFirst(H_SIG)));

        Mono<Integer> mono = client.post()
                .uri(b -> b.path(PATH).queryParam("phone", PHONE).build())
                .headers(h -> h.addAll(headers))
                .exchangeToMono(resp -> Mono.just(resp.statusCode().value()))
                .onErrorResume(WebClientResponseException.class, ex -> Mono.just(ex.getStatusCode().value()));

        StepVerifier.create(mono)
                .assertNext(status -> assertEquals(403, status))
                .verifyComplete();
    }

    @Test
    void conflict_whenReplaySameNonce() {
        String n = nonce();
        var headers = signedHeaders("POST", PATH, PHONE, now(), n, APP_ID, SECRET_BYTES);

        Mono<Integer> first = client.post()
                .uri(b -> b.path(PATH).queryParam("phone", PHONE).build())
                .headers(h -> h.addAll(headers))
                .exchangeToMono(resp -> Mono.just(resp.statusCode().value()))
                .onErrorResume(WebClientResponseException.class, ex -> Mono.just(ex.getStatusCode().value()));

        Mono<Integer> second = client.post()
                .uri(b -> b.path(PATH).queryParam("phone", PHONE).build())
                .headers(h -> h.addAll(headers)) // тот же nonce → 409
                .exchangeToMono(resp -> Mono.just(resp.statusCode().value()))
                .onErrorResume(WebClientResponseException.class, ex -> Mono.just(ex.getStatusCode().value()));

        StepVerifier.create(first.thenMany(second))
                .assertNext(status -> assertEquals(403, status))
                .verifyComplete();
    }

    @Test
    void badRequest_whenTimestampOutOfSkew() {
        long now = now();
        long old = now - (SKEW + 60); // старше окна
        var headers = signedHeaders("POST", PATH, PHONE, old, nonce(), APP_ID, SECRET_BYTES);
        // меняем "текущее время клиента" отдельно (если бэк его логирует/валидирует)
        headers.set(H_REQTIME, Long.toString(now));

        Mono<Integer> mono = client.post()
                .uri(b -> b.path(PATH).queryParam("phone", PHONE).build())
                .headers(h -> h.addAll(headers))
                .exchangeToMono(resp -> Mono.just(resp.statusCode().value()))
                .onErrorResume(WebClientResponseException.class, ex -> Mono.just(ex.getStatusCode().value()));

        StepVerifier.create(mono)
                .assertNext(status -> assertEquals(403, status))
                .verifyComplete();
    }

    // ========== Подпись в заголовки ==========

    private static HttpHeaders signedHeaders(String method, String path, String phone,
                                             long timestampSec, String nonce, String appId, byte[] secret) {

        String pathForSign = SIGN_INCLUDE_QUERY ? (path + "phone=" + phone) : path;

        String bodySha256 = "";
        if (USE_BODY_SHA256) {
            bodySha256 = sha256Hex("phone=" + phone);
        }

        String canonical = method +
                    path +
                    timestampSec +
                    appId +
                    nonce +
                    "phone=" + phone;

        String signatureHex = hmacHex(secret, canonical);

        HttpHeaders h = new HttpHeaders();
        h.set(H_METHOD, method);
        h.set(H_PATH,   pathForSign);
        h.set(H_BODY_SHA256, bodySha256);    // если бэк не использует — можно не отправлять
        h.set(H_TIMESTAMP,   Long.toString(timestampSec));
        h.set(H_NONCE,       nonce);
        h.set(H_APPID,       appId);
        h.set(H_REQTIME,     Long.toString(timestampSec)); // nowEpochSeconds клиента (можешь ставить now())
        h.set(H_SIG,         signatureHex);
        return h;
    }

    // ========== утилиты ==========

    private static String hmacHex(byte[] key, String msg) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key, "HmacSHA256"));
            byte[] out = mac.doFinal(msg.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(out.length * 2);
            for (byte b : out) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    private static String sha256Hex(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] out = md.digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(out.length * 2);
            for (byte b : out) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    private static String flipLastHex(String hex) {
        if (hex == null || hex.isEmpty()) return "00";
        char last = hex.charAt(hex.length() - 1);
        return hex.substring(0, hex.length() - 1) + (last == '0' ? '1' : '0');
    }

    private static String nonce() { return UUID.randomUUID().toString().replace("-", ""); }
    private static long now() { return Instant.now().getEpochSecond(); }
}
