---
name: omnibus-research
description: Use when an omnibus-api request, Issue, or design decision needs evidence from the repository — related code, tests, docs, migrations, past Issues/PRs — before anything is asked of the user or decided.
---

# omnibus-research — 근거 조사

## 계약
- **입력**: 요청 원문, 조사 키워드(도메인 용어 · 엔드포인트 · 에러 코드)
- **출력**: `planning.json` 의 `research` 블록 — `facts[]`(주장 + 출처), `decisions[]`(사용자가 정할 판단), `duplicates[]`(겹치는 Issue/PR)
- **하지 않음**: 판단을 대신 채우기, 요구사항 작성, 원격 변경

## 조사 순서
1. **도메인 위치**: 키워드를 `omnibus-domain-context` 의 용어로 바꾸고, 그 feature 패키지(`umonaz.omnibus.{feature}`)를 찾는다.
2. **코드 · 테스트**: Controller → UseCase → Adapter 순으로 현재 동작을 확인한다. 테스트의 `@DisplayName` 은 현재 의도의 근거다.
3. **문서**: `docs/` (에러 코드 · FCM · AdMob 명세), `docs/adr/` (있으면).
4. **스키마**: `domain-rdb` 의 `db/migration/` 에서 관련 테이블의 최근 변경.
5. **외부 라이브러리**: Spring Boot · JPA · QueryDSL · Firebase Admin 등의 동작이 판단 근거가 되면 context7(`resolve-library-id` → `query-docs`)로 현재 버전 문서를 확인하고, `source` 에 `context7:<library-id>` 로 남긴다. 저장소 코드가 이미 답하면 부르지 않는다.
6. **이력**: `gh issue list --search "<키워드>" --state all --limit 20`, `gh pr list --search "<키워드>" --state all --limit 20`, `git log --oneline -S "<심볼>"`.

## 기록 규칙
- `facts[]` 는 **확인한 것**만 쓴다. `source` 는 저장소 상대 경로(`path:line` 허용), `#번호`(Issue/PR), 커밋 해시, `context7:<library-id>` 중 하나다. 판정기가 경로와 커밋이 실제로 있는지 검사한다.
- `duplicates[]` 에는 **같은 작업**으로 판정한 Issue/PR 만 넣는다 (있으면 hold). 관련만 있는 이슈는 `facts` 의 근거로 쓴다.
- 확인할 수 없거나 제품 판단이 필요한 것은 `decisions[]` 에 `status: "open"` 으로 넣는다. 추론으로 채우지 않는다.
- 자료끼리 충돌하면 두 출처를 모두 적고 `decisions[]` 에 올린다. 코드와 문서가 다르면 코드가 현재 동작이다.
- 확인 가능한 사실은 사용자에게 묻지 않는다.

```json
"research": {
  "facts": [
    { "claim": "포스트잇 조회는 공개 범위를 Loader 에서 거른다", "source": "domain/domain-rdb/src/main/java/umonaz/omnibus/postit/adapter/PostItJpaLoader.java" }
  ],
  "decisions": [
    { "question": "차단된 사용자의 기존 포스트잇을 숨길까?", "status": "open" }
  ],
  "duplicates": ["#301"]
}
```

## 위임 (컨텍스트 ≥ 200k)
1~6 단계를 `Explore` 서브에이전트에 맡긴다. 프롬프트는 "키워드 <…> 로 위 순서대로 조사하고 research 블록 JSON 만 반환. 판단은 decisions 에 open 으로" 로 준다. 메인은 반환된 블록의 출처만 표본 확인한다.
