"""Stop 마무리 훅 테스트. 실제 gradle·GitHub 는 쓰지 않는다. 실행: python -m unittest discover -s .claude/hooks/tests"""
import importlib.util
import json
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

HOOK = Path(__file__).resolve().parents[1] / "finish_on_stop.py"
spec = importlib.util.spec_from_file_location("finish_on_stop", HOOK)
hook = importlib.util.module_from_spec(spec)
spec.loader.exec_module(hook)
receipt = hook.receipt


def same():
    return lambda: "tree-A"


class FakeRun:
    def __init__(self, *codes):
        self.codes, self.calls = list(codes), []

    def __call__(self, command):
        self.calls.append(command[-1])
        return self.codes.pop(0), "line\n" * 50 + "FAILURE: Build failed"


class FakePublish:
    def __init__(self, result=None, error=None):
        self.result, self.error, self.calls = result or {}, error, []

    def __call__(self, taken):
        self.calls.append(taken)
        if self.error:
            raise self.error
        return self.result


TAKEN = {"head": "abc", "fingerprint": "tree-A", "completion": "c.json", "publish": False}
PUBLISHED = {"issue": {"action": "create_issue", "number": 412, "url": "i412"},
             "pr": {"action": "create_pr", "url": "p413"}}


class HandleTest(unittest.TestCase):
    def test_no_receipt_does_nothing(self):
        run, publish = FakeRun(), FakePublish()
        self.assertIsNone(hook.handle(None, "abc", same(), run, publish))
        self.assertEqual((run.calls, publish.calls), ([], []))

    def test_stale_receipt_skips_without_running_or_publishing(self):
        for taken in (dict(TAKEN, head="other"), dict(TAKEN, fingerprint="tree-Z")):
            with self.subTest(taken=taken):
                run, publish = FakeRun(), FakePublish()
                result = hook.handle(dict(taken, publish=True), "abc", same(), run, publish)
                self.assertIn("다시 돌려야", result["systemMessage"])
                self.assertNotIn("decision", result)
                self.assertEqual((run.calls, publish.calls), ([], []))

    def test_check_then_test_without_publish_request(self):
        run, publish = FakeRun(0, 0), FakePublish(PUBLISHED)
        result = hook.handle(dict(TAKEN), "abc", same(), run, publish)
        self.assertEqual(run.calls, ["spotlessCheck", "test"])
        self.assertEqual(publish.calls, [])
        self.assertIn("게시 요청 없음", result["systemMessage"])

    def test_publishes_only_after_test_passes(self):
        run, publish = FakeRun(0, 0), FakePublish(PUBLISHED)
        result = hook.handle(dict(TAKEN, publish=True), "abc", same(), run, publish)
        self.assertEqual(run.calls, ["spotlessCheck", "test"])
        self.assertEqual(len(publish.calls), 1)
        self.assertIn("p413", result["systemMessage"])
        self.assertIn("i412", result["systemMessage"])

    def test_failed_test_never_publishes(self):
        run, publish = FakeRun(0, 1), FakePublish(PUBLISHED)
        result = hook.handle(dict(TAKEN, publish=True), "abc", same(), run, publish)
        self.assertEqual(result["decision"], "block")
        self.assertIn("test 실패 (exit 1)", result["reason"])
        self.assertEqual(publish.calls, [])

    def test_spotless_check_failure_asks_for_apply_before_commit(self):
        run, publish = FakeRun(1), FakePublish(PUBLISHED)
        result = hook.handle(dict(TAKEN, publish=True), "abc", same(), run, publish)
        self.assertEqual(run.calls, ["spotlessCheck"])
        self.assertIn("커밋 전에 ./gradlew spotlessApply", result["reason"])
        self.assertEqual(publish.calls, [])

    def test_publish_failure_blocks_with_reason(self):
        run, publish = FakeRun(0, 0), FakePublish(error=RuntimeError("push 거부"))
        result = hook.handle(dict(TAKEN, publish=True), "abc", same(), run, publish)
        self.assertEqual(result["decision"], "block")
        self.assertIn("push 거부", result["reason"])

    def test_only_literal_true_requests_publish(self):
        run, publish = FakeRun(0, 0), FakePublish(PUBLISHED)
        hook.handle(dict(TAKEN, publish="yes"), "abc", same(), run, publish)
        self.assertEqual(publish.calls, [])


class VerifyTest(unittest.TestCase):
    def test_output_tail_is_bounded(self):
        result = hook.verify(FakeRun(0, 1))
        self.assertIn("FAILURE: Build failed", result["reason"])
        self.assertLessEqual(result["reason"].count("line"), hook.TAIL_LINES)

    def test_steps_and_wrapper(self):
        self.assertEqual([name for name, _ in hook.STEPS], ["spotlessCheck", "test"])
        wrapper = Path(hook.GRADLEW)
        self.assertTrue(wrapper.is_absolute() and wrapper.is_file())
        self.assertEqual([command[0] for _, command in hook.STEPS], [hook.GRADLEW] * 2)


class PublishInputsTest(unittest.TestCase):
    def test_reads_completion_and_its_planning(self):
        with tempfile.TemporaryDirectory() as tmp:
            plan_path = Path(tmp) / "planning.json"
            plan_path.write_text(json.dumps({"tier": "harnessed"}), encoding="utf-8")
            completion = Path(tmp) / "completion.json"
            completion.write_text(json.dumps({"planning": str(plan_path), "issue_number": 7}), encoding="utf-8")
            record, plan = hook.load_publish_inputs({"completion": str(completion)})
            self.assertEqual((record["issue_number"], plan["tier"]), (7, "harnessed"))


class ReceiptTest(unittest.TestCase):
    def test_take_reads_once_then_deletes(self):
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp) / "state" / "ship-gate.json"
            receipt.write("abc", "tree-A", Path("c.json"), True, path=path)
            taken = receipt.take(path)
            self.assertEqual((taken["head"], taken["publish"]), ("abc", True))
            self.assertFalse(path.exists())
            self.assertIsNone(receipt.take(path))

    def test_broken_receipt_is_removed_and_ignored(self):
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp) / "ship-gate.json"
            for content in ("{oops", "[]", '{"head": "abc"}'):
                with self.subTest(content=content):
                    path.write_text(content, encoding="utf-8")
                    self.assertIsNone(receipt.take(path))
                    self.assertFalse(path.exists())


class EntryTest(unittest.TestCase):
    def test_without_receipt_prints_nothing(self):
        if receipt.RECEIPT.exists():
            self.skipTest("실제 영수증이 있음 — 지우지 않기 위해 건너뜀")
        result = subprocess.run([sys.executable, str(HOOK)], input='{"stop_hook_active": false}',
                                capture_output=True, text=True, encoding="utf-8")
        self.assertEqual((result.returncode, result.stdout), (0, ""))


if __name__ == "__main__":
    unittest.main()
