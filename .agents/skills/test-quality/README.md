# test-quality 스킬

JUnit 5 + Mockito + AssertJ 기반으로 계층별 테스트 작성 방법과 품질 기준을 안내합니다.

## 사용 방법

```
DoorService 테스트 작성해줘
이 테스트 코드 리뷰해줘
Controller 테스트 어떻게 써?
Repository 통합 테스트 만들어줘
```

## 사용하는 프레임워크

| 용도 | 도구 |
|---|---|
| 단위 테스트 | JUnit 5 + Mockito |
| 어서션 | AssertJ |
| Controller 테스트 | MockMvc (`@WebMvcTest`) |
| Repository 테스트 | `@DataJpaTest` + QueryDSL config |
| 공유 픽스처 | `omnibus-test-support` 모듈 |

## 관련 스킬

- `java-code-review` — 테스트 힌트 포함
- `spring-boot-patterns` — 계층별 테스트 위치 이해
