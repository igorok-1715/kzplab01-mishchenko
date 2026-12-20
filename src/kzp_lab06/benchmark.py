"""Порівняння звичайного й потокового аналізу великого CSV."""

import csv
import gc
import tracemalloc
from collections.abc import Callable
from itertools import cycle, islice
from pathlib import Path
from statistics import median
from tempfile import TemporaryDirectory
from time import perf_counter

from .analysis import analyze_parcels
from .loader import FIELDS, load_parcels
from .streaming import analyze_stream

ROW_COUNT = 100_000


def generate_csv(target: Path) -> None:
    """Створити великий CSV із контрольних даних та унікальних номерів."""
    examples = load_parcels("data/input.csv")
    if not examples:
        raise ValueError("Контрольний CSV не містить посилок")

    with target.open("w", encoding="utf-8", newline="") as output:
        writer = csv.writer(output)
        writer.writerow(FIELDS)
        for number, parcel in enumerate(islice(cycle(examples), ROW_COUNT), start=1):
            writer.writerow(
                (f"B{number:09d}", parcel.weight, parcel.city, parcel.status, parcel.days)
            )


def analyze_regular(path: Path) -> dict[str, object]:
    """Запустити звичайний аналіз і повернути зіставні підсумки."""
    result = analyze_parcels(load_parcels(path))
    filtered = result.pop("filtered")
    result["filtered_count"] = len(filtered)
    return result


def measure(
    operation: Callable[[], dict[str, object]],
) -> tuple[dict[str, object], float, float]:
    """Виміряти медіанний час і пік виділень Python окремими запусками."""
    times = []
    for _ in range(3):
        gc.collect()
        start = perf_counter()
        operation()
        times.append(perf_counter() - start)

    gc.collect()
    tracemalloc.start()
    try:
        result = operation()
        peak_mib = tracemalloc.get_traced_memory()[1] / 1024**2
    finally:
        tracemalloc.stop()

    return result, median(times), peak_mib


def main() -> int:
    """Порівняти два режими на тому самому CSV."""
    with TemporaryDirectory() as directory:
        path = Path(directory) / "large.csv"
        generate_csv(path)
        regular, regular_time, regular_peak = measure(lambda: analyze_regular(path))
        streaming, stream_time, stream_peak = measure(lambda: analyze_stream(path))

    equal = regular == streaming
    print(f"Записів: {ROW_COUNT:,}")
    print(f"Звичайний: {regular_time:.3f} с, пік {regular_peak:.2f} МіБ")
    print(f"Потоковий: {stream_time:.3f} с, пік {stream_peak:.2f} МіБ")
    print(f"Підсумки збігаються: {equal}")
    return 0 if equal else 1


if __name__ == "__main__":
    raise SystemExit(main())
