---
name: omnibus-adr-decision
description: Use when an omnibus-api Issue or design involves choosing between real alternatives with long-term impact — module boundaries, storage technology, auth/payment flows, external integrations, data retention — and it must be decided whether an ADR is needed.
---

# omnibus-adr-decision — ADR 필요 판단

## 계약
- **입력**: `planning.json` 의 `research` · `spec` · `clarify` 블록
- **출력**: `planning.json` 의 `adr` 블록 — `required`, `reason`, (필요 시) `context` · `alternatives[]` · `decision` · `consequences` · `path`
- **하지 않음**: Issue 단계에서 ADR 파일 생성, 대안 지어내기

## 판정 — 세 조건을 모두 만족할 때만 `required: true`
1. **실제 대안**: 사용자·문서·이력에서 실제로 논의된 대안이 2개 이상이고 `interview.alternatives_confirmed` 가 `true` 다. 출처 없이 지어낸 대안이나 참고로 제안한 대안은 세지 않는다.
2. **장기 영향**: 되돌리기 비싼 결정이다 — 모듈 경계(D1·D2 축), 저장 기술, 스키마 형태, 인증·결제(AdMob SSV, NICE) 흐름, 외부 연동 계약, 개인정보 보관.
3. **반복 참조**: 이후 다른 feature 가 같은 결정을 따라야 한다.

하나라도 아니면 `required: false` 와 그 이유 한 줄. 판단이 미확인 법·보안·개인정보 사실에 의존하면 추측하지 말고 `research.decisions` 에 `open` 으로 올린다 (→ 판정기에서 hold).

## 필요할 때 채우는 것
```json
"adr": {
  "required": true,
  "reason": "유료 기능 리워드 소비 방식을 이후 모든 유료 기능이 따른다",
  "context": "AdMob SSV custom_data 로 기능을 구분해야 한다 (#315)",
  "alternatives": [
    { "name": "기능별 별도 콜백 URL", "source": "#315" },
    { "name": "custom_data 의 purchase_type 하나로 분기", "source": "#315" }
  ],
  "decision": "custom_data 의 purchase_type 하나로 분기",
  "consequences": "새 유료 기능은 purchase_type enum 과 Flyway 마이그레이션만 추가한다",
  "path": "docs/adr/{ISSUE_NUMBER}-rewarded-purchase-type.md"
}
```
- `path` 는 Issue 번호가 정해지기 전 `{ISSUE_NUMBER}` 를 그대로 둔다. 게시 후 실제 번호로 바꾼다.
- Issue 본문에는 `참고/메모` 에 결정 한 줄과 예정 경로만 넣는다. 전문은 `planning.json` 에 남긴다.
- ADR 은 `docs/adr/` 에만 저장하고 거기서만 읽는다. 형식은 `harness/templates/adr.md` 이다.
- 판정기가 pass 이고 `agents` 에 `omnibus-adr-writer` 가 있으면, Issue 번호가 정해진 뒤 구현 브랜치에서 `omnibus-adr-writer` 에이전트에 planning.json 경로 · Issue 번호 · 결정권자를 넘겨 작성을 맡긴다.
- 작성된 ADR 은 `python harness/scripts/validate_adr.py docs/adr/<파일> --planning <planning.json> --new` 로 검증한다. 상태는 `Proposed` 로 코드와 같은 PR 에 넣고, 팀 리뷰 승인 후에만 사람이 `Accepted` 로 바꾼다.
