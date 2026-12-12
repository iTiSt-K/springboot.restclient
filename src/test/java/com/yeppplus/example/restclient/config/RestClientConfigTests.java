package com.yeppplus.example.restclient.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.headerDoesNotExist;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

@ExtendWith(OutputCaptureExtension.class)
class RestClientConfigTests {

    @Test
    void separatesProviderHeadersAndLogsOnlyHttpMetadata(CapturedOutput output) {
        var config = new RestClientConfig();
        var naverBuilder = RestClient.builder();
        var kakaoBuilder = RestClient.builder();
        var customizer = config.loggingCustomizer();
        customizer.customize(naverBuilder);
        customizer.customize(kakaoBuilder);

        var naverServer = MockRestServiceServer.bindTo(naverBuilder).build();
        var kakaoServer = MockRestServiceServer.bindTo(kakaoBuilder).build();
        var naver = config.aApiRestClient(naverBuilder, "test-naver-id", "test-naver-secret");
        var kakao = config.bApiRestClient(kakaoBuilder, "test-kakao-key");

        naverServer.expect(requestTo("https://openapi.naver.com/test-private-path?query=test-search-term"))
            .andExpect(method(HttpMethod.POST))
            .andExpect(header("X-Naver-Client-Id", "test-naver-id"))
            .andExpect(header("X-Naver-Client-Secret", "test-naver-secret"))
            .andExpect(headerDoesNotExist(HttpHeaders.AUTHORIZATION))
            .andExpect(content().string("test-private-body"))
            .andRespond(withSuccess("test-response-body", MediaType.TEXT_PLAIN)
                .header("X-Test-Response", "test-response-header"));

        kakaoServer.expect(requestTo("https://dapi.kakao.com/v2/search/web?query=test-search-term"))
            .andExpect(method(HttpMethod.GET))
            .andExpect(header(HttpHeaders.AUTHORIZATION, "KakaoAK test-kakao-key"))
            .andExpect(headerDoesNotExist("X-Naver-Client-Id"))
            .andExpect(headerDoesNotExist("X-Naver-Client-Secret"))
            .andRespond(withSuccess());

        assertThat(naver.post().uri("/test-private-path?query=test-search-term")
            .body("test-private-body").retrieve().body(String.class)).isEqualTo("test-response-body");
        kakao.get().uri("/v2/search/web?query=test-search-term").retrieve().toBodilessEntity();
        naverServer.verify();
        kakaoServer.verify();

        assertThat(output.getOut())
            .contains("HTTP request: method=POST", "HTTP request: method=GET", "HTTP response: status=200")
            .doesNotContain("test-naver-id", "test-naver-secret", "test-kakao-key", "test-search-term",
                "test-private-path", "test-private-body", "test-response-body", "test-response-header");
    }
}
