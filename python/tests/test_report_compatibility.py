import subprocess
import sys
from pathlib import Path


def test_cli_report_matches_lab6_baseline(tmp_path: Path) -> None:
    project = Path(__file__).resolve().parents[1]
    baseline = project / "tests" / "fixtures" / "lab6-baseline.txt"
    report = tmp_path / "lab7-report.txt"

    result = subprocess.run(
        [
            sys.executable,
            "-m",
            "kzp_lab06.cli",
            str(project / "data" / "input.csv"),
            str(report),
        ],
        capture_output=True,
        text=True,
        encoding="utf-8",
        check=False,
    )

    assert result.returncode == 0, result.stderr
    assert report.read_text(encoding="utf-8") == baseline.read_text(encoding="utf-8")
