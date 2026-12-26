"""Моделі посилок для варіанта №15."""

from dataclasses import dataclass
from enum import StrEnum


class Status(StrEnum):
    """Допустимі статуси доставлення."""

    UNKNOWN = "unknown"
    CREATED = "created"
    IN_TRANSIT = "in_transit"
    DELIVERED = "delivered"


@dataclass(init=False, slots=True)
class Parcel:
    """Базова модель посилки з перевіркою терміну доставки."""

    tracking: str
    weight: float
    city: str
    status: Status
    _days: int

    def __init__(self, tracking: str, weight: float, city: str, status: Status, days: int) -> None:
        self.tracking = tracking
        self.weight = weight
        self.city = city
        self.status = status
        self.days = days

    @property
    def days(self) -> int:
        """Повернути термін доставки в днях."""
        return self._days

    @days.setter
    def days(self, value: int) -> None:
        if not isinstance(value, int) or isinstance(value, bool) or value < 0:
            raise ValueError("Термін доставки має бути невід’ємним цілим числом")
        self._days = value

    def delivery_cost(self) -> int:
        """Повернути вартість доставки за тарифом конкретного підтипу."""
        raise NotImplementedError


class RegularParcel(Parcel):
    """Посилка зі стандартним тарифом."""

    __slots__ = ()

    def delivery_cost(self) -> int:
        """Повернути вартість стандартної доставки в гривнях."""
        return 50 + 10 * max(0, 5 - self.days)


class ExpressParcel(Parcel):
    """Посилка з експрес-тарифом."""

    __slots__ = ()

    def delivery_cost(self) -> int:
        """Повернути вартість експрес-доставки в гривнях."""
        return 90 + 15 * max(0, 5 - self.days)


@dataclass(frozen=True, slots=True)
class DeliveryCostSummary:
    """Середня вартість доставки за містами у стабільному порядку."""

    average_by_city: tuple[tuple[str, float], ...]
