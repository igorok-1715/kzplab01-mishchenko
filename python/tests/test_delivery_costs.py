from dataclasses import FrozenInstanceError

import pytest

from kzp_lab06.analysis import analyze_delivery_costs
from kzp_lab06.models import DeliveryCostSummary, ExpressParcel, Parcel, RegularParcel, Status


def test_parcel_types_apply_their_own_tariffs():
    regular = RegularParcel("P001", 2.5, "Львів", Status.IN_TRANSIT, 3)
    express = ExpressParcel("P006", 6.0, "Львів", Status.IN_TRANSIT, 3)

    assert isinstance(regular, Parcel)
    assert isinstance(express, Parcel)
    assert regular.delivery_cost() == 70
    assert express.delivery_cost() == 120


def test_days_rejects_negative_value_and_keeps_previous_value():
    parcel = RegularParcel("P001", 2.5, "Львів", Status.IN_TRANSIT, 3)
    parcel.days = 2

    with pytest.raises(ValueError, match="Термін доставки"):
        parcel.days = -1

    assert parcel.days == 2
    assert parcel.delivery_cost() == 80


def test_delivery_cost_summary_is_immutable_and_compares_by_value():
    summary = DeliveryCostSummary(average_by_city=(("Львів", 95.0),))

    assert summary == DeliveryCostSummary(average_by_city=(("Львів", 95.0),))

    with pytest.raises(FrozenInstanceError):
        summary.average_by_city = ()


def test_delivery_costs_are_averaged_by_city():
    parcels = [
        RegularParcel("P003", 0.8, "Одеса", Status.IN_TRANSIT, 3),
        RegularParcel("P001", 2.5, "Львів", Status.IN_TRANSIT, 2),
        ExpressParcel("P006", 6.0, "Львів", Status.IN_TRANSIT, 7),
    ]

    assert analyze_delivery_costs(parcels) == DeliveryCostSummary(
        average_by_city=(("Львів", 85.0), ("Одеса", 70.0))
    )


def test_delivery_costs_return_empty_summary_for_empty_input():
    assert analyze_delivery_costs([]) == DeliveryCostSummary(average_by_city=())
