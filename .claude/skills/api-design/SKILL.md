---
name: api-design
description: Use when designing or reviewing an omnibus-api REST endpoint, URL, request validation, pagination, or ApiEntity response shape — "API 어떻게 만들어", "엔드포인트 설계", "응답 형식".
---

# api-design

## 언제 사용하나
새 API 엔드포인트 설계, REST 규칙 검토, 응답 형식 확인 시 적용한다.
"API 어떻게 만들어", "엔드포인트 설계", "응답 형식" 키워드에 반응한다.

## 응답 형식 — ApiEntity<T>

모든 응답은 `ApiEntity` 로 감싼다.

```java
// 성공
return ApiEntity.ok(response);           // 200 + data
return ApiEntity.ok();                   // 200 + empty

// 실패 — GlobalExceptionHandler 에서 처리
return ApiEntity.fail(ErrorDto.of(errorCode));
```

응답 JSON 구조:
```json
{
  "data": { ... },
  "success": true,
  "error": null
}
```

에러 JSON 구조:
```json
{
  "data": null,
  "success": false,
  "error": {
    "code": "DOOR_001",
    "message": "문을 찾을 수 없습니다."
  }
}
```

## URL 설계 규칙

```
GET    /api/{feature}           — 목록 조회
GET    /api/{feature}/{id}      — 단건 조회
POST   /api/{feature}           — 생성
PATCH  /api/{feature}/{id}      — 부분 수정
DELETE /api/{feature}/{id}      — 삭제
```

- `{id}` 는 UUID 형식, 반드시 `@ValidUUID` 적용
- 리소스명은 복수형이 아닌 단수형 사용 (프로젝트 관례)
- 중첩 리소스: `/api/door/{doorId}/postIt`
- 동사형 행위는 서브리소스로 표현: `POST /api/door/{id}/publish`

## Springdoc Swagger 분리 패턴

```java
// 인터페이스 — Swagger 어노테이션 전담
public interface DoorControllerSwagger {

    @Operation(summary = "문 단건 조회")
    @ApiResponse(responseCode = "200", description = "성공")
    @ApiResponse(responseCode = "404", description = "문을 찾을 수 없음")
    ApiEntity<DoorResponse> find(@PathVariable String id);
}

// 구현 — 순수 로직만
@RestController
@RequestMapping("/api/door")
public class DoorController implements DoorControllerSwagger {
    @GetMapping("/{id}")
    public ApiEntity<DoorResponse> find(@PathVariable @ValidUUID String id) {
        return ApiEntity.ok(doorFacade.find(id));
    }
}
```

## 페이지네이션

### Offset 기반 (일반 목록)
```java
@GetMapping
public ApiEntity<Page<DoorResponse>> findAll(
    @RequestParam(defaultValue = "0") int page,
    @RequestParam(defaultValue = "20") int size,
    @RequestParam(defaultValue = "createdAt") String sortBy,
    @RequestParam(defaultValue = "DESC") Sort.Direction direction
) {
    Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
    return ApiEntity.ok(doorFacade.findAll(pageable));
}
```

### Cursor 기반 (무한 스크롤, 대용량) — 미도입, 도입 시 아래 형태
```java
// 요청: GET /api/door?cursor=<lastId>&size=20
@GetMapping
public ApiEntity<CursorPage<DoorResponse>> findAll(
    @RequestParam(required = false) @ValidUUID String cursor,
    @RequestParam(defaultValue = "20") @Max(100) int size
) {
    return ApiEntity.ok(doorFacade.findAll(cursor, size));
}

// 응답 DTO
public record CursorPage<T>(
    List<T> content,
    String nextCursor,  // 다음 요청에 사용할 커서 (마지막 항목 ID)
    boolean hasNext
) {}
```

## 검증 그룹 (CrudGroup)

생성/수정에서 검증 규칙이 다를 때 사용:

```java
public class DoorRequest {
    @NotNull(groups = CrudGroup.Create.class)
    @Null(groups = CrudGroup.Update.class)
    private String name;
}

// Controller
@PostMapping
public ApiEntity<DoorResponse> create(
    @RequestBody @Validated(CrudGroup.Create.class) DoorRequest request) { ... }
```

## 멱등성 (Idempotency) — 미도입, 도입 시 아래 형태

POST 요청의 중복 실행을 방지할 때 `Idempotency-Key` 헤더를 사용한다.

```java
@PostMapping
public ApiEntity<DoorResponse> create(
    @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
    @RequestBody @Validated(CrudGroup.Create.class) DoorCreateRequest request
) {
    return ApiEntity.ok(doorFacade.create(request, idempotencyKey));
}
```

## API 버전 관리

현재 프로젝트는 URL 버전 관리를 기본으로 한다.
- 현재: `/api/{feature}` (v1 암묵적)
- 버전 변경 필요 시: `/api/v2/{feature}` 로 신규 컨트롤러 생성
- 이전 버전 deprecated 처리: `@Deprecated` + Swagger `@Operation(deprecated = true)`

## 체크리스트

- [ ] 반환 타입이 `ApiEntity<T>` 인가
- [ ] UUID path variable 에 `@ValidUUID` 적용
- [ ] 컨트롤러 클래스에 `@Validated` 존재
- [ ] Swagger 어노테이션은 `{Feature}ControllerSwagger` 인터페이스에만
- [ ] HTTP 메서드와 행위 일치 (PATCH=부분수정, PUT 사용 지양)
- [ ] 에러 응답 코드가 `{Feature}ErrorCode` 에 정의되어 있는가
- [ ] 대용량 목록에 cursor 기반 페이지네이션 적용 여부 검토
- [ ] 중복 실행 위험이 있는 POST 에 멱등성 키 적용 검토
