package com.yeppplus.example.restclient;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
    "NAVER_CLIENT_ID=test-naver-id",
    "NAVER_CLIENT_SECRET=test-naver-secret",
    "KAKAO_REST_API_KEY=test-kakao-key"
})
class RestclientApplicationTests {

	@Test
	void contextLoads() {
	}

}
