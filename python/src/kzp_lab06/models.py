"""Моделі посилок для варіанта №15."""

from dataclasses import dataclass
from enum import StrEnum
from typing import Protocol, runtime_checkable


class Status(StrEnum):
    """Допустимі статуси доставлення."""

    UNKNOWN = "unknown"
    CREATED = "created"
    IN_TRANSIT = "in_transit"
    DELIVERED = "delivered"


@dataclass(init=False, slots=True, eq=False, repr=False)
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

    def __str__(self) -> str:
        """Повернути короткий опис посилки."""
        return f"{self.tracking} — {self.city}, {self.days} дн."

    def __repr__(self) -> str:
        """Повернути представлення посилки з усіма її полями."""
        return (
            f"{type(self).__name__}(tracking={self.tracking!r}, "
            f"weight={self.weight!r}, city={self.city!r}, "
            f"status=Status.{self.status.name}, days={self.days})"
        )

    def __eq__(self, other: object) -> bool:
        """Порівняти поля посилок одного класу."""
        if not isinstance(other, Parcel) or self.__class__ is not other.__class__:
            return NotImplemented
        return (
            self.tracking == other.tracking
            and self.weight == other.weight
            and self.city == other.city
            and self.status == other.status
            and self.days == other.days
        )

    def sort_key(self) -> tuple[str, int, str]:
        """Повернути ключ сортування за містом, терміном і номером посилки."""
        return self.city.casefold(), self.days, self.tracking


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


class PricedParcel(Protocol):
    """Описує дані, потрібні для розрахунку вартості доставки."""

    @property
    def city(self) -> str:
        """Повернути місто доставки."""
        ...

    def delivery_cost(self) -> int:
        """Повернути вартість доставки в гривнях."""
        ...


@runtime_checkable
class DetailedParcel(PricedParcel, Protocol):
    """Доповнює базовий протокол даними для детального звіту."""

    @property
    def tracking(self) -> str:
        """Повернути номер відстеження."""
        ...

    @property
    def weight(self) -> float:
        """Повернути вагу в кілограмах."""
        ...

    @property
    def status(self) -> Status:
        """Повернути статус посилки."""
        ...

    @property
    def days(self) -> int:
        """Повернути термін доставки в днях."""
        ...
