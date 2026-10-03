"""omnibus-decision-interview 결과 판정. 결정 정보가 출처로 확인되거나 사용자 답으로 채워졌는지 본다."""
from .config import INTERVIEW_TOPICS


def check_interview(interview, research, adr, missing):
    status, questions = interview.get("status"), interview.get("questions", [])
    if status == "skipped":
        if not interview.get("reason"):
            missing.append("interview: skipped 이면 reason(출처로 확인된 근거) 필수")
        if research.get("decisions"):
            missing.append("interview: research.decisions 가 있으면 인터뷰를 생략할 수 없음")
    elif status == "completed":
        if not questions:
            missing.append("interview: completed 이면 질문이 하나 이상 필요")
        for i, question in enumerate(questions):
            if question.get("topic") not in INTERVIEW_TOPICS:
                missing.append(f"interview.questions[{i}].topic: {INTERVIEW_TOPICS} 중 하나")
            if not (question.get("q") and question.get("a")):
                missing.append(f"interview.questions[{i}]: 질문과 답이 모두 필요")
        if questions and not any(question.get("follow_up") is True for question in questions):
            missing.append("interview: 앞선 답을 다시 묻는 follow_up 라운드가 최소 하나 필요")
    else:
        missing.append("interview.status: skipped 또는 completed")
    if not isinstance(interview.get("alternatives_confirmed"), bool):
        missing.append("interview.alternatives_confirmed: true 또는 false 필수")
    elif adr.get("required") is True and interview["alternatives_confirmed"] is not True:
        missing.append("interview: 팀이 검토한 대안이 확인되지 않았으면 ADR 을 만들지 않음 (adr.required=false)")
