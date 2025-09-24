package com.example.orderservice;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.util.function.Tuple3;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/order")
public class Controller {

    private final WebClient client;
    private final String inventoryUrl;
    private final String billingUrl;
    private final String notificationUrl;

    public Controller(
            WebClient.Builder builder,
            @Value("${downstreams.inventory}") String inventoryUrl,
            @Value("${downstreams.billing}") String billingUrl,
            @Value("${downstreams.notification}") String notificationUrl
    ) {
        this.client = builder.build();
        this.inventoryUrl = inventoryUrl;
        this.billingUrl = billingUrl;
        this.notificationUrl = notificationUrl;
    }

    @PostMapping("/{orderId}")
    public Mono<ResponseEntity<Map<String, Object>>> placeOrder(
            @PathVariable("orderId") String orderId,
            @RequestHeader(value = "X-Correlation-Id", required = false) String cidHeader
    ) {
        String cid = (cidHeader == null || cidHeader.isBlank()) ? UUID.randomUUID().toString() : cidHeader;
        Instant start = Instant.now();

        Mono<Map> inv = client.post()
                .uri(inventoryUrl + "/inventory/" + orderId)
                .header("X-Correlation-Id", cid)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(Map.class);

        Mono<Map> bill = client.post()
                .uri(billingUrl + "/billing/" + orderId)
                .header("X-Correlation-Id", cid)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(Map.class);

        Mono<Map> notif = client.post()
                .uri(notificationUrl + "/notify/" + orderId)
                .header("X-Correlation-Id", cid)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(Map.class);

        return Mono.zip(inv, bill, notif)
                .timeout(Duration.ofSeconds(5))
                .map(tuple -> aggregate(orderId, cid, start, tuple))
                .map(ResponseEntity::ok)
                .onErrorResume(ex -> Mono.just(ResponseEntity.status(502).body(Map.of(
                "orderId", orderId,
                "correlationId", cid,
                "error", ex.getClass().getSimpleName() + ": " + ex.getMessage()
        ))));
    }

    private Map<String, Object> aggregate(String orderId, String cid, Instant start, Tuple3<Map, Map, Map> t) {
        long ms = Duration.between(start, Instant.now()).toMillis();
        return Map.of(
                "orderId", orderId,
                "correlationId", cid,
                "inventory", t.getT1().get("result"),
                "billing", t.getT2().get("result"),
                "notification", t.getT3().get("result"),
                "durationMs", ms
        );
    }
}
