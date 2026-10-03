"""ship gate complete 영수증. Stop 훅은 영수증이 있을 때만 spotlessCheck → test → (요청 시) 게시를 하고, 읽은 즉시 지운다."""
import json

from .config import RECEIPT


def write(head, fingerprint, completion_path, publish=False, path=RECEIPT):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps({"head": head, "fingerprint": fingerprint, "completion": str(completion_path),
                                "publish": publish}, ensure_ascii=False), encoding="utf-8")


def take(path=RECEIPT):
    """영수증을 읽고 지운다. 없거나 깨졌으면 None — 같은 영수증으로 두 번 마무리하지 않는다."""
    if not path.is_file():
        return None
    try:
        data = json.loads(path.read_text(encoding="utf-8"))
    except ValueError:
        data = None
    path.unlink(missing_ok=True)
    return data if isinstance(data, dict) and {"head", "fingerprint"} <= data.keys() else None
