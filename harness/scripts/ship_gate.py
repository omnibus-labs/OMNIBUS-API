"""ship gate — plan gate 가 요구한 필수 검증이 현재 커밋 기준으로 모두 끝났는지 판정한다.

사용: python harness/scripts/ship_gate.py <completion.json> [--publish] [--pretty]
  --publish  게시를 요청한다. 게시는 여기서 하지 않고, Stop 훅이 test 를 통과시킨 뒤에 한다.
             Issue 는 플랜의 생성 허가가, PR 은 completion.publish.pr=true 가 있어야 만든다.
템플릿: harness/templates/completion.json
종료 코드: 0 = complete, 1 = incomplete, 2 = 입력 오류.
complete 이면 .claude/state/ship-gate.json 영수증을 남긴다. Claude 가 응답을 마칠 때 Stop 훅이
spotlessCheck → test 를 돌리고, 통과하면 (요청된 경우) Issue·PR 을 만든다.
"""
import argparse
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from checks import completion, git_state, output, receipt  # noqa: E402
from checks.config import ROOT  # noqa: E402


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("completion")
    parser.add_argument("--publish", action="store_true")
    parser.add_argument("--pretty", action="store_true")
    args = parser.parse_args(argv)

    record, errors = output.read_json(args.completion)
    errors = errors or completion.check_completion_shape(record)
    if errors:
        return output.invalid(errors)
    plan_path = Path(record["planning"])
    plan, errors = output.read_json(plan_path if plan_path.is_absolute() else ROOT / plan_path)
    if errors:
        return output.invalid([f"planning: {e}" for e in errors])

    git = git_state.current()
    result = completion.validate(record, plan, git)
    if result["status"] == "complete":
        receipt.write(git.head, git_state.fingerprint(), Path(args.completion).resolve(), args.publish)
        result["next"] = "Stop 훅: spotlessCheck → test" + (" → Issue·PR 게시" if args.publish else "")
    return output.emit(result, args.pretty, passing="complete")


if __name__ == "__main__":
    sys.exit(main())
