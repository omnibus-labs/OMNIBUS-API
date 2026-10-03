"""plan gate 를 통과하고 사용자가 등록을 허가한 플랜으로 Issue 를 먼저 만든다. ADR 처럼 Issue 번호가 구현 전에 필요할 때 쓴다.

사용: python harness/scripts/publish_issue.py <planning.json> [--pretty]
같은 계약의 Issue 가 있으면 새로 만들지 않고 재사용한다. 그 밖의 경우는 ship gate --publish 가 Issue 를 만든다.
종료 코드: 0 = 생성·재사용, 1 = 허가 없음 또는 게시 실패, 2 = 입력 오류.
"""
import argparse
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from checks import output, schema  # noqa: E402
from publish import github, issue  # noqa: E402


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("planning")
    parser.add_argument("--pretty", action="store_true")
    args = parser.parse_args(argv)

    plan, errors = output.read_json(args.planning)
    errors = errors or schema.check_shape(plan)
    if errors:
        return output.invalid(errors)
    try:
        result = {"status": "published", **issue.publish(plan, github.gh)}
    except github.Failure as error:
        result = {"status": "failed", "missing": [str(error)]}
    return output.emit(result, args.pretty, passing="published")


if __name__ == "__main__":
    sys.exit(main())
