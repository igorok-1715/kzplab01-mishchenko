from pathlib import Path

from kzp_lab06.cli import main

DATA = Path(__file__).resolve().parents[1] / "data"


def test_cli_writes_utf8_report(tmp_path):
    output = tmp_path / "reports" / "summary.txt"

    assert main([str(DATA / "input.csv"), str(output)]) == 0

    text = output.read_text(encoding="utf-8")
    assert "Середня вага: 4.50 кг" in text
    assert "Посилок зі статусом in_transit: 3" in text
    assert "Найдовша доставка: P006 — 7 дн. (Львів)" in text


def test_cli_rejects_invalid_csv(tmp_path, capsys):
    output = tmp_path / "summary.txt"

    assert main([str(DATA / "invalid.csv"), str(output)]) == 2

    error = capsys.readouterr().err
    assert "Рядок 2" in error
    assert "abc" in error
    assert not output.exists()


def test_cli_does_not_overwrite_input(tmp_path):
    source = tmp_path / "input.csv"
    original = (DATA / "input.csv").read_bytes()
    source.write_bytes(original)

    assert main([str(source), str(source)]) == 2
    assert source.read_bytes() == original
