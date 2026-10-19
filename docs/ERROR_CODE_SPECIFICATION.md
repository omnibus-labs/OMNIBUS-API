# ERROR CODE SPECIFICATION

| 항목 | 내용 |
|---|---|
| 문서 번호 | OMNIBUS-SPEC-ERR-001 |
| 버전 | v1.9 |
| 작성일 | 2026-09-17 |
| 상태 | ACTIVE |

---

## 개요

Omnibus API 서버에서 사용하는 모든 에러 코드를 정의합니다.
모든 에러 코드는 `ErrorCode` 인터페이스를 구현한 enum 으로 관리되며,
`BusinessException` 을 통해 클라이언트에 전달됩니다.

```
interface ErrorCode
  └── code()       : String      — 에러 식별자 (예: USER-001)
  └── message()    : String      — 사용자 메시지
  └── httpStatus() : HttpStatus  — HTTP 응답 상태 코드
```

---

## 변경 이력

| 버전 | 날짜 | 변경 내용 |
|---|---|---|
| v1.12 | 2026-10-19 | 앱 잠금 비밀번호 코드(`USER-LOCK-001` ~ `USER-LOCK-004`) 추가 |
| v1.11 | 2026-09-24 | AdMob SSV 리워드를 유료 기능 6종이 함께 씀 — `AD-006` ~ `AD-009` 가 포스트잇 구매·노크·낙서·지우개에서도 나옴. `AD-008` 의 뜻을 「다른 전단지」에서 「다른 기능이나 다른 대상」으로 넓힘. `DOOR-005` 에 `rewarded` 재원 추가 |
| v1.10 | 2026-09-17 | SSV 콜백은 서명 검증에 실패해도 `AD-010` 이 아니라 200 — AdMob 콘솔 URL 확인이 403 으로 막혀 바꿈. `AD-010` 은 삭제 시점 판정에만 남음 |
| v1.9 | 2026-09-17 | `NotificationErrorCode`(문 활동 알림함) · `NewsErrorCode`(소식) 추가 |
| v1.8 | 2026-09-08 | `AD-005` 폐기 — 앱이 `transaction_id` 를 알 수 없어 서버가 리워드를 찾도록 바뀌었고, 없으면 `AD-006` 으로 통합 |
| v1.7 | 2026-09-06 | `AdErrorCode`(전단지) 문서화 + AdMob SSV 보상형 광고 검증 코드(`AD-005` ~ `AD-010`) 추가 |
| v1.6 | 2026-09-05 | `PlaceErrorCode`(빈소 위치 검색) 추가 |
| v1.5 | 2026-08-31 | `DoorErrorCode` 에 무료 지우개 차감 코드(`DOOR_INSUFFICIENT_FREE_ERASER`, `DOOR_INVALID_ERASER_SOURCE`) 추가 |
| v1.4 | 2026-08-30 | `RoomErrorCode` 에 타인 방 입장 거부 코드(`FORBIDDEN_NOT_INYEON`, `FORBIDDEN_PRIVATE`) 추가 |
| v1.3 | 2026-08-29 | `KnockErrorCode`(노크·방문 허가) 추가 |
| v1.2 | 2026-08-24 | `ObituaryContactErrorCode`(부고 연락처) 추가 |
| v1.1 | 2026-05-08 | `RelationErrorCode` prefix 오류 수정 (`DOODLE` → `RELATION`), `DoorDecorationErrorCode` prefix 오류 수정 (`DOOR` → `DECORATION`), `TimeLineErrorCode` prefix 오류 수정 (`SECRET` → `TIMELINE`) |
| v1.0 | 2026-05-08 | 최초 작성 |

---

## 에러 코드 prefix 일람

| Prefix | 도메인 | enum 클래스 |
|---|---|---|
| `BUSINESS` | 공통 비즈니스 | `BusinessErrorCode` |
| `AUTH` | 인증 | `AuthErrorCode` |
| `ACCOUNT` | 본인인증(NICE) | `AccountErrorCode` |
| `USER` | 사용자 | `UserErrorCode` |
| `DOOR` | 문 | `DoorErrorCode` |
| `DECORATION` | 문 꾸미기 | `DoorDecorationErrorCode` |
| `INTERIOR` | 인테리어 | `InteriorErrorCode` |
| `ROOM` | 방 | `RoomErrorCode` |
| `postIt` | 포스트잇 | `PostItErrorCode` |
| `DOODLE` | 낙서 | `DoodleErrorCode` |
| `RELATION` | 인연 | `RelationErrorCode` |
| `SECRET` | 비밀 | `SecretErrorCode` |
| `TIMELINE` | 인생 연혁 | `TimeLineErrorCode` |
| `ASSET` | 에셋(이미지) | `AssetErrorCode` |
| `OBITUARY-CONTACT` | 부고 연락처(주소록) | `ObituaryContactErrorCode` |
| `KNOCK` | 노크·방문 허가 | `KnockErrorCode` |
| `NOTIFICATION` | 문 활동 알림함(포스트잇·낙서) | `NotificationErrorCode` |
| `NEWS` | 소식 | `NewsErrorCode` |
| `PLACE` | 빈소 위치 검색 | `PlaceErrorCode` |
| `AD` | 전단지(광고지)·보상형 광고 | `AdErrorCode` |
| `ASSET-WORKER` | 에셋 워커 | `AssetWorkerErrorCode` |

---

## 에러 코드 상세

### BUSINESS — 공통 비즈니스

> **위치** `omnibus-core/common-core` · `umonaz.omnibus.exception.BusinessErrorCode`

| 코드 | 상수명 | 메시지 | HTTP |
|---|---|---|---|
| `BUSINESS-001` | `ENCRYPTION_FAILED` | 암호화 중 오류가 발생했습니다. | 500 |
| `BUSINESS-002` | `INVALID_SORT_TYPE` | 해당 방식은 올바른 정렬 방식이 아닙니다. | 400 |

---

### AUTH — 인증

> **위치** `domain/domain-auth-core` · `umonaz.omnibus.auth.exception.AuthErrorCode`

| 코드 | 상수명 | 메시지 | HTTP |
|---|---|---|---|
| `AUTH-001` | `AUTH_TOKEN_NOT_FOUND` | 해당 인증 토큰을 찾을 수 없어요. | 400 |
| `AUTH-002` | `AUTH_SESSION_EXPIRED` | 인증 세션이 만료되었어요. | 400 |

---

### ACCOUNT — 본인인증 (NICE)

> **위치** `domain/domain-account-core` · `umonaz.omnibus.account.domain.exception.AccountErrorCode`

| 코드 | 상수명 | 메시지 | HTTP |
|---|---|---|---|
| `ACCOUNT-001` | `ACCOUNT_FAILED_SAVE` | 인증키를 저장하는 중 오류가 발생했어요. | 500 |
| `ACCOUNT-002` | `ACCOUNT_NOT_FOUND` | 인증 중에 데이터가 손실되었습니다. | 500 |
| `ACCOUNT-003` | `ACCOUNT_ENCRYPTION_FAILED` | 인증 중에 암호화에 실패했습니다. | 500 |
| `ACCOUNT-004` | `ACCOUNT_DECRYPTION_FAILED` | 인증 중에 복호화에 실패했습니다. | 500 |
| `ACCOUNT-005` | `ACCOUNT_PAYLOAD_RESPONSE_FAILED` | 인증 Payload로 반환하는 중에 실패했습니다. | 500 |
| `ACCOUNT-006` | `ACCOUNT_AUTH_VALID_FAILED` | 인증 유효성 검사에 실패했습니다. | 500 |
| `ACCOUNT-007` | `ACCOUNT_NICE_API_INTERNAL_SERVER` | NICE API 통신 오류가 발생했습니다. | 500 |

---

### USER — 사용자

> **위치** `domain/domain-rdb` · `umonaz.omnibus.users.exception.UserErrorCode`

| 코드 | 상수명 | 메시지 | HTTP |
|---|---|---|---|
| `USER-001` | `INVALID_USER` | 사용자 검증 중, 오류가 발생했습니다. | 400 |
| `USER-002` | `USER_NOT_SUPPORTED_TYPE` | 해당 값은 지원하지 않습니다! | 400 |
| `USER-003` | `USER_NOT_FOUND` | 등록된 사용자가 아닙니다. | 400 |
| `USER-LOCK-001` | `LOCK_PASSWORD_MISMATCH` | 비밀번호가 일치하지 않습니다. | 400 |
| `USER-LOCK-002` | `LOCK_PASSWORD_ALREADY_REGISTERED` | 이미 잠금 비밀번호를 설정했습니다. | 409 |
| `USER-LOCK-003` | `LOCK_PASSWORD_NOT_REGISTERED` | 잠금 비밀번호를 먼저 설정해 주세요. | 409 |
| `USER-LOCK-004` | `LOCK_PASSWORD_ATTEMPTS_EXCEEDED` | 비밀번호를 여러 번 틀렸습니다. 잠시 후 다시 시도해 주세요. | 429 |

> 잠금 해제·변경은 연속 5회 실패하면 5분 동안 맞는 비밀번호여도 `USER-LOCK-004` 입니다. 5번째 실패 응답부터 `USER-LOCK-004` 가 나갑니다.

---

### DOOR — 문

> **위치** `domain/domain-rdb` · `umonaz.omnibus.door.exception.DoorErrorCode`

| 코드 | 상수명 | 메시지 | HTTP |
|---|---|---|---|
| `DOOR-001` | `DOOR_NOT_FOUND` | 해당 문은 등록되지 않았어요 | 400 |
| `DOOR-002` | `DOOR_INVALID_SORT_TYPE` | 해당 방식은 올바른 정렬 방식이 아닙니다. | 400 |
| `DOOR-003` | `DOOR_NOT_CREATED` | 문을 아직 만들지 않았어요. | 400 |
| `DOOR-004` | `DOOR_INSUFFICIENT_FREE_ERASER` | 사용 가능한 무료 지우개가 없어요 | 400 |
| `DOOR-005` | `DOOR_INVALID_ERASER_SOURCE` | 지원하지 않는 지우개 종류예요 | 400 |

> `DOOR-005` 가 받는 `source` 는 `free` 와 `rewarded` 둘입니다. `free` 는 계정에 지급된 무료 잔량에서
> 깎고, `rewarded` 는 보상형 광고를 본 사실 하나를 씁니다(`AD-006` 계열이 그 판정을 맡습니다).
> `rewarded` 는 **무료 잔량을 건드리지 않으므로** 응답의 `eraserCount` 는 그대로이며, 그 값은 언제나
> 「남은 무료」입니다. 그래서 `DOOR-004`(잔량 없음)는 `free` 에서만 납니다.

---

### DECORATION — 문 꾸미기

> **위치** `domain/domain-rdb` · `umonaz.omnibus.decoration.exception.DoorDecorationErrorCode`

| 코드 | 상수명 | 메시지 | HTTP |
|---|---|---|---|
| `DECORATION-001` | `DOOR_DECORATION_NOT_FOUND` | 해당 문 꾸미기 아이템을 찾을 수 없어요. | 400 |
| `DECORATION-002` | `DOOR_DECORATION_INVALID_TYPE` | 해당 타입의 문 꾸미기 아이템이 아닙니다. | 400 |
| `DECORATION-003` | `DOOR_DECORATION_RESPONSE_MAPPING_FAILED` | 응답 DTO 변환 중 예기치 못한 오류가 발생했습니다. | 400 |

---

### INTERIOR — 인테리어

> **위치** `domain/domain-rdb` · `umonaz.omnibus.interior.exception.InteriorErrorCode`

| 코드 | 상수명 | 메시지 | HTTP |
|---|---|---|---|
| `INTERIOR-001` | `INTERIOR_NOT_FOUND` | 해당 방 꾸미기(인테리어) 아이템을 찾을 수 없어요. | 400 |
| `INTERIOR-002` | `INTERIOR_UN_SUPPORTED_OPTION` | 해당 방 꾸미기(인테리어) 아이템은 적용할 수 있는 옵션이 없습니다. | 400 |
| `INTERIOR-003` | `INTERIOR_INVALID_TYPE` | 해당 타입의 방 꾸미기(인테리어) 아이템이 아닙니다. | 400 |

---

### ROOM — 방

> **위치** `domain/domain-rdb` · `umonaz.omnibus.room.RoomErrorCode`

| 코드 | 상수명 | 메시지 | HTTP |
|---|---|---|---|
| `ROOM-001` | `ROOM_NOT_FOUND` | 해당 문을 찾을 수 없습니다. | 400 |
| `ROOM-002` | `NOT_SUPPORTED_VISIT_PERMISSION` | 지원하지 않는 방문 권한입니다. | 400 |
| `FORBIDDEN_NOT_INYEON` | `FORBIDDEN_NOT_INYEON` | 인연에게만 열려 있는 방입니다. | 403 |
| `FORBIDDEN_PRIVATE` | `FORBIDDEN_PRIVATE` | 주인만 볼 수 있는 방입니다. | 403 |

> 두 입장 거부 코드만 `ROOM-00N` 형식을 따르지 않습니다. 입장 판정 조회
> (`GET /api/rooms/{targetUserId}/entry-eligibility`)가 200 과 함께 내려주는 `reasonCode` 와
> 같은 값이어야 하기 때문입니다. 타인 방 조회(`GET /api/rooms/{targetUserId}`)는 같은 상황에서 403 을
> 내리는데, 값이 갈리면 앱이 안내 문구 분기를 두 벌 갖게 됩니다.
> 값은 `VisitPermission` 이 갖는 하나의 상수에서 두 API 모두 뽑아 씁니다.
>
> 방문 권한에 막혀도 노크로 받은 방문 허가(`GET /api/knocks/visit-access`)가 살아 있으면 방 데이터를
> 내려줍니다. 「인연에게만」인 방을 노크로 여는 것이 노크 기능 자체라 두 판단은 OR 입니다.
>
> 방문 권한의 기본값은 「나만 보기」(`PRIVATE_ONLY`)입니다. 새로 만드는 방과 컬럼 DEFAULT 가 같은 값이라,
> 사용자가 직접 열기 전에는 타인이 들어오지 못합니다. 다만 `V2026.08.25` 가 「모두 개방」으로 채운 기존 방은
> 그대로 둡니다. 사용자가 바꾼 적 없는 설정 때문에 오가던 방문이 끊기지 않아야 하기 때문입니다.
>
> 방을 아직 만들지 않은 사용자를 조회하는 것은 에러가 아닙니다. 입장 판정이 그런 사용자를 컬럼 DEFAULT 와 같은
> 「나만 보기」로 보므로 주인 자신이나 노크 허가를 받은 뷰어만 통과하고, 통과했다면 타인 방 조회도 404 대신
> `roomId` 가 빈 빈 방을 200 으로 내려줍니다. 조회 경로에서 대신 방을 만들어 주지는 않습니다.

---

### postIt — 포스트잇

> **위치** `domain/domain-rdb` · `umonaz.omnibus.postit.exception.PostItErrorCode`

| 코드 | 상수명 | 메시지 | HTTP |
|---|---|---|---|
| `postIt-001` | `NOT_FOUND_POSTIT` | 해당 포스트잇을 찾을 수 없습니다. | 400 |
| `postIt-002` | `ATTACH_OWN_DOOR_FORBIDDEN` | 자신의 문에 포스트잇을 붙일 수 없습니다. | 403 |
| `postIt-003` | `ATTACH_TARGET_DOOR_NOT_FOUND` | 포스트잇을 붙일 대상 문을 찾을 수 없습니다. | 400 |
| `postIt-004` | `POSTIT_INVALID_REQUEST` | 잘못된 요청입니다. | 400 |
| `postIt-005` | `OWNER_ONLY_NOT_ENTITLED` | 「문 주인에게만 공개」는 인연이거나 별도 구매가 필요합니다. | 403 |
| `postIt-006` | `POSITION_EDIT_FORBIDDEN` | 포스트잇 위치는 문 주인만 옮길 수 있습니다. | 403 |
| `postIt-007` | `OWNER_CAN_EDIT_POSITION_ONLY` | 문 주인은 포스트잇 위치만 수정할 수 있습니다. | 403 |
| `postIt-008` | `POSTIT_BLOCKED` | 차단한 상대이거나 나를 차단한 상대의 문에는 포스트잇을 붙일 수 없어요. | 403 |
| `postIt-009` | `PAYMENT_ALREADY_USED` | 이미 사용된 결제 정보입니다. | 409 |
| `postIt-010` | `POSTIT_DAILY_QUOTA_EXCEEDED` | 오늘 이 문에 남길 수 있는 포스트잇을 모두 썼어요. 추가로 남기려면 구매가 필요해요. | 403 |

> `postIt-005` 는 비인연이 「문 주인에게만 공개」(`visibleToPublic: false`)로 쓰려 하는데 유료 권한이
> 없을 때 반환됩니다. 인연이면 무료라 이 코드가 나오지 않습니다. 앱은 이 코드를 받으면 구매
> 다이얼로그를 띄우고, `POST /api/postIt/owner-only/purchase` 로 권한을 적립한 뒤 같은 요청을 다시
> 보냅니다. 권한은 **1회 소비형**이라 저장이 성공하면 하나가 차감되므로, 같은 흐름을 다시 타려면 다시
> 구매해야 합니다. 작성 전 확인은 `GET /api/postIt/owner-only/eligibility` 를 씁니다.
>
> 「전체 공개 → 문 주인에게만 공개」로 바꾸는 PATCH 도 같은 코드·같은 차감입니다. 이미 비공개인
> 포스트잇의 내용만 고치는 수정은 권한을 다시 보지 않으므로 차감되지 않습니다.
>
> **`paymentId` 는 더 이상 결제 증거가 아닙니다.** 오픈 베타 동안 두 구매의 자격은 보상형 광고 시청
> 기록이 판정하며(`AD-006` 계열), `paymentId` 는 재시도를 가려내는 멱등 키로만 남았습니다. 선택 필드라
> 보내지 않으면 소비한 리워드의 `transaction_id` 가 그 자리를 대신합니다.
>
> `postIt-009` 는 이미 쓴 `paymentId` 로 권한을 적립하려 할 때 반환됩니다. 「문 주인에게만 공개」
> 구매(`POST /api/postIt/owner-only/purchase`)와 「추가 작성 1회」 구매(`POST /api/postIt/purchase`)가
> 같은 코드를 씁니다. 같은 사용자가 같은 `paymentId` 로 다시 요청하는 것은 재시도로 보고 적립 없이 현재
> 잔여를 그대로 돌려줍니다(멱등, `granted: false`). 「추가 작성 1회」는 크레딧이 문 하나에 묶이므로 같은
> 사용자라도 **다른 문**에 쓴 `paymentId` 면 이 코드입니다. `uk_postit_owner_only_payment` ·
> `uk_postit_attach_payment` 유니크 키가 동시 요청 경합까지 막습니다. 노크의 `KNOCK-006` 과 같은 판정입니다.
> (상수명은 `OWNER_ONLY_PAYMENT_ALREADY_USED` 에서 바뀌었고 코드·메시지·HTTP 는 그대로입니다.)
>
> `postIt-010` 은 비인연이 `POST /api/postIt/by-user/{id}` 로 포스트잇을 남기려 하는데, 오늘(KST) 그 문
> 주인에게 무료 1회를 이미 썼고 그 문에 쓸 유료 크레딧도 없을 때 반환됩니다. 인연이면 한도가 없어 이
> 코드가 나오지 않습니다. 앱은 이 코드를 받으면 「1회당 1,000원」 구매 다이얼로그를 띄우고,
> `POST /api/postIt/purchase` 로 그 문에 크레딧을 적립한 뒤 같은 요청을 다시 보냅니다. 무료는 KST 자정에
> 돌아오고, 포스트잇을 지워도 돌아오지 않습니다. 작성 전 확인은 `GET /api/postIt/eligibility` 를 씁니다.
> 429 가 아닌 것은 기다려서 풀리는 제한이 아니라 구매로 푸는 권한이기 때문입니다(`postIt-005` 와 같은 403).
>
> 한도와 공개 범위가 모두 막히면 `postIt-010` 이 먼저 나옵니다. 크레딧을 사서 다시 보내면 그다음에
> `postIt-005` 를 받을 수 있습니다.

---

### DOODLE — 낙서

> **위치** `domain/domain-rdb` · `umonaz.omnibus.doodle.exception.DoodleErrorCode`

| 코드 | 상수명 | 메시지 | HTTP |
|---|---|---|---|
| `DOODLE-001` | `DOODLE_NOT_FOUND` | 해당 낙서를 찾을 수 없습니다. | 400 |
| `DOODLE-002` | `DOODLE_DELETE_FAILED` | 낙서를 지우는 도중 오류가 발생했어요. | 500 |

---

### RELATION — 인연

> **위치** `domain/domain-rdb` · `umonaz.omnibus.relation.exception.RelationErrorCode`

| 코드 | 상수명 | 메시지 | HTTP |
|---|---|---|---|
| `RELATION-001` | `LIMIT_EXCEEDED` | 인연은 최대 50명까지 맺을 수 있습니다. | 400 |
| `RELATION-002` | `ALREADY_REGISTERED` | 이미 등록된 인연입니다. | 400 |
| `RELATION-003` | `RELATION_NOT_FOUND` | 등록된 요청이 아닙니다. | 400 |
| `RELATION-004` | `RELATION_DELETE_FAILED` | 요청을 지우는 도중 오류가 발생했어요. | 500 |
| `RELATION-005` | `RELATION_INVALID_REQUEST` | 잘못된 요청입니다. | 400 |
| `RELATION-006` | `RELATION_NOT_SUPPORTED` | 해당 값은 지원하지 않습니다! | 400 |
| `RELATION-007` | `REQUEST_LIMIT_EXCEEDED` | 지금은 이 사용자에게 친구 요청을 보낼 수 없어요. | 429 |

> `RELATION-001`은 인연 정원(최대 50명)에 도달한 사용자가 관계를 하나 더 늘리려 할 때 반환됩니다.
> 정원에는 수락 완료(`accepted`)된 인연과 보관 기간(기본 30일)이 남은 대기중(`pending`) 요청을 함께 포함하며,
> 거절·만료된 관계는 제외합니다. 검사 시점은 두 곳이며 각각 한쪽만 검사합니다.
>
> | 시점 | API | 검사 대상 |
> |---|---|---|
> | 신청 | `POST /api/relation` | 요청자 |
> | 수락 | `PATCH /api/relation/{relationId}` (`status: accepted`) | 수락자 |
>
> `RELATION-006`은 `status` 로 지원하지 않는 값이 들어왔을 때만 반환됩니다.
> 관계명(`relation`)은 서버가 분류하지 않는 자유 라벨이라 더 이상 이 코드를 쓰지 않습니다.
> 앞뒤 공백을 제거한 뒤 1~10자를 벗어나거나 HTML 태그 문자(`<`, `>`)·제어문자가 섞이면
> 요청 검증 단계에서 `VALIDATION_ERROR`(400)로 거절합니다.
>
> `RELATION-007`은 동일 상대에게 보낼 수 있는 누적 요청 횟수(기본 3회)를 초과했을 때 반환됩니다.
> 거절/만료 여부를 추론할 수 없도록 종료 사유를 밝히지 않는 중립적인 문구를 사용하며, 사유별로 다른 코드·메시지를 추가해서는 안 됩니다.

---

### SECRET — 비밀

> **위치** `domain/domain-rdb` · `umonaz.omnibus.secrets.exception.SecretErrorCode`

| 코드 | 상수명 | 메시지 | HTTP |
|---|---|---|---|
| `SECRET-001` | `SECRET_NOT_FOUND` | 등록된 비밀이 아닙니다. | 400 |
| `SECRET-002` | `SECRET_NOT_SUPPORTED_TYPE` | 해당 값은 지원하지 않습니다! | 400 |

---

### TIMELINE — 인생 연혁

> **위치** `domain/domain-rdb` · `umonaz.omnibus.timeline.exception.TimeLineErrorCode`

| 코드 | 상수명 | 메시지 | HTTP |
|---|---|---|---|
| `TIMELINE-001` | `TIME_LINE_NOT_FOUND` | 등록된 인생 연혁이 아닙니다. | 400 |

---

### ASSET — 에셋 (이미지)

> **위치** `domain/domain-rdb` · `umonaz.omnibus.asset.exception.AssetErrorCode`

| 코드 | 상수명 | 메시지 | HTTP |
|---|---|---|---|
| `ASSET-001` | `IMAGE_NOT_FOUND` | 해당 리소스(이미지)를 찾을 수 없습니다. | 400 |
| `ASSET-002` | `ASSET_CONVERT_ERROR` | 리소스(이미지) 변환 중 오류가 발생했습니다. | 500 |

---

### ASSET-WORKER — 에셋 워커

> **위치** `omnibus-worker/asset-worker` · `umonaz.omnibus.error.AssetWorkerErrorCode`

| 코드 | 상수명 | 메시지 | HTTP |
|---|---|---|---|
| `ASSET-WORKER-001` | `ASSET_WORKER_ERROR` | 이미지 처리 중 오류가 발생했습니다. | 500 |

---

### OBITUARY-CONTACT — 부고 연락처 (설정 > 주소록)

> **위치** `domain/domain-rdb` · `umonaz.omnibus.obituary.ObituaryContactErrorCode`

| 코드 | 상수명 | 메시지 | HTTP |
|---|---|---|---|
| `OBITUARY-CONTACT-004` | `CONTACT_NOT_FOUND` | 등록된 부고 연락처가 아닙니다. | 404 |
| `OBITUARY-CONTACT-005` | `DUPLICATE_CONTACT` | 이미 주소록에 등록된 분입니다. | 409 |
| `OBITUARY-CONTACT-006` | `NOT_OWNED` | 본인이 등록한 부고 연락처만 삭제할 수 있습니다. | 403 |
| `OBITUARY-CONTACT-007` | `SELF_CONTACT` | 본인은 주소록에 추가할 수 없습니다. | 400 |

> `001`~`003`은 비워 둡니다. 이름 누락, `phoneNumber`·`userCode` 동시/미전송, 전화번호 형식 오류는
> 요청 형태만 보고 판정할 수 있어 요청 DTO 의 Bean Validation 이 컨트롤러에 닿기 전에 400 으로 막습니다.
> 도메인이 같은 규칙을 다시 검사하지 않으므로 전용 코드도 두지 않습니다.
>
> `userCode` 에 해당하는 회원이 없는 경우는 전용 코드 대신 `USER-003` 을 반환합니다.
> 사유가 다른 사용자 조회 API 와 같아 코드를 나눌 이유가 없습니다.
>
> `OBITUARY-CONTACT-005`는 같은 소유자가 같은 전화번호 또는 같은 회원을 다시 등록할 때 반환됩니다.
> 애플리케이션 검사와 별개로 `uk_obituary_contacts_owner_phone`,
> `uk_obituary_contacts_owner_target` 유니크 키가 동시 요청 경합까지 막습니다.
---

### KNOCK — 노크·방문 허가 (피드 > 문 두드리기)

> **위치** `domain/domain-rdb` · `umonaz.omnibus.knock.KnockErrorCode`

| 코드 | 상수명 | 메시지 | HTTP |
|---|---|---|---|
| `KNOCK-001` | `SELF_KNOCK` | 자기 자신에게는 노크할 수 없습니다. | 400 |
| `KNOCK-002` | `KNOCK_NOT_FOUND` | 노크 알림을 찾을 수 없습니다. | 404 |
| `KNOCK-003` | `KNOCK_EXPIRED` | 응답 가능 시간이 지난 노크입니다. | 410 |
| `KNOCK-004` | `ALREADY_GRANTED` | 이미 방문을 허가한 노크입니다. | 409 |
| `KNOCK-005` | `NOT_OWNED` | 본인의 노크 알림이 아닙니다. | 403 |
| `KNOCK-006` | `PAYMENT_ALREADY_USED` | 이미 사용된 결제 정보입니다. | 409 |

> 「오늘 무료 노크를 다 썼다」는 에러가 아닙니다. `POST /api/knocks` 가 200 과 함께
> `requiresPayment: true` 를 내려주고 `knockNotificationId` 를 비웁니다. 앱이 결제 화면으로 넘어가는
> 정상 흐름이라, 에러 처리 경로에서 결제를 띄우게 만들지 않습니다.
> (요청 문서의 「402 또는 422 로 통일」 항목에 대한 회신입니다. 두 코드 모두 쓰지 않습니다.)
>
> 노크할 대상이 없는 경우는 전용 코드 대신 `USER-003` 을 반환합니다.
> 사유가 다른 사용자 조회 API 와 같아 코드를 나눌 이유가 없습니다.
>
> `KNOCK-005` 는 허가와 삭제 양쪽에서 씁니다. 노크 알림은 노크한 사람과 문 주인 둘만 다룰 수 있고,
> 그 밖의 사용자는 어느 쪽 동작도 할 수 없어 사유가 하나입니다.
>
> `grantBy` 는 권한(`KNOCK-005`) → 만료(`KNOCK-003`) → 중복(`KNOCK-004`) 순으로 검사합니다.
> 권한을 먼저 보지 않으면 남의 알림 ID 를 넣어 본 사람에게 그 알림의 만료·허가 여부가 새어 나갑니다.
>
> 차단은 에러 코드를 두지 않습니다. 문 주인이 차단한 사람의 노크도 정상 응답을 받고,
> 해당 노크는 문 주인의 목록 조회 시점에 걸러집니다. 차단 사실을 노크한 쪽에 알리지 않기 위해서입니다.
>
> `KNOCK-006` 은 다른 사용자나 다른 대상에게 이미 쓴 `paymentId` 로 노크할 때 반환됩니다.
> 같은 사용자가 같은 대상에게 같은 `paymentId` 로 다시 요청하는 것은 재시도로 보고
> 먼저 만든 노크를 그대로 돌려줍니다(멱등). `uk_knocks_payment` 유니크 키가 동시 요청 경합까지 막습니다.
>
> **`paymentId` 는 「유료로 보낸다」는 신호와 멱등 키일 뿐, 결제 증거가 아닙니다.** 오픈 베타 동안
> 자격은 보상형 광고 시청 기록이 판정합니다(`AD-006` 계열). 다른 유료 기능과 달리 이 값이 남아 있는
> 것은, 이 엔드포인트가 무료·유료를 한 본문으로 받아 어느 쪽인지 가를 신호가 따로 필요하기
> 때문입니다. 비우면 무료 노크로 처리되고, 무료를 다 썼으면 `requiresPayment: true` 가 돌아옵니다.

---

### NOTIFICATION — 문 활동 알림함 (알림 페이지 > 활동 탭 > 포스트잇·낙서)

> **위치** `domain/domain-rdb` · `umonaz.omnibus.notification.NotificationErrorCode`

| 코드 | 상수명 | 메시지 | HTTP |
|---|---|---|---|
| `NOTIFICATION-001` | `DOOR_ACTIVITY_NOT_FOUND` | 알림을 찾을 수 없습니다. | 404 |

> 코드가 하나뿐입니다. 알림함은 **받는 사람만** 다루는 목록이라 「내 것이 아니다」와 「없다」를 가를
> 이유가 없고, 나누어 답하면 ID 를 바꿔 넣어 보는 것만으로 남의 알림이 존재하는지 알 수 있습니다.
> 조회 자체를 `(알림 ID, 받는 사람)` 으로 좁혀 두 경우가 같은 결과로 떨어지게 했습니다.
> 노크의 `KNOCK-005` 가 403 을 따로 두는 것은 노크 알림을 **양쪽**(노크한 사람·문 주인)이 다루기
> 때문이고, 여기는 다루는 쪽이 하나입니다.
>
> 알림 생성에는 에러 코드가 없습니다. 포스트잇·낙서 저장이 성공하면 같은 트랜잭션에서 알림이 남고,
> 저장이 실패하면 알림도 남지 않습니다.
>
> 내 문에 내가 남긴 포스트잇·낙서는 알림을 **만들지 않습니다**. 실패가 아니라 대상이 아닌 경우라
> 코드를 두지 않습니다.
>
> 차단은 에러 코드를 두지 않습니다. 이미 쌓인 알림은 **조회 시점에** `user_blocks` 를 보고 걸러집니다
> (`KNOCK` 목록 조회와 같은 판정). 일괄 읽음은 차단된 상대의 알림까지 읽음으로 바꿉니다 —
> 목록에서 이미 가려져 열어 볼 방법이 없는데 미읽음으로 남기면 차단을 푼 순간 오래된 뱃지가
> 되살아납니다.
>
> 이미 지운 알림을 다시 지워도 성공입니다(멱등). 처음 지운 시각을 유지합니다.

---

### NEWS — 소식 (알림 페이지 > 소식 탭)

> **위치** `domain/domain-rdb` · `umonaz.omnibus.news.NewsErrorCode`

| 코드 | 상수명 | 메시지 | HTTP |
|---|---|---|---|
| `NEWS-001` | `NEWS_NOT_FOUND` | 소식을 찾을 수 없습니다. | 404 |
| `NEWS-002` | `NEWS_INVALID_CONTENT` | 소식 내용이 올바르지 않습니다. | 400 |
| `NEWS-003` | `NEWS_INVALID_LINK` | 웹뷰로 열 수 없는 주소입니다. | 400 |

> `NEWS-001` 은 **아직 게시하지 않은 소식**에도 사용자 API 에서 그대로 나갑니다. 초안이 「있긴 있다」로
> 답하면 ID 를 훑는 것만으로 게시 전 공지의 존재가 새어 나갑니다. 조회 조건에 게시 여부를 붙여 두
> 경우가 같은 결과로 떨어지게 했습니다. 운영자 API(`/api/admin/news/*`)는 초안도 읽습니다.
>
> 읽음(`POST /api/news/{newsId}/read`)과 삭제(`DELETE /api/news/{newsId}/dismiss`)도 게시 여부를
> 확인합니다. 외래 키는 「없는 소식」만 막고 「아직 게시하지 않은 소식」은 통과시키는데, 초안에 읽음
> 기록이 붙으면 나중에 게시했을 때 그 사용자에게만 새 소식으로 뜨지 않습니다.
>
> `NEWS-002` 는 제목이 비었거나 100자를 넘을 때, `NATIVE` 인데 본문이 없을 때입니다.
> 검증은 요청 DTO 가 아니라 도메인(`News`)에 있습니다. 「`NATIVE` 면 본문, `WEBVIEW` 면 링크」는
> 조합 규칙이라 필드 단위 애노테이션으로는 절반밖에 적을 수 없고, 등록과 수정이 같은 규칙을 지나야
> 하는데 규칙이 두 벌이면 한쪽만 고쳐지는 순간 어긋납니다.
>
> `NEWS-003` 은 `WEBVIEW` 소식의 링크가 `http` · `https` 가 아니거나 호스트가 없을 때입니다.
> 앱은 이 값을 **그대로 웹뷰에 넘깁니다.** 열어 두면 `javascript:` 로 웹뷰 안에서 스크립트를 돌리거나
> `intent:` · `file:` 로 단말의 다른 화면과 로컬 파일을 여는 링크를 소식 한 건으로 배포할 수 있습니다.
> 막을 자리는 서버입니다 — 앱마다 웹뷰 설정이 다르고 이미 배포된 버전은 고칠 수 없습니다.
>
> 운영자 API 의 권한 실패는 에러 코드가 아니라 필터 체인의 403 입니다. `/api/admin/**` 전체를
> `SecurityConfig` 에서 `ADMIN` 권한으로 묶었습니다(꾸미기 카탈로그 쓰기와 같은 방식). 컨트롤러마다
> 애노테이션을 다는 방식이면 새 엔드포인트에 하나 빠뜨렸을 때 조용히 열립니다.

---

### PLACE — 빈소 위치 검색 (부고 작성 > 빈소 위치)

> **위치** `domain/domain-rdb` · `umonaz.omnibus.place.PlaceErrorCode`

| 코드 | 상수명 | 메시지 | HTTP |
|---|---|---|---|
| `PLACE-001` | `SEARCH_UNAVAILABLE` | 주소 검색에 실패했습니다. 잠시 후 다시 시도해 주세요. | 503 |
| `PLACE-002` | `SEARCH_RATE_LIMIT_EXCEEDED` | 주소 검색 요청이 너무 잦습니다. 잠시 후 다시 시도해 주세요. | 429 |

> 「검색 결과가 없다」는 에러가 아닙니다. `GET /api/places/search` 가 200 과 함께 빈 배열을
> 내려줍니다. 없는 것을 에러로 만들면 앱이 「그런 곳이 없다」와 「검색에 실패했다」를 같은 화면으로
> 그리게 됩니다.
>
> 검색어가 비었거나 공백뿐인 경우도 에러가 아닙니다. 검색창을 지우는 중인 상태이지 잘못된 요청이
> 아니므로 200 + 빈 배열입니다. 반대로 `query` 파라미터 자체가 없거나 80자를 넘으면 컨트롤러의
> Bean Validation 이 400 으로 막고, 전용 코드를 두지 않습니다.
>
> `PLACE-001` 은 카카오 로컬 API 를 부를 수 없었을 때입니다. 500 이 아닌 이유는 우리 서버의 결함이
> 아니라 밖의 사정이고 다시 부르면 될 수 있기 때문입니다. 500 을 받으면 앱은 서버 장애로 보고 재시도를
> 포기합니다. 카카오 4xx·5xx·타임아웃 중 무엇이었는지는 코드를 나누지 않습니다. 앱이 할 수 있는 일이
> 같고, 나누면 그 구분이 외부 응답을 그대로 비추는 통로가 됩니다.
>
> `PLACE-002` 는 사용자당 분당 60회 상한을 넘긴 경우입니다. 403 이 아니라 429 인 것은 권한이 없어서가
> 아니라 지금이 아니어서 막힌 것이기 때문입니다. 남은 횟수나 다시 부를 수 있는 시각은 응답에 싣지
> 않습니다. 상한을 정확히 알려 주면 그 선에 딱 맞춰 계속 긁는 것이 쉬워집니다.

---

### AD — 전단지(광고지)·보상형 광고

> **위치** `domain/domain-rdb` · `umonaz.omnibus.ad.exception.AdErrorCode`

| 코드 | 상수명 | 메시지 | HTTP |
|---|---|---|---|
| `AD-001` | `NOT_FOUND_DOOR_AD` | 해당 전단지를 찾을 수 없습니다. | 404 |
| `AD-002` | `DOOR_AD_ALREADY_DELETED` | 이미 삭제된 전단지입니다. | 409 |
| `AD-003` | `NO_SELECTABLE_AD_IMAGE` | 부착할 수 있는 전단지 이미지가 없습니다. | 500 |
| `AD-004` | `INVALID_DELETE_SOURCE` | 지원하지 않는 삭제 경로입니다. | 400 |
| ~~`AD-005`~~ | ~~`REWARD_TRANSACTION_REQUIRED`~~ | *(폐기 — `AD-006` 으로 통합)* | — |
| `AD-006` | `REWARD_TRANSACTION_NOT_FOUND` | 보상형 광고 시청 기록을 찾을 수 없습니다. | 404 |
| `AD-007` | `REWARD_TRANSACTION_NOT_OWNED` | 본인의 보상형 광고 시청 기록이 아닙니다. | 403 |
| `AD-008` | `REWARD_TRANSACTION_AD_MISMATCH` | 다른 전단지를 위한 보상형 광고 시청 기록입니다. | 403 |
| `AD-009` | `REWARD_TRANSACTION_ALREADY_USED` | 이미 사용된 보상형 광고 시청 기록입니다. | 409 |
| `AD-010` | `SSV_SIGNATURE_INVALID` | 보상형 광고 검증 서명이 올바르지 않습니다. | 403 |

> `AD-006` ~ `AD-010` 은 AdMob 서버 사이드 검증(SSV)이 붙으면서 생겼습니다.
> **Google 이 서명해 보낸 기록 하나당 유료 기능 한 번**입니다.
>
> **전단지 삭제만의 코드가 아닙니다.** 오픈 베타 동안 인앱 결제(PG) 자리를 광고 시청이 대신하면서,
> 아래 여섯 API 가 모두 같은 리워드 표를 쓰고 같은 코드로 답합니다. 무엇을 위한 리워드인지는 앱이
> 광고를 띄울 때 넣는 `custom_data.purchaseType` 이 가릅니다(`docs/ADMOB_SSV_SETUP.md` §3).
>
> | `purchaseType` | API | 리워드가 묶이는 대상 |
> |---|---|---|
> | `DOOR_AD_DELETE` | `DELETE /api/door/ads/{adId}` | 지울 전단지 |
> | `POSTIT_ATTACH` | `POST /api/postIt/purchase` | 문 주인 |
> | `POSTIT_OWNER_ONLY` | `POST /api/postIt/owner-only/purchase` | 없음 |
> | `KNOCK` | `POST /api/knocks` (유료 경로) | 노크할 문 주인 |
> | `DOODLE` | `POST /api/doodles/{doorId}` | 문 주인 |
> | `PAID_ERASER` | `POST /api/mydoor/eraser/use` (`source=rewarded`) | 없음 |
>
> 구매 API 들의 `paymentId` 는 **자격이 아니라 멱등 키**입니다. `mock_*` 같은 임의의 문자열만으로는
> `omnibus.ad.ssv.required` 가 켜진 환경에서 `AD-006` 입니다. 반대로 같은 `paymentId` 로 들어온
> 재시도는 **리워드를 태우지 않고** 앞선 결과를 그대로 돌려줍니다(`postIt-009` 는 그 값이 다른
> 사용자·다른 문의 것일 때만 납니다).
>
> **`AD-005` 는 폐기되었습니다.** 「`rewardTransactionId` 누락」이라는 뜻이었는데, AdMob 이
> `transaction_id` 를 서버 콜백으로만 보내고 클라이언트 SDK 에는 내려주지 않아 앱이 그 값을 실어
> 보낼 수 없다는 사실이 확인되었습니다. 이제 서버가 로그인 사용자와 기능·대상으로 리워드를 찾고,
> 쓸 것이 없으면 `AD-006` 입니다. **번호는 다시 쓰지 않습니다** — 같은 번호가 시기에 따라 다른 뜻이면
> 지난 로그를 읽을 수 없습니다.
>
> `AD-006` 은 위조뿐 아니라 **정상 흐름에서도** 나옵니다. Google 콜백
> (`GET /api/admob/rewarded/ssv`)이 앱의 요청보다 늦게 도착하면 그 사이가 이 상태입니다.
> 서버는 둘을 구분할 수 없으므로 같게 답하고, 앱이 잠시 뒤 같은 요청을 다시 보냅니다.
> 광고를 아예 보지 않은 요청, 그리고 서버 설정 `omnibus.ad.ssv.required` 가 켜진 채 리워드가 없는
> 경우도 같은 코드입니다. 기본값이 켜짐이라 설정을 주지 않은 환경은 리워드가 필수이고,
> local·dev 는 `OMNIBUS_AD_SSV_REQUIRED=false` 로 끕니다.
>
> `AD-007` · `AD-008` 은 리워드가 **사용자·기능·대상에 함께 묶이기** 때문입니다. 앱이 광고를 띄울 때
> `customData` 에 그 셋을 넣고 Google 이 그대로 돌려주므로, 요청이 가리키는 것과 다르면 이 리워드로는
> 열 수 없습니다. 확인하지 않으면 값이 싼 광고를 본 리워드로 비싼 기능을 열 수 있고, A 의 문 앞에서
> 본 광고로 B 에게 노크·낙서를 보낼 수 있습니다.
>
> `AD-008` 의 메시지는 「다른 전단지를 위한 …」 그대로지만, 뜻은 **「다른 기능이거나 다른 대상」**
> 입니다. 메시지를 바꾸지 않은 것은 그 문자열을 그대로 띄우는 앱 빌드가 남아 있고, 앱이 사용자에게
> 보여 줄 문구는 어느 쪽이든 「이 광고로는 할 수 없어요」 하나이기 때문입니다.
>
> **앱의 정상 흐름에서는 이 둘이 나오지 않습니다** — 서버가 찾는 단계에서 이미 같은 조건으로
> 걸러지기 때문입니다. 서버 점검이 `rewardTransactionId` 로 특정 리워드를 지목한 경우에만 남아 있는
> 코드입니다.
>
> 판정 순서는 서명(`AD-010`) → 본인(`AD-007`) → 기능·대상(`AD-008`) → 이미 사용(`AD-009`) 입니다.
> 본인 확인을 사용 여부보다 먼저 보는 것은, 남의 `transaction_id` 를 넣어 본 사람에게 그 리워드가 이미
> 쓰였는지 알려 주지 않기 위해서입니다(`KNOCK-005` 와 같은 이유).
>
> `AD-009` 는 같은 리워드를 두 번 쓰려 할 때입니다. 반대로 **뒤이은 작업이 실패하면 리워드도
> 소비되지 않으므로**(같은 트랜잭션) 그대로 다시 시도할 수 있습니다.
>
> `AD-010` 은 **삭제 시점에** 서명이 검증되지 않은 기록을 만났을 때입니다. SSV 콜백 자체는 서명
> 검증에 실패해도 `AD-010` 을 내지 않고 **기록 없이 200** 으로 답합니다. Google 은 200 만 성공으로
> 보고 그 외에는 같은 콜백을 다시 보내며, AdMob 콘솔의 URL 확인도 200 이어야 통과합니다. 응답 코드로
> 서명 성공 여부를 알려 주지 않는다는 점에서도 이쪽이 낫습니다. 실패한 콜백은 **저장하지 않습니다** —
> 이 엔드포인트는 인증이 없어 누구나 부를 수 있고, 실패한 것까지 남기면 아무나 기록을 무한히
> 불릴 수 있기 때문입니다. 그래서 그 `transaction_id` 로 기능을 열려고 하면 `AD-006` 입니다.
>
> **Google 공개키를 받아 오지 못해 검증 자체를 못 한 경우는 200 이 아니라 5xx** 입니다.
> 「서명이 틀렸다」와 「판정할 수 없었다」를 같게 다루면 네트워크가 잠깐 끊긴 사이에 들어온 정상
> 콜백이 위조로 기록되고, 4xx 로 답하면 Google 이 다시 보내지 않습니다.
