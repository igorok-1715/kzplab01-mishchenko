"""Запуск аналізу посилок із командного рядка."""

import argparse
import sys
from pathlib import Path

from .analysis import analyze_parcels
from .errors import DataError
from .loader import load_parcels
from .models import Status
from .report import write_report


def main(argv: list[str] | None = None) -> int:
    """Прочитати CSV, записати звіт і повернути код завершення."""
    parser = argparse.ArgumentParser(description="Аналіз доставлення посилок, варіант №15")
    parser.add_argument("input_csv", type=Path, help="Шлях до вхідного CSV")
    parser.add_argument("output_report", type=Path, help="Шлях до файла звіту")
    parser.add_argument("--status", choices=list(Status), default=Status.IN_TRANSIT)
    args = parser.parse_args(argv)

    source = args.input_csv
    target = args.output_report

    try:
        if source.resolve() == target.resolve() or (
            source.exists() and target.exists() and source.samefile(target)
        ):
            print("Помилка: CSV і файл звіту мають бути різними.", file=sys.stderr)
            return 2

        parcels = load_parcels(source)
        result = analyze_parcels(parcels, status=args.status)
        write_report(result, target)
    except (DataError, OSError) as error:
        print(f"Помилка: {error}", file=sys.stderr)
        return 2

    print(f"Звіт збережено: {target}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
