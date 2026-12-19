"""Читання та перевірка CSV з посилками."""

import csv
import math
from pathlib import Path

from .errors import DataError
from .models import Parcel, Status

FIELDS = ("tracking", "weight", "city", "status", "days")


def parse_row(row: dict[str, str | None]) -> Parcel:
    """Перетворити один рядок CSV на об’єкт Parcel."""
    if None in row:
        raise ValueError("Зайве значення в рядку")

    values = {}
    for field in FIELDS:
        value = row.get(field)
        if value is None or not value.strip():
            raise ValueError(f"Поле {field} порожнє або відсутнє")
        values[field] = value.strip()

    weight = float(values["weight"])
    if not math.isfinite(weight) or weight <= 0:
        raise ValueError("Вага має бути додатним скінченним числом")

    days = int(values["days"])
    if days < 0:
        raise ValueError("Кількість днів не може бути від’ємною")

    return Parcel(
        tracking=values["tracking"],
        weight=weight,
        city=values["city"],
        status=Status(values["status"].lower()),
        days=days,
    )


def load_parcels(path: str | Path) -> list[Parcel]:
    """Прочитати CSV і повернути список перевірених посилок."""
    parcels: list[Parcel] = []
    seen: set[str] = set()
    line = 1

    try:
        with Path(path).open("r", encoding="utf-8", newline="") as source:
            reader = csv.DictReader(source, strict=True)
            headers = reader.fieldnames
            if headers is None or len(headers) != len(FIELDS) or set(headers) != set(FIELDS):
                raise DataError(f"Очікуються стовпці: {', '.join(FIELDS)}", line=1)

            for row in reader:
                line = reader.line_num
                try:
                    parcel = parse_row(row)
                    if parcel.tracking in seen:
                        raise ValueError(f"Повторний номер посилки: {parcel.tracking}")
                except ValueError as error:
                    raise DataError(str(error), line=line) from error

                seen.add(parcel.tracking)
                parcels.append(parcel)
    except csv.Error as error:
        raise DataError(f"Пошкоджений CSV: {error}", line=line + 1) from error
    except (OSError, UnicodeError) as error:
        raise DataError(f"Не вдалося прочитати файл: {error}") from error

    return parcels
