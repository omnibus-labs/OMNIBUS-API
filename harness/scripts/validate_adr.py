"""docs/adr 의 ADR 문서가 harness/templates/adr.md 형식과 planning.json 의 결정을 지키는지 판정한다.

사용: python harness/scripts/validate_adr.py <docs/adr/N-slug.md> [--planning <planning.json>] [--new] [--pretty]
  --planning  planning.json 의 adr 블록(결정·대안·경로)과 문서를 대조
  --new       새로 만든 ADR 이면 상태가 Proposed 여야 함
종료 코드: 0 = pass, 1 = hold, 2 = 입력 오류. 파일을 고치지 않는다.
"""
import argparse
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from checks import adr_document, output  # noqa: E402


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("adr")
    parser.add_argument("--planning")
    parser.add_argument("--new", action="store_true")
    parser.add_argument("--pretty", action="store_true")
    args = parser.parse_args(argv)

    path = Path(args.adr)
    try:
        text = path.read_text(encoding="utf-8")
    except OSError as error:
        return output.invalid([str(error)])
    plan = None
    if args.planning:
        plan, errors = output.read_json(args.planning)
        if errors:
            return output.invalid(errors)
    return output.emit(adr_document.validate(path, text, plan, args.new), args.pretty)


if __name__ == "__main__":
    sys.exit(main())
