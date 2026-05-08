# java-code-review 스킬

Java 21 + Spring Boot 3.x 기준으로 코드를 9개 영역에서 체계적으로 검토합니다.

## 사용 방법

```
이 코드 리뷰해줘
DoorService 문제 있어?
PR 올리기 전에 검토해줘
```

## 심각도 기준

| 심각도 | 의미 |
|---|---|
| 🔴 Critical | 버그, 보안, 데이터 손실 가능성 — 즉시 수정 |
| 🟡 개선 권장 | 성능, 유지보수성 저하 — 가능하면 수정 |
| 🔵 Minor | 스타일, 관례 불일치 — 선택 사항 |

## 관련 스킬

- `spring-boot-patterns` — 계층 구조 위반 집중 검토
- `jpa-patterns` — JPA/QueryDSL 전용 검토
- `exception-handling` — 예외 처리 패턴 집중 검토
