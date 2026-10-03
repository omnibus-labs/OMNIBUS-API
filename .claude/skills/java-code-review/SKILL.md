---
name: java-code-review
description: Use when reviewing omnibus-api Java 21 code or a diff for correctness, safety, and idioms — "코드 리뷰", "review", "이 코드 어때", "문제 있어?".
---

# java-code-review

## 언제 사용하나
"코드 리뷰", "review", "이 코드 어때", "문제 있어?" 키워드가 나올 때 적용한다.

## 리뷰 순서

아래 10개 영역을 순서대로 검토하고, 발견 사항만 출력한다 (이상 없는 항목은 생략).

### 1. Null 안전성
- `Optional` 미반환 시 NPE 가능성
- `@NonNull` 누락
- 컬렉션 반환 시 `null` 대신 빈 컬렉션 반환 여부
- `SequencedCollection` (Java 21) 사용 가능한 `List.getFirst()` / `getLast()` 패턴

### 2. 예외 처리
- `BusinessException` + `ErrorCode` 패턴 사용 여부
- checked 예외를 `RuntimeException` 으로 래핑할 때 원인 전달 여부
- `catch (Exception e)` 같은 과도한 광역 처리
- 예외 메시지에 민감 정보(비밀번호, 토큰) 포함 여부

### 3. 컬렉션 & 스트림
- 스트림 내부에서 외부 상태 변경 (side-effect)
- `.collect(Collectors.toList())` → `.toList()` 로 교체 가능 (Java 16+, 불변 리스트)
- 불필요한 중간 연산
- `Stream.gather()` 활용 가능한 복잡한 파이프라인 (Java 22+)

### 4. 동시성
- `@Transactional` 범위가 필요 이상으로 넓지 않은지
- Spring Session(Redis) 접근 시 직렬화 문제
- `@Async` 사용 시 예외 전파 여부
- Virtual Thread (Spring Boot 3.2+) 와 `synchronized` 블록 혼용 시 carrier thread pinning

### 5. Java 21 이디엄
- 구형 `instanceof` 대신 패턴 매칭 사용 가능 여부
- switch 표현식 + 패턴 매칭 전환 가능 여부
- Record 전환 가능한 단순 DTO 여부
- Sealed interface / class 로 닫힌 계층 표현 가능 여부

```java
// 개선 전
if (shape instanceof Circle) {
    Circle c = (Circle) shape;
    return c.radius() * c.radius() * Math.PI;
}

// 개선 후 (Java 21 패턴 매칭 switch)
return switch (shape) {
    case Circle c  -> c.radius() * c.radius() * Math.PI;
    case Rectangle r -> r.width() * r.height();
};
```

### 6. 리소스 관리
- I/O 자원 `try-with-resources` 처리 여부
- MinIO / HTTP 클라이언트 커넥션 해제
- `InputStream` 을 직접 읽을 때 버퍼 크기 고려

### 7. API 설계
- 응답이 `ApiEntity<T>` 로 감싸져 있는가
- `@ValidUUID`, `@Valid`, `@Validated` 누락 여부
- HTTP 메서드와 행위의 일치 여부
- 멱등성(idempotency) — POST 는 멱등하지 않음을 인지하고 설계

### 8. 성능
- N+1 쿼리 가능성 (`@BatchSize`, `@EntityGraph` 미사용)
- QueryDSL에서 전체 엔티티 조회 후 필드 추출 (Projection 미사용)
- Redis 캐시 가능한 반복 조회
- `@Transactional(readOnly = true)` 누락으로 스냅샷 생성 비용 발생

### 9. 보안
- SQL Injection 위험 (Native Query에 문자열 직접 포함)
- 권한 검증 누락 — 본인 소유가 아닌 리소스 접근
- 민감 데이터를 응답 DTO에 그대로 노출
- `@PreAuthorize` / `@Secured` 적용 여부

### 10. 테스트 힌트
- 분기(조건문) 중 테스트 누락 경로
- 외부 시스템(MinIO, NICE) 의존 로직의 인터페이스 추출 가능 여부
- `@MockBean` 사용 시 Spring Boot 3.4+ 에서는 `@MockitoBean` 으로 교체 권장

## 출력 형식

```
## 코드 리뷰 결과

### 🔴 Critical
- [파일:라인] 설명

### 🟡 개선 권장
- [파일:라인] 설명

### 🔵 Minor / 스타일
- [파일:라인] 설명
```

발견 사항이 없으면 "이상 없음"으로 표기한다.

## 넘기기
- 계층·모듈 위치·OOD 문제는 `architecture-review` 판정으로 넘기고 여기서는 한 줄로만 표시한다.
- 테스트 누락은 `test-quality` 기준으로 판단한다.

## 위임 (컨텍스트 ≥ 200k 또는 큰 diff)
`omnibus-code-reviewer` 에이전트에 리뷰 범위(기본 `git diff main...HEAD`)와, 있으면 planning.json 경로를 넘긴다. 에이전트는 이 스킬의 10개 영역과 출력 형식으로 2차·3차 검증까지 마친 결과만 돌려준다. 메인은 결과를 사용자에게 전달하고, 고칠지는 사용자와 정한다.
