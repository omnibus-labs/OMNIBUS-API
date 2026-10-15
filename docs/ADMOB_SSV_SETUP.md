# AdMob 보상형 광고 SSV 연동 안내

유료 기능은 보상형 광고를 끝까지 본 사람만 쓸 수 있습니다. 「봤다」는 사실은 앱이 아니라
**Google 이 서명해 보내는 서버 사이드 검증(SSV) 콜백**으로 확인합니다.

오픈 베타 동안 인앱 결제(PG) 자리를 광고 시청이 대신합니다. 전단지 삭제가 먼저 이 방식이었고,
나머지 다섯 기능이 같은 콜백 URL 과 같은 소비 규칙을 씁니다. 무엇을 위한 리워드인지는
`custom_data` 의 `purchaseType` 이 가릅니다.

| purchaseType | 기능 | API | 리워드가 묶이는 대상 |
|---|---|---|---|
| `DOOR_AD_DELETE` | 전단지 삭제 | `DELETE /api/door/ads/{id}` | `doorAdId` (지울 전단지) |
| `POSTIT_ATTACH` | 포스트잇 「추가 작성 1회」 | `POST /api/postIt/purchase` | `targetUserId` (문 주인) |
| `POSTIT_OWNER_ONLY` | 포스트잇 「문 주인에게만 공개」 | `POST /api/postIt/owner-only/purchase` | 없음 |
| `KNOCK` | 추가 노크 | `POST /api/knocks` | `targetUserId` (노크할 문 주인) |
| `DOODLE` | 피드 낙서 | `POST /api/doodles/{doorId}` | `targetUserId` (문 주인) |
| `PAID_ERASER` | MY DOOR 유료 지우개 | `POST /api/mydoor/eraser/use` (`source=rewarded`) | 없음 |

이 문서는 AdMob 콘솔에 등록할 값과, 앱이 맞춰야 하는 계약을 한곳에 모읍니다.

---

## 1. AdMob 콘솔에 등록할 SSV callback URL

보상형(Rewarded) ad unit 마다 **SSV 를 켜고** 아래 URL 을 등록합니다.
쿼리 파라미터는 Google 이 붙이므로 URL 에는 경로만 넣습니다.
**기능 6종 × 플랫폼 2종 = 12개 unit 전부 같은 URL 을 씁니다.** 어느 기능의 리워드인지는 URL 이 아니라
`custom_data` 가 가르므로, unit 마다 다른 경로를 만들 필요가 없습니다.

| 환경 | URL |
|---|---|
| 운영(prod) | `https://{운영 API base URL}/api/admob/rewarded/ssv` |
| 스테이징 | `https://{스테이징 API base URL}/api/admob/rewarded/ssv` |

> base URL 은 배포 환경마다 다르므로 이 저장소에 적지 않습니다. 배포 담당자가 실제 도메인을 채워
> AdMob 계정 주인에게 전달합니다. **경로(`/api/admob/rewarded/ssv`)는 환경과 무관하게 같습니다.**

### 네트워크 요구사항

- **Google 서버가 우리 서버를 직접 호출합니다.** 게이트웨이·WAF 가 앞에 있다면 이 경로에 대한
  외부 GET 요청이 막히지 않아야 합니다.
- 이 경로만 **로그인 토큰 없이** 열려 있습니다(`SecurityConfig` 의 `ADMOB_SSV`).
  인증은 요청에 실린 서명이 대신합니다.
- Google 은 고정 IP 대역을 보장하지 않으므로 IP 허용 목록으로 좁히지 않습니다.
  대신 서명 검증을 통과하지 못한 요청은 **아무것도 저장하지 않습니다.** 응답은 200 입니다 —
  Google 은 200 만 성공으로 보고, AdMob 콘솔의 **URL 확인**도 200 이 아니면 통과하지 않습니다
  (403 으로 답하던 때 콘솔에 「HTTP 응답 코드 403」이 떴습니다).
- **서명은 「Google 이 보냈다」만 증명합니다.** 누구든 자기 AdMob 앱의 SSV URL 에 이 주소를 넣으면 서명까지 맞는
  콜백이 옵니다. 그래서 콜백의 `ad_unit` 이 우리 unit 인지 `omnibus.admob.ssv.allowed-ad-units` 로 한 번 더 봅니다
  (4절). 목록에 없는 unit 의 콜백도 응답은 200 이고 저장하지 않습니다.
- 서버가 Google 공개키를 받아 와야 하므로 **아웃바운드로 `https://www.gstatic.com` 접근**이 필요합니다
  (`/admob/reward/verifier-keys.json`). 키는 기본 6시간 캐시하며, 모르는 `key_id` 가 오면 최소 5분
  간격으로만 다시 받아 옵니다.

---

## 2. AdMob 계정 주인에게 받아야 하는 것

서버 구현에는 **아무 값도 필요하지 않습니다.** SSV 는 Google 이 서명한 것을 우리가 검증하는
방향이라 우리가 들고 있어야 할 비밀 키가 없습니다. 아래는 앱·QA 쪽에서 필요한 값입니다.

| 항목 | 필요한 곳 |
|---|---|
| AdMob 앱 ID (Android / iOS) | 앱 |
| 보상형 ad unit ID (Android / iOS, 운영) | 앱 |
| 테스트 ad unit ID | 앱·QA |
| SSV 를 켠 ad unit 목록 | 확인용 |
| 앱 패키지/번들 ID 와 콘솔 등록 일치 여부 | 확인용 |

리포트용 OAuth·API 키, 스토어 키는 이 연동에 쓰이지 않습니다.

---

## 3. 앱 ↔ 서버 계약

### 광고를 load 할 때

```dart
ServerSideVerificationOptions(
  userId: '<로그인 사용자 UUID>',      // JWT sub 와 같은 값
  customData: '<아래 표의 JSON>',      // 기능마다 다르다
)
```

- `userId` 는 그 리워드를 **누가** 받는지, `customData` 는 **무엇을 사려는지**와 **누구/무엇에게 쓸
  것인지**를 정합니다. 리워드는 이 값들에 함께 묶이며, 서버는 기능 API 가 불렸을 때 이 값들로
  아직 쓰지 않은 리워드를 찾아 1건 소비합니다.
- **두 값을 넣지 않으면 콜백은 기록되지만 그 리워드로는 아무것도 열 수 없습니다.** 서버가 찾지
  못해 `AD-006` 이 됩니다. 이 연동에서 앱이 반드시 지켜야 하는 유일한 계약입니다.

#### purchaseType 별 `customData`

| 기능 | `customData` |
|---|---|
| 전단지 삭제 | `{"purchaseType":"DOOR_AD_DELETE","doorAdId":"<전단지 uuid>","deleteSource":"MY_DOOR"}` |
| 포스트잇 추가 작성 | `{"purchaseType":"POSTIT_ATTACH","targetUserId":"<문 주인 uuid>"}` |
| 문 주인에게만 공개 | `{"purchaseType":"POSTIT_OWNER_ONLY"}` |
| 추가 노크 | `{"purchaseType":"KNOCK","targetUserId":"<노크할 문 주인 uuid>"}` |
| 피드 낙서 | `{"purchaseType":"DOODLE","targetUserId":"<문 주인 uuid>"}` |
| 유료 지우개 | `{"purchaseType":"PAID_ERASER"}` |

- `deleteSource` 는 `MY_DOOR` 또는 `FEED` 이며 통계용입니다. 삭제 요청의 값과 달라도 막지 않습니다.
- **「문 주인에게만 공개」와 유료 지우개는 `targetUserId` 를 넣지 않습니다.** 앞엣것은 어느 문에
  쓸지 살 때 정해지지 않는 글로벌 권한이고(구매 API 가 대상을 받지 않습니다), 뒤엣것은 대상이
  언제나 본인의 MY DOOR 입니다. 없는 값을 계약에 넣으면 앱이 채울 수 없는 칸이 하나 생기고,
  그 칸이 비면 리워드가 통째로 죽습니다.
- **`purchaseType` 을 빼고 `doorAdId` 만 보내면 전단지 삭제로 읽습니다.** 그 형태만 보내는 예전 앱
  빌드가 남아 있어 전환 기간 동안 그대로 동작합니다. 반대로 **서버가 모르는 이름**을 보내면 그
  리워드는 어느 기능에서도 쓰이지 않습니다 — 전단지로 떨어뜨리면 다른 기능의 리워드가 전단지
  삭제에 쓰이기 때문입니다.
- 리워드는 **그 기능, 그 대상**에만 씁니다. 전단지 광고를 본 리워드로 노크를 보낼 수 없고, A 의 문
  앞에서 본 광고로 B 에게 낙서할 수 없습니다(`AD-008`).

### 광고 dismiss 이후

**앱은 `transaction_id` 를 보내지 않습니다.** AdMob 은 그 값을 서버 SSV 콜백의 쿼리 파라미터로만
보내며 클라이언트 SDK 에는 내려주지 않습니다 — Flutter 의 `onUserEarnedReward` 가 주는 것은
`RewardItem`(수량·종류)뿐입니다. 그래서 서버가 **로그인 사용자와 `custom_data` 의 값**으로 쓸 수 있는
리워드를 찾아 소비합니다.

기능별로 부르는 API 는 바뀌지 않았고, **요청 본문에 광고와 관련된 값을 새로 넣을 것도 없습니다.**

```http
DELETE /api/door/ads/{doorAdId}          { "deleteSource": "MY_DOOR" }
POST   /api/postIt/purchase              { "targetUserId": "…", "productType": "EXTRA_ATTACH" }
POST   /api/postIt/owner-only/purchase   { }
POST   /api/knocks                       { "targetUserId": "…", "paymentId": "<멱등 키>" }
POST   /api/doodles/{doorId}             (multipart: doodleImage)
POST   /api/mydoor/eraser/use            { "source": "rewarded" }
```

#### `paymentId` 는 더 이상 자격이 아닙니다

구매 API 들의 `paymentId` 는 남아 있지만 **재시도를 가려내는 멱등 키**일 뿐입니다. `mock_...` 같은
임의의 문자열만으로는 `omnibus.ad.ssv.required` 가 켜진 환경에서 아무것도 열리지 않습니다(`AD-006`).

| API | `paymentId` |
|---|---|
| `POST /api/postIt/purchase` | 선택. 없으면 소비한 리워드의 `transaction_id` 가 멱등 키가 된다 |
| `POST /api/postIt/owner-only/purchase` | 선택. 위와 같다 |
| `POST /api/knocks` | **유료 노크면 보낸다.** 무료·유료를 한 본문으로 받는 엔드포인트라 「유료로 보낸다」는 신호가 따로 필요하다. 비우면 무료 노크로 처리되고, 무료를 다 썼으면 `requiresPayment: true` 가 돌아온다 |

> 멱등 확인은 **리워드 소비보다 앞**입니다. 응답을 받지 못한 앱이 같은 `paymentId` 로 재시도하면
> 리워드를 태우지 않고 앞선 결과를 그대로 돌려줍니다. 그래서 앱은 한 번의 광고 시청에 대해
> **같은 `paymentId` 를 계속 재사용**해야 합니다 — 재시도마다 새 값을 만들면 리워드가 없어 `AD-006` 이
> 나고 사용자가 광고를 다시 보게 됩니다.

#### 유료 지우개와 무료 잔량

`POST /api/mydoor/eraser/use` 의 `source=rewarded` 는 **무료 잔량(`eraserCount`)을 건드리지 않습니다.**
응답의 값은 언제나 남은 무료이고, 앱은 그 값이 0 이면 다음 지우개부터 광고를 띄웁니다.
광고로 받은 1회를 따로 쌓아 두지도 않습니다 — 리워드 자체가 이미 한 번 쓸 권리입니다.

#### 피드 낙서는 요청이 아니라 문이 유료를 가릅니다

`POST /api/doodles/{doorId}` 는 남의 문에 그릴 때만 리워드를 씁니다. MY DOOR 낙서
(`POST /api/mydoor/doodles`)와 주인이 없는 문은 무료입니다. 앱이 유료 여부를 실어 보내는 값은
없습니다 — 문 주인이 누구인지는 서버만 알기 때문입니다.

### 콜백이 늦게 도착하는 경우

Google 콜백이 앱의 요청보다 늦을 수 있습니다. 그때는 서버가 아직 찾을 리워드가 없어
`AD-006`(404) 이 돌아옵니다. **여섯 기능 모두 같습니다.**

- **앱은 짧은 간격으로 몇 번 재시도**하면 됩니다(**1초 간격 3회**, 전단지 삭제와 같은 규칙).
  요청 본문이 그대로라 재시도에 준비할 것이 없습니다.
- 재시도해도 안 되면 사용자에게 「잠시 후 다시 시도해 주세요」로 안내합니다. 리워드는 소비되지
  않았으므로 그대로 다시 시도할 수 있습니다.
- 작업이 다른 이유로 실패해도(`AD-002`, `postIt-009` 등) 리워드는 소비되지 않습니다.
  같은 트랜잭션에서 처리합니다.
- 광고를 아예 보지 않고 부른 경우도 같은 `AD-006` 입니다. 둘을 나눠 알려 주면 리워드가
  존재하는지를 밖에서 떠볼 수 있어 구분하지 않습니다.

## 4. 서버 설정

| 키 | 기본값 | 설명 |
|---|---|---|
| `omnibus.ad.ssv.required` | `true` | 유료 기능 6종에 리워드를 요구할지. 끄면 쓸 리워드가 없어도 진행된다 |
| `omnibus.admob.ssv.allowed-ad-units` | (비어 있음) | 리워드로 받을 보상형 ad unit 목록(쉼표 구분). 콘솔의 `ca-app-pub-…/1234567890` 이나 숫자 `1234567890` 모두 됩니다. 비어 있으면 모든 unit 을 받고 기동 시 WARN 을 남깁니다 |
| `omnibus.admob.ssv.base-url` | `https://www.gstatic.com` | 공개키 호스트 |
| `omnibus.admob.ssv.verifier-keys-path` | `/admob/reward/verifier-keys.json` | 공개키 경로 |
| `omnibus.admob.ssv.key-cache-ttl` | `6h` | 공개키 캐시 수명 |
| `omnibus.admob.ssv.connect-timeout` | `2s` | 공개키 조회 연결 타임아웃 |
| `omnibus.admob.ssv.read-timeout` | `3s` | 공개키 조회 응답 타임아웃 |

**기본값이 「검증 켜짐」입니다.** 이 저장소는 `application.yml` 을 통째로 버전 관리에서 빼 두어
(`.gitignore`) 어느 환경이 열려 있는지 코드만 봐서는 알 수 없습니다. 기본값이 닫힘이면 설정을
빠뜨린 환경이 조용히 열리는 일이 없습니다.

| 환경 | 권장 |
|---|---|
| local / dev | `OMNIBUS_AD_SSV_REQUIRED=false` — AdMob 없이 개발할 수 있게 |
| staging | `OMNIBUS_AD_SSV_REQUIRED=false` + Google 테스트 ad unit — 테스트 광고는 쓸 수 있는 SSV 리워드를 남기지 않으므로 끄지 않으면 유료 기능이 모두 `AD-006` 입니다 |
| prod | 기본값(켬) + 운영 ad unit + `OMNIBUS_ADMOB_SSV_ALLOWED_AD_UNITS` 에 운영 unit 12개 |

> **허용 목록은 운영 unit 12개를 모두 넣습니다.** 하나라도 빠지면 그 기능·플랫폼의 콜백이 버려져 사용자가 본 광고가
> 리워드가 되지 않습니다(`AD-006`). 콘솔에서 unit 을 새로 만들면 이 목록부터 고칩니다.

> 끈 환경에서도 **쓸 수 있는 리워드가 있으면 그대로 소비합니다.** 스테이징이 실제 흐름을 확인할 수
> 있어야 하고, 「끄면 아무것도 안 본다」로 두면 그 확인이 운영 첫 배포로 미뤄집니다.

**기능별로 나누지 않고 전역 플래그 하나로 둡니다.** 기능마다 켜고 끌 수 있게 하면 운영에서 한 칸만
열린 채 남을 자리가 여섯 개 생깁니다. 어느 기능이 먼저 나가는지는 AdMob 콘솔의 ad unit 등록이 이미
가르고, 등록되지 않은 기능은 콜백 자체가 오지 않아 `AD-006` 으로 닫힙니다.

> 끈 환경에서 구매 API 에 `paymentId` 도 리워드도 없으면 `AD-006` 입니다. 멱등 키가 없는 적립은
> 재시도가 크레딧을 두 번 만들기 때문입니다. local·dev 의 앱은 지금도 `paymentId` 를 보냅니다.

---

### iOS TestFlight 오픈 베타

App Store 정식 출시 전까지 iOS TestFlight 빌드는 Google 공식 테스트 보상형 unit
(`ca-app-pub-3940256099942544/1712485313`)을 씁니다. 테스트 광고로는 이 서버에 쓸 수 있는 SSV 리워드가 남지 않습니다.

| 환경 | 결과 | 용도 |
|---|---|---|
| prod + iOS TestFlight | 광고는 끝까지 재생되지만 유료 API 6종은 **언제나 `AD-006`** 입니다. 재시도해도 바뀌지 않습니다 | 광고 UX 확인만. QA 체크리스트의 known issue |
| staging(`OMNIBUS_AD_SSV_REQUIRED=false`) + iOS TestFlight | 유료 API 6종이 리워드 없이 진행됩니다. 구매 API 는 `paymentId` 가 멱등 키라 꼭 보냅니다 | 유료 기능 E2E |
| prod + Android Play 베타 | 지금과 같은 SSV 흐름 | 유료 기능 E2E |

- **prod 에서 iOS TestFlight 만 SSV 를 풀어 주는 길은 두지 않습니다.** `omnibus.ad.ssv.required` 는 전역 플래그라
  끄는 순간 모든 사용자의 유료 기능이 무료가 되고, 플랫폼 헤더나 빌드 번호는 앱 밖에서 얼마든지 꾸밀 수 있습니다.
  공개 베타 바이너리에 넣는 서명 키도 꺼낼 수 있어 같은 결과입니다.
- **App Store 정식 출시**: 앱이 `iosOpenBetaUsesGoogleTestRewardedAds = false` 로 iOS 운영 unit 과 SSV 옵션을 되돌리면
  서버는 손댈 것이 없습니다. iOS 운영 unit 6개가 허용 목록에 있는지만 확인합니다.

---

## 5. 배포 순서

1. **서버 배포** — SSV 콜백 엔드포인트가 살아 있어야 AdMob 콘솔이 URL 을 받습니다.
   이때 구버전 앱은 SSV 옵션을 넣지 않아 서버가 쓸 리워드를 찾지 못하므로, 앱 배포 전까지는
   `OMNIBUS_AD_SSV_REQUIRED=false` 로 두어야 기존 앱의 전단지 삭제와 목업 구매가 막히지 않습니다.
2. **AdMob 콘솔 등록** — 보상형 ad unit 에 SSV 를 켜고 위 URL 을 넣습니다.
3. **콜백 수신 확인** — 테스트 광고를 한 번 보고 `rewarded_ad_verification` 에 행이 쌓이는지,
   `signature_verified` 가 `true` 인지 봅니다.
4. **앱 배포** — `ServerSideVerificationOptions` 에 `userId` 와 기능별 `customData` 를 넣은 빌드를
   올립니다. 요청 본문은 바뀌지 않습니다.
5. **검증 켜기** — 앱 배포가 충분히 퍼진 뒤 `OMNIBUS_AD_SSV_REQUIRED` 를 지웁니다(기본값 = 켬).
6. **허용 ad unit 채우기** — `OMNIBUS_ADMOB_SSV_ALLOWED_AD_UNITS` 에 운영 unit 12개를 넣고, 기동 로그에
   `allowed-ad-units 가 비어 있어` WARN 이 사라졌는지 봅니다.

> 5번을 앱 배포보다 먼저 하면 구버전 앱 사용자의 전단지 삭제와 목업 구매가 `AD-006` 으로 전부 막힙니다.
> 반대로 5번을 끝내기 전까지는 `mock_*` 문자열만으로 크레딧·노크가 만들어집니다.

---

## 6. 확인 방법

```sql
-- 최근 콜백
SELECT transaction_id, ad_unit_id, purchase_type, login_user_id,
       door_ad_id, target_user_id,
       signature_verified, consumed_at, consumed_door_ad_id, CREATED_AT
FROM rewarded_ad_verification
ORDER BY CREATED_AT DESC
LIMIT 20;

-- 이 사용자가 아직 안 쓴 리워드 (기능별)
SELECT purchase_type, COUNT(*)
FROM rewarded_ad_verification
WHERE login_user_id = ? AND consumed_at IS NULL AND signature_verified = 1
GROUP BY purchase_type;

-- 이 전단지를 지운 리워드
SELECT * FROM rewarded_ad_verification WHERE consumed_door_ad_id = ?;
```

- `login_user_id` 가 비어 있으면 앱이 `userId` 를 넣지 않았거나 없는 사용자입니다.
  그 리워드로는 삭제할 수 없습니다. 서버 로그에 `[AdMobSsv]` WARN 이 함께 남습니다.
- `purchase_type` 이 비어 있으면 `customData` 가 없거나, JSON 이 깨졌거나, 서버가 모르는
  `purchaseType` 이름이 온 경우입니다. 그 리워드는 **어느 기능에서도** 쓸 수 없습니다.
- `purchase_type` 은 맞는데 `door_ad_id` / `target_user_id` 가 비어 있으면 그 기능이 요구하는 대상을
  앱이 넣지 않은 경우입니다. 같은 결과입니다(`AD-006`).
- 서명 검증에 실패한 콜백은 **행이 남지 않고 응답도 200 입니다.** 서버 로그의
  `[AdMobSsv] 서명 검증을 통과하지 못한 콜백을 버립니다` WARN 으로만 확인합니다.
  실제 광고 콜백에서 이 로그가 보이면 위조가 아니라 검증 로직이나 프록시가 쿼리 문자열을 바꾼 것일 수
  있으니 바로 살펴봅니다.

---

## 7. 콜백이 서명 검증에서 버려질 때

SSV 콜백은 서명 검증에 실패해도 **200** 으로 답하므로(1절), 응답 코드로는 실패를 알 수 없습니다.
콜백을 받았는데 `rewarded_ad_verification` 에 행이 없다면 서버 로그의 `[AdMobSsv]` WARN 을 봅니다.
`서명 검증을 통과하지 못한 콜백을 버립니다` 바로 앞에 남는 로그가 이유를 가리고, 서명은 맞는데 버려졌다면 `허용하지 않은 ad unit` 로그가 남습니다.

| 로그 | 뜻 | 조치 |
|---|---|---|
| `서명 검증에 실패했습니다` | 서명 대상 문자열이 Google 이 서명한 것과 다름 | 아래 「서명 대상 규칙」, 프록시가 쿼리를 바꾸는지 확인 |
| `허용하지 않은 ad unit 의 콜백을 버립니다. adUnit=…` | 서명은 맞지만 허용 목록에 없는 unit | 우리 unit 이면 목록에 추가, 아니면 다른 AdMob 앱이 우리 URL 을 등록한 것 |
| `알 수 없는 key_id 입니다. keyId=…` | 운영 공개키 목록(`verifier-keys.json`)에 없는 키 | 로그의 keyId 가 `https://www.gstatic.com/admob/reward/verifier-keys-test.json` 에 있으면 테스트 키로 서명된 요청이다 |
| `쿼리 문자열을 URI 로 읽지 못했습니다` | 퍼센트 인코딩이 깨진 요청 | Google 이 보낸 요청이 아니다 |

### 서명 대상 규칙

Google 은 **퍼센트 디코딩한** 쿼리 문자열의 `&signature=` 앞까지에 서명합니다(Tink `RewardedAdsVerifier` 가
`URI#getQuery()` 로 읽는 규칙). URL 에 실린 인코딩된 문자열 그대로 검증하면, 인코딩될 글자가 하나라도 있는
콜백 — 앱의 JSON `custom_data`, 한글 리워드 이름 — 은 모두 서명 실패로 버려집니다. 인코딩된 원본으로 검증하던
서버가 이 상태였고, 응답이 403 이던 때 AdMob 콘솔 URL 확인이 막힌 원인도 같습니다.
