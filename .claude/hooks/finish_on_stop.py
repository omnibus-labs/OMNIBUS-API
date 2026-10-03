"""Stop 훅 — ship gate 가 complete 영수증을 남겼을 때만 spotlessCheck → test → (요청 시) Issue·PR 게시로 마무리한다.

게시는 신뢰도가 가장 높은 단계(실제 test 통과) 뒤에만 한다. 포맷은 커밋 전에 spotlessApply 로 끝내고, 여기서는 확인만 한다.
영수증이 없으면 아무것도 하지 않는다 (평소 턴 종료 비용 0). 영수증은 읽는 즉시 지운다.
실패하면 block 해서 Claude 가 고치게 하고, 다시 마무리하려면 ship gate 를 다시 통과해야 한다.
stdin: Claude Code Stop 훅 입력 JSON. stdout: 훅 응답 JSON (할 일이 없으면 아무것도 출력하지 않는다).
"""
import json
import os
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "harness"))

from checks import git_state, receipt  # noqa: E402
from checks.config import ROOT as REPO_ROOT  # noqa: E402

GRADLEW = str(ROOT / ("gradlew.bat" if os.name == "nt" else "gradlew"))  # 작업 디렉터리에 기대지 않는 절대 경로
STEPS = (("spotlessCheck", [GRADLEW, "spotlessCheck"]), ("test", [GRADLEW, "test"]))
TAIL_LINES = 30


def tail(text):
    return "\n".join(text.strip().splitlines()[-TAIL_LINES:])


def block(reason):
    return {"decision": "block", "reason": reason}


def verify(run):
    """실제 실행만이 build 증거다. 실패하면 block 사유를, 통과하면 None 을 돌려준다."""
    for name, command in STEPS:
        code, output = run(command)
        if code == 0:
            continue
        if name == "spotlessCheck":
            return block("spotlessCheck 실패 — 커밋 전에 ./gradlew spotlessApply 를 돌리고 커밋한 뒤 ship gate 부터 다시 돌린다."
                         f"\n{tail(output)}")
        return block(f"{name} 실패 (exit {code}). 고친 뒤 커밋하고 ship gate 부터 다시 돌린다.\n{tail(output)}")
    return None


def load_publish_inputs(taken):
    record = json.loads(Path(taken["completion"]).read_text(encoding="utf-8"))
    plan_path = Path(record["planning"])
    plan = json.loads((plan_path if plan_path.is_absolute() else REPO_ROOT / plan_path).read_text(encoding="utf-8"))
    return record, plan


def handle(taken, head, snapshot, run, publish):
    """taken: receipt.take() 결과. publish(taken) 는 게시 결과 dict 를 돌려주거나 예외를 낸다."""
    if taken is None:
        return None
    if taken.get("head") != head or taken.get("fingerprint") != snapshot():
        return {"systemMessage": "ship gate 이후 코드가 바뀌어 마무리를 건너뜀 — ship gate 를 다시 돌려야 한다"}
    failed = verify(run)
    if failed:
        return failed
    if taken.get("publish") is not True:
        return {"systemMessage": "마무리 완료: spotlessCheck → test 통과 (게시 요청 없음)"}
    try:
        published = publish(taken)
    except Exception as error:  # 게시 실패는 Claude 가 원인을 보고하도록 넘긴다 — 재시도는 하지 않는다
        return block(f"test 는 통과했지만 게시 실패: {error}. 원인(권한·push·보호 브랜치)을 사용자에게 보고한다.")
    links = ", ".join(f"{key} {value.get('action')} {value.get('url', value.get('number', ''))}"
                      for key, value in published.items())
    return {"systemMessage": f"마무리 완료: spotlessCheck → test 통과 → 게시 ({links})"}


def run(command):
    result = subprocess.run(command, cwd=str(ROOT), capture_output=True, text=True, encoding="utf-8",
                            errors="replace")
    return result.returncode, result.stdout + result.stderr


def publish(taken):
    from publish import github, ship
    record, plan = load_publish_inputs(taken)
    return ship.publish_all(record, plan, github.gh, github.git)


def main():
    sys.stdin.read()  # 입력은 쓰지 않는다 — 판단 근거는 영수증이다
    response = handle(receipt.take(), git_state.current().head, git_state.fingerprint, run, publish)
    if response is not None:
        if hasattr(sys.stdout, "reconfigure"):
            sys.stdout.reconfigure(encoding="utf-8")
        print(json.dumps(response, ensure_ascii=False))
    return 0


if __name__ == "__main__":
    sys.exit(main())
