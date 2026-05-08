# java-code-review

## 언제 사용하나
"코드 리뷰", "review", "이 코드 어때", "문제 있어?" 키워드가 나올 때 적용한다.

## 리뷰 순서

아래 9개 영역을 순서대로 검토하고, 발견 사항만 출력한다 (이상 없는 항목은 생략).

### 1. Null 안전성
- `Optional` 미반환 시 NPE 가능성
- `@NonNull` 누락
- 컬렉션 반환 시 `null` 대신 빈 컬렉션 반환 여부

### 2. 예외 처리
- `BusinessException` + `ErrorCode` 패턴 사용 여부
- checked 예외를 `RuntimeException` 으로 래핑할 때 원인 전달 여부
- `catch (Exception e)` 같은 과도한 광역 처리

### 3. 컬렉션 & 스트림
- 스트림 내부에서 외부 상태 변경 (side-effect)
- `.collect(Collectors.toList())` → `toList()` 로 교체 가능 (Java 16+)
- 불필요한 중간 연산

### 4. 동시성
- `@Transactional` 범위가 필요 이상으로 넓지 않은지
- Spring Session(Redis) 접근 시 직렬화 문제
- `@Async` 사용 시 예외 전파 여부

### 5. Java 21 이디엄
- 구형 `instanceof` 대신 패턴 매칭 사용 가능 여부
- switch 표현식 전환 가능 여부
- Record 전환 가능한 단순 DTO 여부

### 6. 리소스 관리
- I/O 자원 `try-with-resources` 처리 여부
- MinIO / HTTP 클라이언트 커넥션 해제

### 7. API 설계
- 응답이 `ApiEntity<T>` 로 감싸져 있는가
- `@ValidUUID`, `@Valid`, `@Validated` 누락 여부
- HTTP 메서드와 행위의 일치 여부

### 8. 성능
- N+1 쿼리 가능성 (`@BatchSize`, `@EntityGraph` 미사용)
- QueryDSL에서 전체 엔티티 조회 후 필드 추출 (Projection 미사용)
- Redis 캐시 가능한 반복 조회

### 9. 테스트 힌트
- 분기(조건문) 중 테스트 누락 경로
- 외부 시스템(MinIO, NICE) 의존 로직의 인터페이스 추출 가능 여부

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
