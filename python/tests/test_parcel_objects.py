from pathlib import Path

from kzp_lab06.analysis import analyze_delivery_costs
from kzp_lab06.loader import load_parcels
from kzp_lab06.models import DeliveryCostSummary, ExpressParcel, Parcel, RegularParcel, Status


def test_parcel_string_and_repr() -> None:
    parcel = ExpressParcel("P001", 2.5, "Львів", Status.IN_TRANSIT, 2)

    assert str(parcel) == "P001 — Львів, 2 дн."
    assert repr(parcel) == (
        "ExpressParcel(tracking='P001', weight=2.5, city='Львів', status=Status.IN_TRANSIT, days=2)"
    )


def test_parcel_equality_checks_fields_and_subtype() -> None:
    parcel = RegularParcel("P001", 2.5, "Львів", Status.IN_TRANSIT, 3)
    same = RegularParcel("P001", 2.5, "Львів", Status.IN_TRANSIT, 3)
    other_days = RegularParcel("P001", 2.5, "Львів", Status.IN_TRANSIT, 4)
    other_subtype = ExpressParcel("P001", 2.5, "Львів", Status.IN_TRANSIT, 3)

    assert parcel == same
    assert parcel != other_days
    assert parcel != other_subtype


def test_sort_key_orders_by_city_then_days_then_tracking() -> None:
    parcels = [
        RegularParcel("P004", 2.5, "Одеса", Status.CREATED, 3),
        RegularParcel("P003", 2.5, "Львів", Status.CREATED, 3),
        ExpressParcel("P002", 2.5, "Львів", Status.CREATED, 2),
        ExpressParcel("P001", 2.5, "Львів", Status.CREATED, 2),
    ]

    ordered = sorted(parcels, key=Parcel.sort_key)

    assert [parcel.tracking for parcel in ordered] == ["P001", "P002", "P003", "P004"]


def test_csv_loads_both_subtypes_at_delivery_boundary(tmp_path: Path) -> None:
    source = tmp_path / "parcels.csv"
    source.write_text(
        "tracking,weight,city,status,days\nP001,2.5,Львів,in_transit,2\nP002,1.0,Львів,created,3\n",
        encoding="utf-8",
    )

    parcels = load_parcels(source)

    assert len(parcels) == 2
    assert isinstance(parcels[0], ExpressParcel)
    assert isinstance(parcels[1], RegularParcel)
    assert analyze_delivery_costs(parcels) == DeliveryCostSummary(
        average_by_city=(("Львів", 102.5),)
    )
