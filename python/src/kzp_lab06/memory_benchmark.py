"""Порівняння пам’яті словників та об’єктів посилок."""

import gc
import tracemalloc
from collections.abc import Callable, Sequence
from itertools import cycle, islice
from pathlib import Path

from .loader import load_parcels
from .models import Parcel, Status

RECORD_COUNT = 100_000
BYTES_PER_MIB = 1024**2

ParcelRow = tuple[str, float, str, Status, int, type[Parcel]]


def build_dictionaries(rows: list[ParcelRow]) -> list[dict[str, object]]:
    """Створити список посилок у вигляді словників."""
    return [
        {
            "tracking": tracking,
            "weight": weight,
            "city": city,
            "status": status,
            "days": days,
        }
        for tracking, weight, city, status, days, _ in rows
    ]


def build_objects(rows: list[ParcelRow]) -> list[Parcel]:
    """Створити список посилок відповідних підтипів."""
    return [
        parcel_type(tracking, weight, city, status, days)
        for tracking, weight, city, status, days, parcel_type in rows
    ]


def measure_peak(build: Callable[[], Sequence[object]]) -> tuple[int, int]:
    """Повернути кількість записів і пік виділеної пам’яті в байтах."""
    gc.collect()
    tracemalloc.start()

    try:
        records = build()
        _, peak_bytes = tracemalloc.get_traced_memory()
        return len(records), peak_bytes
    finally:
        tracemalloc.stop()


def main() -> None:
    """Порівняти моделі на однакових вхідних даних."""
    source = load_parcels(Path("data/input.csv"))
    if not source:
        raise ValueError("Для бенчмарку потрібен CSV із посилками")

    rows: list[ParcelRow] = [
        (
            f"BENCH-{index:06d}",
            parcel.weight,
            parcel.city,
            parcel.status,
            parcel.days,
            type(parcel),
        )
        for index, parcel in enumerate(islice(cycle(source), RECORD_COUNT), start=1)
    ]

    dict_count, dict_peak = measure_peak(lambda: build_dictionaries(rows))
    object_count, object_peak = measure_peak(lambda: build_objects(rows))

    print(f"Словники: {dict_count:,} записів, пік {dict_peak / BYTES_PER_MIB:.2f} MiB")
    print(f"Об’єкти: {object_count:,} записів, пік {object_peak / BYTES_PER_MIB:.2f} MiB")
    print(f"Зменшення піку для об’єктів: {(1 - object_peak / dict_peak) * 100:.2f}%")


if __name__ == "__main__":
    main()
