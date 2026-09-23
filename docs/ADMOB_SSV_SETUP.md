# AdMob 보상형 광고 SSV 연동 안내

전단지(광고지) 삭제는 보상형 광고를 끝까지 본 사람만 할 수 있습니다. 「봤다」는 사실은 앱이 아니라
**Google 이 서명해 보내는 서버 사이드 검증(SSV) 콜백**으로 확인합니다.

이 문서는 AdMob 콘솔에 등록할 값과, 앱이 맞춰야 하는 계약을 한곳에 모읍니다.

---

## 1. AdMob 콘솔에 등록할 SSV callback URL

보상형(Rewarded) ad unit 마다 **SSV 를 켜고** 아래 URL 을 등록합니다.
쿼리 파라미터는 Google 이 붙이므로 URL 에는 경로만 넣습니다.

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
  userId: '<로그인 사용자 UUID>',                                   // JWT sub 와 같은 값
  customData: '{"doorAdId":"<전단지 uuid>","deleteSource":"MY_DOOR"}',
)
```

- `userId` 는 그 리워드를 **누가** 받는지, `customData.doorAdId` 는 **어느 전단지**를 지울 권리인지를
  정합니다. 리워드는 이 둘에 함께 묶이며, 서버는 삭제 요청이 왔을 때 이 둘로 리워드를 찾습니다.
- `deleteSource` 는 `MY_DOOR` 또는 `FEED` 이며 통계용입니다. 삭제 요청의 값과 달라도 막지 않습니다.
- **두 값을 넣지 않으면 콜백은 기록되지만 그 리워드로는 전단지를 지울 수 없습니다.** 서버가 찾지
  못해 `AD-006` 이 됩니다. 이 연동에서 앱이 반드시 지켜야 하는 유일한 계약입니다.

### 광고 dismiss 이후

```http
DELETE /api/door/ads/{doorAdId}
Content-Type: application/json

{ "deleteSource": "MY_DOOR" }
```

**앱은 `transaction_id` 를 보내지 않습니다.** AdMob 은 그 값을 서버 SSV 콜백의 쿼리 파라미터로만
보내며 클라이언트 SDK 에는 내려주지 않습니다 — Flutter 의 `onUserEarnedReward` 가 주는 것은
`RewardItem`(수량·종류)뿐입니다. 그래서 서버가 **로그인 사용자와 대상 전단지**로 쓸 수 있는 리워드를
찾아 소비합니다. 그 두 값은 광고를 띄울 때 앱이 SSV 옵션에 넣어 둔 것이고 Google 이 그대로
돌려주므로, 「이 사람의 이 전단지 몫인가」는 앱이 직접 실어 보낼 때와 똑같이 성립합니다.

- 같은 전단지로 광고를 두 번 봤다면 **가장 최근 리워드**가 쓰이고 나머지는 남습니다. 그 전단지는
  이미 지워진 뒤라 남은 리워드가 다시 쓰이지는 않습니다.
- 요청 본문의 `rewardTransactionId` 는 필드로 남아 있지만 **앱은 채우지 않습니다.** 서버 점검과
  통합 테스트가 특정 리워드를 지목할 때만 쓰는 자리입니다.
- 예전 필드 `rewardedAdCompleted` 는 **deprecated** 입니다. 받기는 하지만 삭제 가부를 가르지 않고
  저장하지도 않습니다. 아직 보내는 앱 빌드가 있어 전환 기간 동안 남겨 둡니다.

### 콜백이 늦게 도착하는 경우

Google 콜백이 앱의 DELETE 보다 늦을 수 있습니다. 그때는 서버가 아직 찾을 리워드가 없어
`AD-006`(404) 이 돌아옵니다.

- **앱은 짧은 간격으로 몇 번 재시도**하면 됩니다(예: 1초 간격 3회). 요청 본문이 그대로라
  재시도에 준비할 것이 없습니다.
- 재시도해도 안 되면 사용자에게 「잠시 후 다시 시도해 주세요」로 안내하고, 화면에서는
  전단지를 지우지 않습니다. 리워드는 소비되지 않았으므로 그대로 다시 시도할 수 있습니다.
- 삭제가 다른 이유로 실패해도(`AD-002` 등) 리워드는 소비되지 않습니다. 같은 트랜잭션에서 처리합니다.
- 광고를 아예 보지 않고 지우려 한 경우도 같은 `AD-006` 입니다. 둘을 나눠 알려 주면 리워드가
  존재하는지를 밖에서 떠볼 수 있어 구분하지 않습니다.

---

## 4. 서버 설정

| 키 | 기본값 | 설명 |
|---|---|---|
| `omnibus.ad.ssv.required` | `true` | 전단지 삭제에 리워드를 요구할지. 끄면 쓸 리워드가 없어도 삭제된다 |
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
| staging | 기본값(켬) + Google 테스트 ad unit |
| prod | 기본값(켬) + 운영 ad unit |

> 끈 환경에서도 **쓸 수 있는 리워드가 있으면 그대로 소비합니다.** 스테이징이 실제 흐름을 확인할 수
> 있어야 하고, 「끄면 아무것도 안 본다」로 두면 그 확인이 운영 첫 배포로 미뤄집니다.

---

## 5. 배포 순서

1. **서버 배포** — SSV 콜백 엔드포인트가 살아 있어야 AdMob 콘솔이 URL 을 받습니다.
   이때 구버전 앱은 SSV 옵션을 넣지 않아 서버가 쓸 리워드를 찾지 못하므로, 앱 배포 전까지는
   `OMNIBUS_AD_SSV_REQUIRED=false` 로 두어야 기존 앱의 전단지 삭제가 막히지 않습니다.
2. **AdMob 콘솔 등록** — 보상형 ad unit 에 SSV 를 켜고 위 URL 을 넣습니다.
3. **콜백 수신 확인** — 테스트 광고를 한 번 보고 `rewarded_ad_verification` 에 행이 쌓이는지,
   `signature_verified` 가 `true` 인지 봅니다.
4. **앱 배포** — `ServerSideVerificationOptions` 에 `userId` 와 `customData` 를 넣은 빌드를 올립니다.
   삭제 요청 본문은 바뀌지 않습니다.
5. **검증 켜기** — 앱 배포가 충분히 퍼진 뒤 `OMNIBUS_AD_SSV_REQUIRED` 를 지웁니다(기본값 = 켬).

> 5번을 앱 배포보다 먼저 하면 구버전 앱 사용자의 전단지 삭제가 `AD-006` 으로 전부 막힙니다.

---

## 6. 확인 방법

```sql
-- 최근 콜백
SELECT transaction_id, ad_unit_id, reward_amount, login_user_id, door_ad_id,
       signature_verified, consumed_at, consumed_door_ad_id, CREATED_AT
FROM rewarded_ad_verification
ORDER BY CREATED_AT DESC
LIMIT 20;

-- 이 전단지를 지운 리워드
SELECT * FROM rewarded_ad_verification WHERE consumed_door_ad_id = ?;
```

- `login_user_id` 가 비어 있으면 앱이 `userId` 를 넣지 않았거나 없는 사용자입니다.
  그 리워드로는 삭제할 수 없습니다. 서버 로그에 `[AdMobSsv]` WARN 이 함께 남습니다.
- `door_ad_id` 가 비어 있으면 `customData` 가 없거나 형식이 어긋난 경우입니다. 같은 결과입니다.
- 서명 검증에 실패한 콜백은 **행이 남지 않고 응답도 200 입니다.** 서버 로그의
  `[AdMobSsv] 서명 검증을 통과하지 못한 콜백을 버립니다` WARN 으로만 확인합니다.
  실제 광고 콜백에서 이 로그가 보이면 위조가 아니라 검증 로직이나 프록시가 쿼리 문자열을 바꾼 것일 수
  있으니 바로 살펴봅니다.

---

## 7. 콜백이 서명 검증에서 버려질 때

SSV 콜백은 서명 검증에 실패해도 **200** 으로 답하므로(1절), 응답 코드로는 실패를 알 수 없습니다.
콜백을 받았는데 `rewarded_ad_verification` 에 행이 없다면 서버 로그의 `[AdMobSsv]` WARN 을 봅니다.
`서명 검증을 통과하지 못한 콜백을 버립니다` 바로 앞에 남는 로그가 이유를 가릅니다.

| 로그 | 뜻 | 조치 |
|---|---|---|
| `서명 검증에 실패했습니다` | 서명 대상 문자열이 Google 이 서명한 것과 다름 | 아래 「서명 대상 규칙」, 프록시가 쿼리를 바꾸는지 확인 |
| `알 수 없는 key_id 입니다. keyId=…` | 운영 공개키 목록(`verifier-keys.json`)에 없는 키 | 로그의 keyId 가 `https://www.gstatic.com/admob/reward/verifier-keys-test.json` 에 있으면 테스트 키로 서명된 요청이다 |
| `쿼리 문자열을 URI 로 읽지 못했습니다` | 퍼센트 인코딩이 깨진 요청 | Google 이 보낸 요청이 아니다 |

### 서명 대상 규칙

Google 은 **퍼센트 디코딩한** 쿼리 문자열의 `&signature=` 앞까지에 서명합니다(Tink `RewardedAdsVerifier` 가
`URI#getQuery()` 로 읽는 규칙). URL 에 실린 인코딩된 문자열 그대로 검증하면, 인코딩될 글자가 하나라도 있는
콜백 — 앱의 JSON `custom_data`, 한글 리워드 이름 — 은 모두 서명 실패로 버려집니다. 인코딩된 원본으로 검증하던
서버가 이 상태였고, 응답이 403 이던 때 AdMob 콘솔 URL 확인이 막힌 원인도 같습니다.
