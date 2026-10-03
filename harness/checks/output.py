"""하네스 CLI 가 같은 방식으로 결과를 내고 종료 코드를 정한다: 0 = 통과, 1 = 미통과, 2 = 입력 오류."""
import json
import sys
from pathlib import Path

PASS, HOLD, INVALID = 0, 1, 2


def utf8_stdout():
    if hasattr(sys.stdout, "reconfigure"):  # 콘솔이면 한글이 깨지지 않게, 테스트의 StringIO 는 그대로
        sys.stdout.reconfigure(encoding="utf-8")


def emit(result, pretty, passing="pass"):
    utf8_stdout()
    print(json.dumps(result, ensure_ascii=False, indent=2 if pretty else None))
    return PASS if result["status"] == passing else HOLD


def invalid(errors):
    utf8_stdout()
    print(json.dumps({"status": "invalid", "errors": errors}, ensure_ascii=False))
    return INVALID


def read_json(path):
    """(값, 오류 목록). 읽기·파싱 실패는 오류로 돌려준다."""
    try:
        return json.loads(Path(path).read_text(encoding="utf-8")), []
    except (OSError, json.JSONDecodeError) as error:
        return None, [str(error)]
