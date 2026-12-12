# Spring Boot RestClient 예제

Java 17 환경에서 네이버·카카오 검색 API별 RestClient를 사용하는 예제입니다.

실행 프로세스에 `NAVER_CLIENT_ID`, `NAVER_CLIENT_SECRET`, `KAKAO_REST_API_KEY` 환경변수를 설정한 뒤 `bash gradlew bootRun`을 실행하세요. 실제 값은 저장소나 로그에 남기지 마세요. 기본 HTTP 로그에는 메서드와 응답 상태 코드만 기록합니다.

`bash gradlew test`는 테스트용 값과 모의 HTTP 응답을 사용하므로 실제 키나 외부 검색 API가 필요하지 않습니다.
