"""Читання та перевірка CSV з посилками."""

import csv
import math
import sqlite3
from collections.abc import Iterator
from contextlib import closing
from pathlib import Path
from tempfile import TemporaryDirectory

from .errors import DataError
from .models import ExpressParcel, Parcel, RegularParcel, Status

FIELDS = ("tracking", "weight", "city", "status", "days")
EXPRESS_MAX_DAYS = 2


def parse_row(row: dict[str | None, str | list[str] | None]) -> Parcel:
    """Перетворити рядок CSV на стандартну або експрес-посилку."""
    if None in row:
        raise ValueError("Зайве значення в рядку")

    values: dict[str, str] = {}
    for field in FIELDS:
        value = row.get(field)
        if not isinstance(value, str) or not value.strip():
            raise ValueError(f"Поле {field} порожнє або відсутнє")
        values[field] = value.strip()

    weight = float(values["weight"])
    if not math.isfinite(weight) or weight <= 0:
        raise ValueError("Вага має бути додатним скінченним числом")

    days = int(values["days"])
    if days < 0:
        raise ValueError("Кількість днів не може бути від’ємною")

    parcel_class = ExpressParcel if days <= EXPRESS_MAX_DAYS else RegularParcel
    return parcel_class(
        tracking=values["tracking"],
        weight=weight,
        city=values["city"],
        status=Status(values["status"].lower()),
        days=days,
    )


def iter_parcels(path: str | Path) -> Iterator[Parcel]:
    """Читати й перевіряти посилки по одній."""
    line = 1

    try:
        with (
            Path(path).open("r", encoding="utf-8", newline="") as source,
            TemporaryDirectory() as temp_dir,
            closing(sqlite3.connect(Path(temp_dir) / "tracking.sqlite")) as index,
        ):
            index.execute("PRAGMA cache_size = -1024")
            index.execute("CREATE TABLE seen (tracking TEXT PRIMARY KEY) WITHOUT ROWID")

            reader = csv.DictReader(source, strict=True)
            headers = reader.fieldnames
            if headers is None or len(headers) != len(FIELDS) or set(headers) != set(FIELDS):
                raise DataError(f"Очікуються стовпці: {', '.join(FIELDS)}", line=1)

            for row in reader:
                line = reader.line_num
                try:
                    parcel = parse_row(row)
                    index.execute("INSERT INTO seen VALUES (?)", (parcel.tracking,))
                except sqlite3.IntegrityError as error:
                    raise DataError(
                        f"Повторний номер посилки: {parcel.tracking}", line=line
                    ) from error
                except ValueError as error:
                    raise DataError(str(error), line=line) from error

                yield parcel
    except csv.Error as error:
        raise DataError(f"Пошкоджений CSV: {error}", line=line + 1) from error
    except (OSError, UnicodeError, sqlite3.Error) as error:
        raise DataError(f"Не вдалося прочитати дані: {error}") from error


def load_parcels(path: str | Path) -> list[Parcel]:
    """Завантажити всі посилки у список для звичайного режиму."""
    return list(iter_parcels(path))
