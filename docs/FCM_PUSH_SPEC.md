# FCM 시스템 푸시 명세

| 항목 | 내용 |
|---|---|
| 문서 번호 | OMNIBUS-SPEC-PUSH-001 |
| 버전 | v1.0 |
| 작성일 | 2026-09-18 |
| 상태 | ACTIVE |

앱이 백그라운드·종료 상태일 때 OS 알림 트레이로 사용자를 깨우는 FCM 레이어의 서버·앱 계약입니다.
payload 의 키와 `link` 경로는 **이미 배포된 앱이 그대로 읽는 값**이라, 바꾸지 않고 더하기만 합니다.

---

## 1. 역할 분리

| 레이어 | 역할 | 알림 설정(8종)의 영향 |
|---|---|---|
| Inbox API | 앱 안의 알림함 · 뱃지 · 읽음/삭제 | **받지 않음** — 레코드는 항상 생성 |
| FCM Push | OS 알림 트레이 + 탭 시 화면 이동 | 설정이 `false` 면 **푸시만** 건너뜀 |

두 판단을 한 곳에 두지 않습니다. 같이 두면 「푸시를 껐더니 앱 안의 알림함도 비었다」가 됩니다.

```
[업무 트랜잭션] 포스트잇·낙서 / 인연 요청·수락 / 전단지 삭제 / 소식 게시
     │
     ├─► Inbox 레코드 저장 (같은 트랜잭션, 설정 무관)
     │
     └─► PushRequestedEvent · FlyerDeletedEvent · NewsPublishedEvent 발행
              │ (커밋 뒤, 별도 스레드)
              ▼
         PushDispatcher ── 수신자 설정 확인 ── false → 건너뜀
              │
              ▼
         FcmClient (HTTP v1) ── UNREGISTERED 등 → 토큰 삭제
```

- **커밋 뒤에 보냅니다.** 롤백된 포스트잇의 알림이 잠금화면에 뜨지 않습니다.
- **별도 스레드에서 보냅니다.** FCM 이 느려도 포스트잇 저장 응답은 늦어지지 않습니다.
- **재시도하지 않습니다.** 알림의 원본은 알림함입니다. 푸시를 못 받아도 앱을 열면 알림함에 있습니다.

---

## 2. 기기 토큰 API

### `POST /api/devices/fcm-token` — 등록·갱신

```json
{ "token": "dGVzdC10b2tlbg:APA91bH...", "platform": "ANDROID" }
```

| 필드 | 규칙 |
|---|---|
| `token` | 필수, 1~512자, `[A-Za-z0-9_:-]` 만 |
| `platform` | 필수, `ANDROID` \| `IOS` |

**앱이 부르는 시점**

1. 로그인 직후 · 앱 기동 시 — `FirebaseMessaging.instance.getToken()`
2. `FirebaseMessaging.instance.onTokenRefresh` 콜백

같은 토큰을 다시 올리면 등록 시각만 갱신됩니다(멱등). **다른 계정에 묶여 있던 토큰이면 지금 로그인한
사용자에게 옮깁니다** — 한 기기에서 계정을 바꿔도 이전 계정의 알림이 오지 않습니다.

사용자당 토큰은 최대 **5개**이고, 넘으면 가장 오래 갱신되지 않은 토큰부터 지웁니다.

### `DELETE /api/devices/fcm-token` — 해제

```json
{ "token": "dGVzdC10b2tlbg:APA91bH..." }
```

로그아웃 직전에 부릅니다. 없거나 다른 사용자의 토큰이어도 **같은 성공 응답**입니다(재시도 안전).
토큰은 접근 로그에 남지 않도록 경로·쿼리가 아니라 본문으로 받습니다.

> 서버도 로그아웃(`POST /api/auth/logout`)·탈퇴 때 그 사용자의 토큰을 **전부** 지웁니다.
> 네트워크 문제로 해제 호출이 빠져도 로그아웃한 기기로 알림이 가지 않습니다.

---

## 3. 푸시 종류

| `type` | 설정 | 받는 사람 | `targetId` | `notificationId` | `link` |
|---|---|---|---|---|---|
| `NEW_POSTIT` | `newPostit` | 문 주인 | 포스트잇 ID | 문 활동 알림 ID | `/notifications/door-activities` |
| `NEW_DOODLE` | `newDoodle` | 문 주인 | 낙서 이미지(asset) ID | 문 활동 알림 ID | `/notifications/door-activities` |
| `INYEON_REQUEST` | `inyeonRequest` | 요청받은 사람 | relation ID | — | `/relations/received` |
| `INYEON_ACCEPTANCE` | `inyeonAcceptance` | 요청 보낸 사람 | relation ID | — | `/relations` |
| `FLYER_DELETED` | `flyerDeleted` | 문 주인 | doorAd ID | — | `/mydoor` |
| `NEWS` | `eventNoti` | 이벤트 알림을 켠 **전원** | news ID | — | `/notifications/news/{newsId}` |

- 본인이 본인 문에 남긴 포스트잇·낙서, 주인이 직접 지운 전단지는 알림함·푸시 모두 만들지 않습니다.
- **노크는 푸시하지 않습니다.** 알림 설정 8종에 노크 칸이 없어 끌 수 없는 푸시가 되기 때문입니다.
- `obiAppNoti`(부고 앱 푸시)는 부고 발송 기능이 생길 때 붙입니다. `obiSmsNoti` 는 SMS 라 FCM 과 무관합니다.

### 잠금화면 문구

누가 무엇을 남겼는지는 싣지 않습니다. 잠금화면은 기기를 든 사람 누구에게나 보입니다.

| `type` | title | body |
|---|---|---|
| `NEW_POSTIT` | 새 포스트잇 | 누군가 내 문에 포스트잇을 붙였어요 |
| `NEW_DOODLE` | 새 낙서 | 누군가 내 문에 낙서를 남겼어요 |
| `INYEON_REQUEST` | 인연 요청 | 새 인연 요청이 도착했어요 |
| `INYEON_ACCEPTANCE` | 인연 수락 | 보낸 인연 요청이 수락되었어요 |
| `FLYER_DELETED` | 전단지 사라짐 | 내 문에 붙어 있던 전단지가 사라졌어요 |
| `NEWS` | 새 소식 | (소식 제목) |

---

## 4. Payload

```json
{
  "message": {
    "token": "<기기 토큰>",
    "notification": { "title": "새 포스트잇", "body": "누군가 내 문에 포스트잇을 붙였어요" },
    "data": {
      "type": "NEW_POSTIT",
      "targetId": "550e8400-e29b-41d4-a716-446655440000",
      "notificationId": "6f1c2d3e-0000-4000-8000-000000000001",
      "link": "/notifications/door-activities"
    },
    "android": {
      "priority": "HIGH",
      "ttl": "86400s",
      "notification": { "channel_id": "omnibus_push" }
    },
    "apns": { "payload": { "aps": { "sound": "default" } } }
  }
}
```

| 키 | 설명 |
|---|---|
| `data.type` | 위 표의 종류. 앱이 화면을 고르는 기준 |
| `data.targetId` | 알림이 가리키는 대상 ID |
| `data.notificationId` | 알림함 레코드 ID. 알림함 레코드가 있는 종류에만 실림 |
| `data.link` | **스킴 없는 앱 내부 경로.** 서버가 고정 경로 + UUID 로만 만듦 |
| `android.ttl` | 기기가 꺼져 있으면 FCM 이 하루 동안 들고 있다가 버림 |

`link` 에는 사용자·운영자가 입력한 값이 섞이지 않습니다. 소식의 웹뷰 주소(`linkUrl`)도 싣지 않습니다 —
앱이 `GET /api/news/{newsId}` 로 받아 여는데, 그 값은 저장할 때 이미 http·https 로 검증되었습니다.

---

## 5. 앱 처리 가이드 (2차 `firebase_messaging` 연동용)

### 준비

| 플랫폼 | 할 일 |
|---|---|
| Android | 앱 기동 시 `omnibus_push` 알림 채널 생성(Android 8+). 없으면 FCM 기본 채널로 떨어져 사용자가 소리·진동을 따로 설정할 수 없음. Android 13+ 는 `POST_NOTIFICATIONS` 런타임 권한 요청 |
| iOS | Firebase 콘솔에 APNs 인증 키(.p8) 등록, `requestPermission()` 호출 |

### 수신 상태별 동작

| 상태 | OS 트레이 | 앱이 할 일 |
|---|---|---|
| 포그라운드 | 뜨지 않음 (`onMessage`) | 뱃지(unread-count) 갱신. 필요하면 인앱 배너 |
| 백그라운드 | 뜸 | 탭 → `onMessageOpenedApp` → `data.link` 로 이동 |
| 종료 | 뜸 | 탭 → `getInitialMessage()` → `data.link` 로 이동 |

### 탭했을 때

| `type` | 이동 | 이어서 부를 API |
|---|---|---|
| `NEW_POSTIT` · `NEW_DOODLE` | 알림 페이지 > 활동 탭 > 포스트잇·낙서 | `GET /api/door-activities/received`, 세그먼트 진입 시 `POST /read-all` |
| `INYEON_REQUEST` | 받은 인연 요청 목록 | 받은 요청 목록 API |
| `INYEON_ACCEPTANCE` | 인연 목록 | 인연 목록 API |
| `FLYER_DELETED` | MY DOOR | — |
| `NEWS` | 소식 상세 | `GET /api/news/{newsId}` → `POST /api/news/{newsId}/read` |

**대상이 이미 없을 수 있습니다.** 포스트잇 완전 삭제, 낙서 교체, 소식 게시 내림, 인연 해제가 푸시보다 먼저 일어날
수 있습니다. 상세가 404 면 실패를 허용하고 목록 화면으로 대체해 주세요.

---

## 6. 발송 규칙

| 규칙 | 내용 |
|---|---|
| 설정 판단 시점 | **발송 시점**. 커밋과 발송 사이에 설정을 꺼도 따라감 |
| 설정이 통째로 NULL 인 예전 사용자 | 보내지 않음 (켠 적이 없음) |
| 차단 | 받는 사람이 **알림을 일으킨 사람을 차단했으면** 보내지 않음(포스트잇·낙서 작성자, 인연 요청·수락자, 전단지를 지운 사람). 발송 시점에 확인하므로 알림 뒤에 건 차단도 따라감. 알림함 규칙은 그대로 |
| 소식 야간 전송 | 21:00~08:00(KST)에 게시하면 **푸시 생략, 알림함만**. `eventNoti` 는 마케팅 수신 동의로 채워지는 값이라 광고성 정보로 보고, 정보통신망법 제50조의 야간 전송 제한을 따름 |
| 소식 재게시 | 이미 게시된 소식을 다시 게시해도 푸시 없음. 내렸다가 다시 올리면 새 게시로 보고 한 번 더 보냄 |
| 재시도 | 없음 |
| 토큰 삭제 | FCM 이 `UNREGISTERED` · `INVALID_ARGUMENT` · `SENDER_ID_MISMATCH` 로 답한 토큰만. 할당량·일시 장애·APNs 인증 문제는 토큰을 남김 |

---

## 7. 서버 설정

`application.yml`(배포 시 `APPLICATION_YML` 시크릿으로 주입)에 한 값만 더합니다.

```yaml
omnibus:
  fcm:
    # Firebase 서비스 계정 JSON 을 base64 로 인코딩한 값. 비우면 푸시를 보내지 않는다(WARN 로그).
    credentials: ewogICJ0eXBlIjogInNlcnZpY2VfYWNjb3VudCIsIC4uLgp9
    # 아래는 기본값이 있어 보통 적지 않는다.
    # base-url: https://fcm.googleapis.com
    # connect-timeout: 2s
    # read-timeout: 5s
```

| 환경 | Firebase 프로젝트 |
|---|---|
| dev | `aunai-dev` |
| prod | `aunai-prod` |

프로젝트 ID 는 JSON 안에 있어 따로 적지 않습니다. dev 빌드 앱의 토큰이 prod 서버에 올라오면 FCM 이
`SENDER_ID_MISMATCH` 로 답하고, 서버가 그 토큰을 지웁니다.

### 키 발급·인코딩

1. Firebase 콘솔 > 프로젝트 설정 > 서비스 계정 > **새 비공개 키 생성** (JSON)
2. base64 로 한 줄 인코딩

```bash
# macOS / Linux
base64 -w0 aunai-prod-firebase-adminsdk.json      # macOS 는 base64 -i <파일>
```

```powershell
# Windows
[Convert]::ToBase64String([IO.File]::ReadAllBytes("aunai-prod-firebase-adminsdk.json"))
```

3. 결과를 `omnibus.fcm.credentials` 에 넣고 `APPLICATION_YML` 시크릿을 갱신
4. **원본 JSON 은 저장소에 커밋하지 않습니다.** 이 키로 우리 앱 사용자 전원에게 푸시를 보낼 수 있습니다.

값이 있는데 읽을 수 없으면 **서버가 기동을 멈춥니다.** 잘못 넣은 키로 서버가 뜨면 푸시만 조용히 끊겨 아무도 모르기
때문입니다. 오류 메시지에는 키 내용을 싣지 않습니다.

---

## 8. 보안

| 위협 | 대응 |
|---|---|
| 남의 토큰 해제(IDOR) | 로그인 사용자로 좁혀 지움. 없음·남의 것 모두 같은 응답 |
| 계정 전환 기기로 이전 계정 알림 | 토큰 하나에 행 하나, 등록 시 소유자 이전. 로그아웃·탈퇴 시 전부 삭제 |
| 서비스 계정 키 노출 | 로그·예외 메시지·`FcmProperties.toString()` 에서 가림 |
| 토큰 로그 노출 | 앞 8자만 기록 |
| 잠금화면 개인정보 | 이름·내용을 싣지 않음. `data` 에는 ID 만 |
| 딥링크 주입 | `link` 는 서버 고정 템플릿 + UUID. 웹뷰 주소 미포함 |
| 토큰 대량 등록 | 사용자당 5개, 토큰 형식·길이 검증 |
| 차단한 상대가 잠금화면을 울림 | 받는 사람이 차단한 행위자의 알림은 푸시하지 않음. 인연 요청 경로가 차단을 보지 않아 특히 필요 |
| 대소문자만 다른 토큰 충돌 | `token` 컬럼 `ascii_bin` |

---

## 9. 범위 밖

| 항목 | 붙일 때 |
|---|---|
| 노크 푸시 | 알림 설정에 노크 토글이 생길 때 |
| 차단한 상대의 인연 요청 자체를 막기 | 인연 요청 API 가 차단을 보지 않아 받은 요청 목록에도 뜬다(기존 동작). 응답 코드를 정하는 정책 결정이 필요 |
| 부고 앱 푸시(`obiAppNoti`) | 부고 발송 기능이 생길 때 |
| iOS 앱 아이콘 뱃지 숫자 | 알림함 미읽음 합계를 payload 에 싣기로 할 때 |
| 오래된 토큰 정리 배치 | `last_registered_at` 기준(FCM 은 270일 미사용 토큰을 만료) 운영 데이터가 쌓였을 때 |
| 병렬 발송 · FCM 토픽 | 소식 수신자가 수만 명을 넘어 순차 발송이 느려질 때 |
