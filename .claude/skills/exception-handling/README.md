# exception-handling 스킬

`BusinessException` + `ErrorCode` 패턴을 사용한 예외 설계와 추가 방법을 안내합니다.

## 사용 방법

```
DoorNotFoundException 만들어줘
에러코드 추가해줘
이 예외 처리가 맞아?
403 에러 어떻게 던져?
```

## 파일 위치 규칙

| 파일 | 위치 |
|---|---|
| `ErrorCode` 인터페이스 | `omnibus-core/common-core` |
| `BusinessException` | `omnibus-core/common-core` |
| `{Feature}ErrorCode` | `omnibus-domain/{feature}-domain` |
| `{Feature}Exception` | `omnibus-domain/{feature}-domain` |

## 관련 스킬

- `spring-boot-patterns` — 예외를 던지는 Service 계층 구조
- `api-design` — 예외가 클라이언트에 전달되는 응답 형식
