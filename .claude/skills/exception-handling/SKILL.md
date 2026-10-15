---
name: exception-handling
description: Use when adding or reviewing an omnibus-api exception or ErrorCode, choosing an HTTP status for a failure, or mapping a user-visible failure to an existing error code — "예외 어떻게 만들어", "에러코드 추가", "400/404 어떻게 반환해".
---

# exception-handling

## 구조와 위치
```
ErrorCode (interface)            core/common-core  umonaz.omnibus.error
BusinessException (class)        core/common-core  umonaz.omnibus.exception
{Feature}ErrorCode (enum)        domain/domain-rdb     umonaz.omnibus.{feature}.exception
{Feature}{Variant}Exception      domain/domain-rdb     umonaz.omnibus.{feature}.exception
GlobalExceptionAdvice            core/core-web     umonaz.omnibus.advice  → ApiEntity.fail(ErrorDto)
```
Redis 전용 도메인은 `domain-redis`, 인증은 `domain-auth-core` 처럼 **그 도메인을 가진 domain 모듈**에 둔다.

## ErrorCode enum
코드 형식은 `{도메인}-NNN` 이며 기존 표기(`postIt-001`, `DOOR-001`, `USER-001`)를 도메인별로 그대로 따른다. 번호는 enum 마지막 번호 + 1.
```java
@Getter
@RequiredArgsConstructor
public enum PostItErrorCode implements ErrorCode {
    NOT_FOUND_POSTIT("postIt-001", "해당 포스트잇을 찾을 수 없습니다.", HttpStatus.BAD_REQUEST),
    ATTACH_OWN_DOOR_FORBIDDEN("postIt-002", "자신의 문에 포스트잇을 붙일 수 없습니다.", HttpStatus.FORBIDDEN);

    private final String code;
    private final String message;
    private final HttpStatus httpStatus;
}
```

## 예외 클래스 — 변형 하나당 하나
```java
public class PostItNotFoundException extends BusinessException {
    public PostItNotFoundException(final String message) {
        super(PostItErrorCode.NOT_FOUND_POSTIT, message);   // 상세 메시지가 필요 없으면 super(code)
    }
}
```

## 던지는 곳 · 잡는 곳
- 던지기: UseCase · Validator · Adapter(`Loader` 조회 실패). Controller · Facade 에서는 만들지 않는다.
- 잡기: `GlobalExceptionAdvice` 만. 개별 Controller 에 `@ExceptionHandler` 를 두지 않는다.
- `catch (Exception e)` 로 삼키지 않는다. 외부 연동 예외는 원인을 담아 `BusinessException` 으로 감싼다.

## HTTP 상태
| 상황 | 상태 |
|---|---|
| 요청 값 오류 · 대상 없음(기존 관례) | 400 |
| 인증 안 됨 | 401 |
| 타인 리소스 · 권한 없음 · 유료 미구매 | 403 |
| 중복 · 상태 충돌 | 409 |
새 도메인은 대상 없음에 404 를 써도 되지만, 기존 도메인은 그 enum 의 관례를 따른다.

## 새 예외 체크리스트
1. `{Feature}ErrorCode` 에 다음 번호로 추가
2. `{Feature}{Variant}Exception extends BusinessException` 생성
3. `docs/ERROR_CODE_SPECIFICATION.md` 표와 변경 이력에 추가
4. 실패 경로 테스트 추가 (`test-quality`)
