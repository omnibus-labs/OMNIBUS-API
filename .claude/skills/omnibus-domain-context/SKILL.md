---
name: omnibus-domain-context
description: Use when a requirement, Issue, spec, or review needs omnibus-api domain vocabulary, user actors, affected deployment units, external integrations, or the service's standard edge cases.
---

# Omnibus Domain Context

omnibus-api 의 **도메인 지식(읽기 전용 참조)** 만 담는다. 절차나 출력 형식은 갖지 않는다.
사실이 의심되면 코드가 우선이다 — `service/app-service/src/main/java/umonaz/omnibus/` 의 패키지를 확인한다.

## 행위자
| 행위자 | 설명 |
|---|---|
| 로그인 사용자 | Kakao 또는 NICE 본인인증으로 가입한 사용자. 자기 문(door)·방(room)을 소유 |
| 방문자 | 타인의 문을 보는 로그인 사용자. 관계(relation, 인연)와 노크(knock) 허가에 따라 권한이 다름 |
| 비로그인 | 인증 전 흐름(NICE 인증, 가입)만 접근 |
| 시스템 | worker 비동기 처리, FCM 푸시, AdMob SSV 콜백 |

## 도메인 용어 (feature 패키지 = 정식 용어)
door(문) · room/myroom(방) · interior(소품·카탈로그) · postIt(포스트잇, 표기 `PostIt`) · doodle(낙서) · timeline · knock(노크·방문 허가) · relation(인연) · notification(알림 inbox·푸시) · news(소식) · obituary(부고 연락처) · place(장소 검색) · userblock(차단) · usercode · users · device(FCM 토큰) · ad(AdMob 리워드) · asset(이미지 자산)
새 개념은 기존 용어로 표현할 수 없을 때만 만든다.

## 실행 단위 (작업 범위 판단용)
| 실행 단위 | 맡는 것 |
|---|---|
| `service/app-service` (omnibus.jar) | REST API 대부분, NICE 로그인, 보안·세션 |
| `service/account-service-webflux` (omnibus-account.jar) | NICE 계정 (reactive) |
| `worker/*` + `event/*` | asset·ad·notification 비동기 처리 |
| `service/seed-service` (omnibus-seed.jar) | 초기 데이터 시드 |
| `domain/domain-rdb` | 스키마 변경 → Flyway 마이그레이션 동반 |

## 외부 연동
NICE(본인인증) · Kakao(로그인, 장소 검색) · FCM(푸시) · AdMob(SSV 리워드) · MinIO/S3(이미지)

## 표준 엣지 케이스
요구사항마다 해당되는 것을 점검한다.
- 차단한/차단당한 사용자(userblock)
- 탈퇴·주인 없는 리소스 (예: 고아 door)
- 타인 소유 리소스에 대한 쓰기·삭제
- 중복·연속 요청, 일일 한도(KST 기준)
- 유료 기능: 리워드 미검증·중복 소비
- 푸시 미수신(알림 설정 꺼짐, 토큰 없음)
- 외부 연동 실패·지연
- 실패 결과는 사용자가 보는 결과로 쓰고, 기존 코드는 `docs/ERROR_CODE_SPECIFICATION.md` (형식 `{도메인}-NNN`, 예 `postIt-001`) 에서 찾는다.
