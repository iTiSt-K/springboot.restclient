package com.yeppplus.example.restclient.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestClientCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
public class RestClientConfig {

    @Bean
    public RestClientCustomizer loggingCustomizer() {
        return builder -> builder.requestInterceptor((request, body, execution) -> {
            // Log metadata only: URLs, headers and bodies can contain secrets or user data.
            log.info("HTTP request: method={}", request.getMethod());
            var response = execution.execute(request, body);
            log.info("HTTP response: status={}", response.getStatusCode().value());
            return response;
        });
    }

    @Bean
    public RestClient aApiRestClient(
            RestClient.Builder builder,
            @Value("${restclient.naver.client-id}") String clientId,
            @Value("${restclient.naver.client-secret}") String clientSecret) {
        return builder
            .baseUrl("https://openapi.naver.com")
            .defaultHeaders(headers -> {
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.set("X-Naver-Client-Id", clientId);
                headers.set("X-Naver-Client-Secret", clientSecret);
            })
            .build();
    }

    @Bean
    public RestClient bApiRestClient(
            RestClient.Builder builder,
            @Value("${restclient.kakao.rest-api-key}") String restApiKey) {
        return builder
            .baseUrl("https://dapi.kakao.com")
            .defaultHeaders(headers -> {
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.set(HttpHeaders.AUTHORIZATION, "KakaoAK " + restApiKey);
            })
            .build();
    }
}
