from kzp_lab06.analysis import analyze_parcels
from kzp_lab06.models import Parcel, Status


def test_analyze_parcels():
    parcels = [
        Parcel("P001", 2.0, "Львів", Status.IN_TRANSIT, 2),
        Parcel("P002", 4.0, "Київ", Status.DELIVERED, 7),
        Parcel("P003", 6.0, "Львів", Status.IN_TRANSIT, 3),
    ]

    result = analyze_parcels(parcels)

    assert [parcel.tracking for parcel in result["filtered"]] == ["P001", "P003"]
    assert result["by_city"] == {"Львів": 2, "Київ": 1}
    assert result["cities"] == {"Львів", "Київ"}
    assert result["average_weight"] == 4.0
    assert result["longest"] == parcels[1]


def test_empty_analysis():
    result = analyze_parcels([])

    assert result["filtered"] == []
    assert result["by_city"] == {}
    assert result["cities"] == set()
    assert result["average_weight"] == 0.0
    assert result["longest"] is None


def test_select_and_rename_metrics():
    parcels = [Parcel("P001", 2.0, "Львів", Status.DELIVERED, 3)]

    result = analyze_parcels(
        parcels,
        "filtered",
        "count",
        status=Status.DELIVERED,
        count="total",
    )

    assert result == {"filtered": parcels, "total": 1}
