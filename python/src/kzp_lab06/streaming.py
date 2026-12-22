"""Потоковий аналіз доставлення посилок."""

from collections.abc import Callable
from contextlib import closing
from itertools import islice
from pathlib import Path

from .loader import iter_parcels
from .models import Parcel, Status


def analyze_stream(
    path: str | Path,
    status: Status | str = Status.IN_TRANSIT,
    batch_size: int = 1024,
    on_match: Callable[[Parcel], None] | None = None,
) -> dict[str, object]:
    """Обчислити підсумки CSV порціями й передати відібрані записи."""
    if batch_size <= 0:
        raise ValueError("Розмір порції має бути додатним")

    status = Status(status)
    count = 0
    filtered_count = 0
    by_city: dict[str, int] = {}
    average_weight = 0.0
    longest: Parcel | None = None

    with closing(iter_parcels(path)) as parcels:
        while batch := list(islice(parcels, batch_size)):
            for parcel in batch:
                count += 1
                by_city[parcel.city] = by_city.get(parcel.city, 0) + 1
                average_weight += (parcel.weight - average_weight) / count

                if parcel.status == status:
                    filtered_count += 1
                    if on_match is not None:
                        on_match(parcel)

                if longest is None or parcel.days > longest.days:
                    longest = parcel

    return {
        "count": count,
        "status": status,
        "filtered_count": filtered_count,
        "by_city": by_city,
        "cities": set(by_city),
        "average_weight": average_weight,
        "longest": longest,
    }
