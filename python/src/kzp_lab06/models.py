"""Модель посилки для варіанта №15."""

from dataclasses import dataclass
from enum import StrEnum


class Status(StrEnum):
    """Допустимі статуси доставлення."""

    UNKNOWN = "unknown"
    CREATED = "created"
    IN_TRANSIT = "in_transit"
    DELIVERED = "delivered"


@dataclass(frozen=True, slots=True)
class Parcel:
    """Один запис про посилку."""

    tracking: str
    weight: float
    city: str
    status: Status
    days: int
