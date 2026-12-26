from pathlib import Path

import pytest

from kzp_lab06.analysis import analyze_delivery_costs
from kzp_lab06.csv_source import CsvSource
from kzp_lab06.models import DeliveryCostSummary, DetailedParcel, ExpressParcel, Status


class FlatRateParcel:
    city = "Львів"

    def delivery_cost(self) -> int:
        return 100


def test_analysis_accepts_an_object_matching_the_protocol() -> None:
    parcels = iter([FlatRateParcel()])

    assert analyze_delivery_costs(parcels) == DeliveryCostSummary(
        average_by_city=(("Львів", 100.0),)
    )


def test_express_parcel_matches_detailed_protocol() -> None:
    parcel = ExpressParcel("P001", 2.5, "Львів", Status.IN_TRANSIT, 2)

    assert isinstance(parcel, DetailedParcel)


def test_csv_source_reads_utf8_and_closes_the_file(tmp_path: Path) -> None:
    source = tmp_path / "parcels.csv"
    content = "city\r\nЛьвів\r\n"
    source.write_bytes(content.encode("utf-8"))

    with CsvSource(source) as stream:
        assert stream.read() == content

    assert stream.closed


def test_csv_source_closes_the_file_after_an_exception(tmp_path: Path) -> None:
    source = tmp_path / "parcels.csv"
    source.write_text("city\nЛьвів\n", encoding="utf-8")

    with pytest.raises(RuntimeError, match="Помилка читання"), CsvSource(source) as stream:
        raise RuntimeError("Помилка читання")

    assert stream.closed
