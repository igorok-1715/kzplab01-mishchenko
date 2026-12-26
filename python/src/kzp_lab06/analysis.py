"""Аналіз доставлення посилок для варіанта №15."""

from collections.abc import Iterable

from .models import DeliveryCostSummary, Parcel, PricedParcel, Status


def analyze_parcels(
    parcels: list[Parcel],
    *metrics: str,
    status: Status | str = Status.IN_TRANSIT,
    **labels: str,
) -> dict[str, object]:
    """Обчислити підсумки, вибрати показники та за потреби перейменувати їх."""
    status = Status(status)
    filtered = [parcel for parcel in parcels if parcel.status == status]
    cities = {parcel.city for parcel in parcels}

    by_city: dict[str, int] = {}
    average_weight = 0.0
    for count, parcel in enumerate(parcels, start=1):
        by_city[parcel.city] = by_city.get(parcel.city, 0) + 1
        average_weight += (parcel.weight - average_weight) / count

    longest = max(parcels, key=lambda parcel: parcel.days, default=None)
    results = {
        "count": len(parcels),
        "status": status,
        "filtered": filtered,
        "by_city": by_city,
        "cities": cities,
        "average_weight": average_weight,
        "longest": longest,
    }

    selected = metrics or tuple(results)
    result: dict[str, object] = {}

    if set(labels) - set(selected):
        raise ValueError("Підпис можна задати лише для вибраного показника")

    for metric in selected:
        if metric not in results:
            raise ValueError(f"Невідомий показник: {metric}")
        label = labels.get(metric, metric)
        if label in result:
            raise ValueError(f"Повторна назва показника: {label}")
        result[label] = results[metric]

    return result


def analyze_delivery_costs(parcels: Iterable[PricedParcel]) -> DeliveryCostSummary:
    """Обчислити середню вартість доставки для кожного міста."""
    totals: dict[str, tuple[int, int]] = {}

    for parcel in parcels:
        total, count = totals.get(parcel.city, (0, 0))
        totals[parcel.city] = (total + parcel.delivery_cost(), count + 1)

    return DeliveryCostSummary(
        average_by_city=tuple(
            (city, total / count) for city, (total, count) in sorted(totals.items())
        )
    )
