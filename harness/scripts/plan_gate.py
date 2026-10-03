"""planning.json(지금까지의 플랜)을 판정한다. 원격 쓰기는 하지 않는다.

사용: python harness/scripts/plan_gate.py <planning.json> [--pretty]
템플릿: harness/templates/planning.json
종료 코드: 0 = pass, 1 = hold, 2 = 입력 오류
"""
import argparse
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from checks import output, planning, schema  # noqa: E402


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("planning")
    parser.add_argument("--pretty", action="store_true")
    args = parser.parse_args(argv)

    plan, errors = output.read_json(args.planning)
    errors = errors or schema.check_shape(plan)
    if errors:
        return output.invalid(errors)
    return output.emit(planning.validate(plan), args.pretty)


if __name__ == "__main__":
    sys.exit(main())
