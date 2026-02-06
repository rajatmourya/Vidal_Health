package com.rajat.vidal.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.ClientResponse;
import reactor.core.publisher.Mono;

import java.util.Map;

@Component
@ConditionalOnProperty(prefix = "app.flow", name = "enabled", havingValue = "true")
public class ApiFlowService implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(ApiFlowService.class);

    private final WebClient webClient;
    private final String firstApiUrl;
    private final String secondApiUrl;
    private final String tokenJsonPath;

    public ApiFlowService(WebClient webClient,
                          @Value("${app.flow.first-api-url:}") String firstApiUrl,
                          @Value("${app.flow.second-api-url:}") String secondApiUrl,
                          @Value("${app.flow.token-json-path:token}") String tokenJsonPath) {
        this.webClient = webClient;
        this.firstApiUrl = firstApiUrl;
        this.secondApiUrl = secondApiUrl;
        this.tokenJsonPath = tokenJsonPath;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        log.info("ApiFlowService starting. firstApiUrl={}, secondApiUrl={}", firstApiUrl, secondApiUrl);
        if (firstApiUrl == null || firstApiUrl.isEmpty() || secondApiUrl == null || secondApiUrl.isEmpty()) {
            log.warn("API URLs not configured. Skipping flow.");
            return;
        }

        Mono<Map> tokenResponse = webClient.get()
                .uri(firstApiUrl)
                .retrieve()
                .bodyToMono(Map.class)
                .onErrorResume(e -> {
                    log.error("Error calling first API: {}", e.getMessage());
                    return Mono.empty();
                });

        tokenResponse.flatMap(map -> {
            Object tokenObj = map.getOrDefault(tokenJsonPath, null);
            if (tokenObj == null) {
                log.error("Token not found in first API response under key '{}'. Full response: {}", tokenJsonPath, map);
                return Mono.empty();
            }
            String token = tokenObj.toString();
            log.info("Obtained token (truncated)={}", token.length() > 20 ? token.substring(0, 20) + "..." : token);

            return webClient.get()
                    .uri(secondApiUrl)
                    .headers(h -> h.setBearerAuth(token))
                    .exchangeToMono(response -> handleSecondResponse(response));

        }).doOnError(e -> log.error("Flow error: {}", e.getMessage()))
                .subscribe(result -> log.info("Second API flow completed."),
                        err -> log.error("Unexpected error in flow: {}", err.getMessage()));

        Thread.sleep(2000);
    }

    private Mono<Void> handleSecondResponse(ClientResponse response) {
        int status = response.rawStatusCode();
        if (status >= 200 && status < 300) {
            return response.bodyToMono(String.class)
                    .doOnNext(body -> log.info("Second API success. Response (truncated): {}",
                            body.length() > 200 ? body.substring(0, 200) + "..." : body))
                    .then();
        } else {
            return response.bodyToMono(String.class)
                    .defaultIfEmpty("")
                    .doOnNext(body -> log.error("Second API returned status {} with body: {}", status, body))
                    .then();
        }
    }
}