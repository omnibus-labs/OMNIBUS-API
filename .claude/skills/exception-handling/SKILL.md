# exception-handling

## 언제 사용하나
새 예외 추가, 에러 코드 설계, 예외 처리 방식 질문 시 적용한다.
"예외 어떻게 만들어", "에러코드 추가", "400/404/500 어떻게 반환해" 키워드에 반응한다.

## 패턴 구조

```
ErrorCode (interface, common-core)
    └── {Feature}ErrorCode (enum, {feature}-domain)
            └── {Feature}{ErrorType}Exception (class, {feature}-domain)
                    └── BusinessException (abstract, common-core)
```

## ErrorCode 인터페이스

```java
// omnibus-core/common-core
public interface ErrorCode {
    String code();
    String message();
    HttpStatus httpStatus();
}
```

## 도메인별 ErrorCode Enum

```java
// omnibus-domain/{feature}-domain
@Getter
@RequiredArgsConstructor
public enum DoorErrorCode implements ErrorCode {

    DOOR_NOT_FOUND("DOOR_001", "문을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    DOOR_ACCESS_DENIED("DOOR_002", "문에 접근할 권한이 없습니다.", HttpStatus.FORBIDDEN),
    DOOR_NAME_DUPLICATE("DOOR_003", "이미 존재하는 문 이름입니다.", HttpStatus.CONFLICT);

    private final String code;
    private final String message;
    private final HttpStatus httpStatus;
}
```

## 예외 클래스

```java
// omnibus-domain/{feature}-domain
public class DoorNotFoundException extends BusinessException {
    public DoorNotFoundException() {
        super(DoorErrorCode.DOOR_NOT_FOUND);
    }
}

public class DoorAccessDeniedException extends BusinessException {
    public DoorAccessDeniedException() {
        super(DoorErrorCode.DOOR_ACCESS_DENIED);
    }
}
```

## BusinessException

```java
// omnibus-core/common-core
public abstract class BusinessException extends RuntimeException {
    private final ErrorCode errorCode;

    protected BusinessException(ErrorCode errorCode) {
        super(errorCode.message());
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() { return errorCode; }
}
```

## 사용 위치

- throw 위치: **Service** 계층 (Repository 조회 실패, 권한 검증 실패 등)
- catch 위치: **GlobalExceptionHandler** (`@RestControllerAdvice`)

```java
// Service
public Door findById(String id) {
    return doorRepository.findById(UUID.fromString(id))
            .orElseThrow(DoorNotFoundException::new);
}
```

## 새 예외 추가 체크리스트

1. `{Feature}ErrorCode` enum 에 코드 + 메시지 + HTTP 상태 추가
2. `{Feature}{ErrorType}Exception` 클래스 생성 (`extends BusinessException`)
3. 사용하는 Service 에서 throw

## HTTP 상태 코드 가이드

| 상황 | HTTP 상태 |
|---|---|
| 엔티티를 찾을 수 없음 | 404 NOT_FOUND |
| 권한 없음 | 403 FORBIDDEN |
| 중복/충돌 | 409 CONFLICT |
| 잘못된 요청 데이터 | 400 BAD_REQUEST |
| 인증 안 됨 | 401 UNAUTHORIZED |
| 비즈니스 규칙 위반 | 422 UNPROCESSABLE_ENTITY |
