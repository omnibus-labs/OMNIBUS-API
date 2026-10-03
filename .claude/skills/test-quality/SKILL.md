---
name: test-quality
description: Use when writing, reviewing, or planning omnibus-api tests for UseCase, Controller, or Adapter/Repository code, or when deciding which test type covers an Issue's acceptance criteria — "테스트 작성", "테스트 어떻게 써", "커버리지".
---

# test-quality

## 계층별 테스트 형태 (저장소 관례)
| 대상 | 형태 | 의존 대체 |
|---|---|---|
| UseCase · Validator | 순수 단위 테스트 (Spring 없음) | `mock(PostItLoader.class)` 등 `port.out` 을 mock |
| Controller | `MockMvcBuilders.standaloneSetup(new XController(facade))` | Facade 를 `mock()`, `setCustomArgumentResolvers(new LoginTokenResolver())`, `setControllerAdvice(new GlobalExceptionAdvice())` |
| Adapter · Repository · 쿼리 | `@DataJpaTest` | 실제 JPA. 커스텀 QueryDSL 쿼리는 전수 |
| 스프링 컨텍스트가 꼭 필요할 때 | `@SpringBootTest` + `@MockitoBean` | `@MockBean` 은 deprecated, 쓰지 않는다 |

로그인 사용자는 `SecurityContextHolder` 에 `NiceAuthenticationToken.of(List.of(), userId, "token")` 을 넣고 `@AfterEach` 에서 `clearContext()` 한다.

```java
@DisplayName("DoorAdController — 전단지 삭제 API")
class DoorAdControllerTest {
    @BeforeEach
    void setUp() {
        doorAdFacade = mock(DoorAdFacade.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new DoorAdController(doorAdFacade))
                .setCustomArgumentResolvers(new LoginTokenResolver())
                .setControllerAdvice(new GlobalExceptionAdvice())
                .build();
    }

    @Nested
    @DisplayName("DELETE /api/door/ads/{adId}")
    class Delete { /* @Test ... */ }
}
```

## 픽스처
`test-support` 모듈의 `testFixtures` (`door/fixture`, `postit/fixture`, `user` 등) 를 먼저 찾아 쓴다. 의존은 `testImplementation(testFixtures(project(":test-support")))`. 새 픽스처는 여러 모듈이 쓸 때만 여기에 추가한다.

## 작성 규칙
- 클래스와 `@Nested` 에 한국어 `@DisplayName` 을 단다. 메서드 이름보다 DisplayName 이 시나리오를 말한다.
- given-when-then 구조, AssertJ (`assertThat`, `assertThatThrownBy(...).isInstanceOf(PostItNotFoundException.class)`).
- 성공 경로와 함께 실패 경로(예외 · 타인 리소스 · 차단 · 한도 초과)를 쓴다. 엣지 케이스 목록은 `omnibus-domain-context`.
- Controller 테스트는 `$.success` 와 실패 시 `$.error.code` 를 검증한다.
- Issue 의 AC 항목 하나가 최소 하나의 테스트에 대응되게 한다.

## 위임 (컨텍스트 ≥ 200k)
전체 테스트 실행과 실패 분석은 서브에이전트에 맡긴다. 프롬프트는 "`./gradlew :<module>:test` 실행 후 실패한 테스트 이름과 첫 원인 줄만 반환" 으로 준다.
