from pathlib import Path

import pytest

from kzp_lab06.analysis import analyze_parcels
from kzp_lab06.errors import DataError
from kzp_lab06.loader import load_parcels
from kzp_lab06.models import Parcel
from kzp_lab06.streaming import analyze_stream

DATA = Path(__file__).resolve().parents[1] / "data"


@pytest.mark.parametrize("batch_size", [1, 2, 1024])
def test_stream_matches_regular_analysis(batch_size):
    source = DATA / "input.csv"
    expected = analyze_parcels(load_parcels(source))
    expected_matches = expected.pop("filtered")
    expected["filtered_count"] = len(expected_matches)
    matches: list[Parcel] = []

    actual = analyze_stream(source, batch_size=batch_size, on_match=matches.append)

    assert actual == expected
    assert matches == expected_matches


def test_stream_accepts_header_only_csv(tmp_path):
    source = tmp_path / "empty.csv"
    source.write_text("tracking,weight,city,status,days\n", encoding="utf-8")

    result = analyze_stream(source)

    assert result["count"] == 0
    assert result["filtered_count"] == 0
    assert result["by_city"] == {}
    assert result["cities"] == set()
    assert result["average_weight"] == 0.0
    assert result["longest"] is None


def test_stream_detects_duplicates_across_batches(tmp_path):
    source = tmp_path / "duplicate.csv"
    source.write_text(
        "tracking,weight,city,status,days\n"
        "P001,2.5,Львів,in_transit,2\n"
        "P001,3.0,Київ,delivered,4\n",
        encoding="utf-8",
    )

    with pytest.raises(DataError, match="Рядок 3"):
        analyze_stream(source, batch_size=1)
