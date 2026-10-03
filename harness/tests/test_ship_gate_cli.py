"""ship_gate.py 진입점 테스트: complete 영수증, --publish 게시, 게시 실패. git·GitHub 는 가짜로 바꾼다."""
import contextlib
import importlib.util
import io
import json
import sys
import tempfile
import unittest
from pathlib import Path
from unittest import mock

HARNESS = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HARNESS))
sys.path.insert(0, str(Path(__file__).resolve().parent))

from checks.git_state import GitState  # noqa: E402
from test_completion import HEAD, PLAN, record_for  # noqa: E402

spec = importlib.util.spec_from_file_location("ship_gate", HARNESS / "scripts" / "ship_gate.py")
ship_gate = importlib.util.module_from_spec(spec)
spec.loader.exec_module(ship_gate)


class ShipGateCliTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        folder = Path(self.tmp.name)
        self.plan_path = folder / "planning.json"
        self.plan_path.write_text(json.dumps(PLAN, ensure_ascii=False), encoding="utf-8")
        self.completion_path = folder / "completion.json"
        self.receipt_calls = []
        patches = [
            mock.patch.object(ship_gate.git_state, "current", return_value=GitState(head=HEAD, clean=True)),
            mock.patch.object(ship_gate.git_state, "fingerprint", return_value="tree-A"),
            mock.patch.object(ship_gate.receipt, "write", side_effect=lambda *a, **k: self.receipt_calls.append(a)),
        ]
        for patch in patches:
            patch.start()
            self.addCleanup(patch.stop)

    def run_gate(self, record, *flags):
        self.completion_path.write_text(json.dumps(record, ensure_ascii=False), encoding="utf-8")
        out = io.StringIO()
        with contextlib.redirect_stdout(out):
            code = ship_gate.main([str(self.completion_path), *flags])
        return code, json.loads(out.getvalue())

    def test_complete_writes_receipt_without_publish_intent(self):
        code, result = self.run_gate(record_for(PLAN, planning=str(self.plan_path)))
        self.assertEqual((code, result["status"]), (0, "complete"))
        self.assertEqual(self.receipt_calls, [(HEAD, "tree-A", self.completion_path.resolve(), False)])
        self.assertNotIn("게시", result["next"])

    def test_publish_flag_only_records_intent(self):
        """게시는 ship gate 가 아니라 test 통과 뒤 Stop 훅이 한다."""
        code, result = self.run_gate(record_for(PLAN, planning=str(self.plan_path)), "--publish")
        self.assertEqual((code, self.receipt_calls[0][3]), (0, True))
        self.assertIn("Issue·PR 게시", result["next"])
        self.assertNotIn("published", result)
        self.assertFalse(hasattr(ship_gate, "ship"))

    def test_incomplete_leaves_no_receipt(self):
        code, result = self.run_gate(record_for(PLAN, planning=str(self.plan_path), head="b" * 40), "--publish")
        self.assertEqual((code, result["status"]), (1, "incomplete"))
        self.assertEqual(self.receipt_calls, [])


if __name__ == "__main__":
    unittest.main()
