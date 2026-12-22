from pathlib import Path

import pytest

from kzp_lab06.errors import DataError
from kzp_lab06.loader import load_parcels
from kzp_lab06.models import Status

HEADER = "tracking,weight,city,status,days\n"
DATA = Path(__file__).resolve().parents[1] / "data"


def test_load_valid_csv():
    parcels = load_parcels(DATA / "input.csv")

    assert len(parcels) == 6
    assert parcels[0].tracking == "P001"
    assert parcels[0].city == "Львів"
    assert parcels[0].weight == 2.5
    assert parcels[0].status is Status.IN_TRANSIT
    assert parcels[0].days == 2


def test_header_only_returns_empty_list(tmp_path):
    path = tmp_path / "empty.csv"
    path.write_text(HEADER, encoding="utf-8")

    assert load_parcels(path) == []


def test_missing_column(tmp_path):
    path = tmp_path / "missing_column.csv"
    path.write_text("tracking,weight,city,status\n", encoding="utf-8")

    with pytest.raises(DataError, match="Рядок 1"):
        load_parcels(path)


@pytest.mark.parametrize(
    ("rows", "line"),
    [
        ("P001,abc,Львів,in_transit,2\n", 2),
        ("P001,2.5,,in_transit,2\n", 2),
        ('P001,2.5,"Львів,in_transit,2\n', 2),
        ("P001,2.5,Львів,in_transit,2\nP001,3.0,Київ,delivered,4\n", 3),
    ],
)
def test_invalid_rows(tmp_path, rows, line):
    path = tmp_path / "invalid.csv"
    path.write_text(HEADER + rows, encoding="utf-8")

    with pytest.raises(DataError) as caught:
        load_parcels(path)

    assert caught.value.line == line
    assert caught.value.__cause__ is not None
