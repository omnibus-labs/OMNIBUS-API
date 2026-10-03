---
name: omnibus-decision-interview
description: Use when an omnibus-api Issue or design decision lacks the context, alternatives, trade-offs, or product policy needed to proceed — research left open decisions, sources conflict, or it is unclear what was actually considered and why.
---

# omnibus-decision-interview — 결정 정보 인터뷰

## 계약
- **입력**: `planning.json` 의 `research`(특히 `decisions` 가 `open` 인 것) 와 요청 원문
- **출력**: `planning.json` 의 `interview` 블록 — `status`, `reason`, `questions[]`(`topic`, `q`, `a`, `follow_up`), `alternatives_confirmed`
- **하지 않음**: 저장소에서 확인 가능한 사실을 묻기, 내가 떠올린 대안을 팀이 검토한 대안으로 기록하기

## 언제 생략하나
여섯 가지 결정 정보가 모두 출처로 확인되고 서로 충돌하지 않으며 지금도 유효하면 `status: "skipped"` 로 둔다. 여섯 가지는 맥락, 겪은 문제, 선택이 필요한 이유, 검토한 대안, 선택과 이유, 감수하는 단점이다. 생략 근거는 `reason` 에 쓴다. `research.decisions` 가 하나라도 있으면 생략하지 않는다.

## 질문 우선순위
아래 순서는 체크리스트가 아니라 우선순위다. 가장 불명확하고 실행 결과를 크게 바꾸는 항목부터 **한 번에 하나씩** 묻는다. `topic` 에는 아래 키를 쓴다.

1. `context` — 어떤 맥락에서 논의가 시작됐는가
2. `incident` — 누가, 언제, 무엇을 겪었는가
3. `why-now` — 왜 지금 선택이 필요한가
4. `alternatives` — 회의나 대화에서 실제로 검토한 선택지는 무엇인가. 대안이 없었으면 "없음" 이라고 답해도 된다고 함께 알린다.
5. `decision` — 어떤 선택을 했으며 왜 선택했는가
6. `trade-off` — 그 선택으로 감수하는 단점은 무엇인가
7. `revisit` — 어떤 조건에서 다시 논의할 것인가
8. `outcome` — 원하는 결과와 관찰 가능한 변화
9. `scope` — 포함 범위와 비목표
10. `flows` — 정상·실패·취소·재시도·복구 흐름
11. `contract-change` — 기존 데이터·API·사용자 흐름과 바뀌는 계약
12. `criteria` — 성공·실패 기준과 실패 후 행동
13. `ownership` — AI 가 정할 구현 세부와 사람이 정할 제품 정책

## 대안 확인
- 사용자가 대안이 없었다고 답하면, 현상 유지나 선택한 안의 반대 방향도 실제로 검토하지 않았는지 **한 번만** 확인한다.
- 그래도 없으면 `alternatives_confirmed: false` 로 기록한다. 이때 ADR 은 만들지 않는다 (`adr.required: false`).
- 내가 떠올린 대안은 참고 제안으로만 말하고 `adr.alternatives` 에 넣지 않는다.

## 되묻기
- 최소 한 라운드는 앞선 답변의 구체적 사례, 숨은 가정, 포기할 트레이드오프를 다시 묻는다. 그 질문은 `follow_up: true` 로 기록한다.
- 답이 모호하면 같은 질문 안에서 짧게 되묻는다.
- 답을 받을 때마다 해당 `research.decisions` 를 `resolved` 로 바꾸고, `spec` 의 관련 항목을 고친다.

```json
"interview": {
  "status": "completed",
  "reason": "",
  "questions": [
    { "topic": "alternatives", "q": "실제로 검토한 선택지는?", "a": "기능별 콜백 URL, purchase_type 분기", "follow_up": false },
    { "topic": "trade-off", "q": "purchase_type 하나로 모으면 검증 누락이 전체 기능에 번지는데 감수하나?", "a": "감수한다, enum 매핑 실패는 거부", "follow_up": true }
  ],
  "alternatives_confirmed": true
}
```
