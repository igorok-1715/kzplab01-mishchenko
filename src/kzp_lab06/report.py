"""Формування та запис звіту про доставлення посилок."""

from collections.abc import Mapping
from pathlib import Path
from typing import Any


def format_report(result: Mapping[str, Any]) -> str:
    """Сформувати текст звіту з результатів аналізу."""
    filtered = result["filtered"]
    longest = result["longest"]
    cities = ", ".join(sorted(result["cities"])) or "немає даних"

    lines = [
        "ЗВІТ ПРО ДОСТАВЛЕННЯ ПОСИЛОК",
        "Лабораторна робота №6. Варіант №15",
        "",
        f"Усього посилок: {result['count']}",
        f"Середня вага: {result['average_weight']:.2f} кг",
        f"Посилок зі статусом {result['status']}: {len(filtered)}",
        f"Номери: {', '.join(parcel.tracking for parcel in filtered) or 'немає'}",
        f"Унікальні міста: {cities}",
        "",
        "Кількість посилок за містами:",
    ]

    by_city = result["by_city"]
    if by_city:
        lines.extend(f"  {city}: {count}" for city, count in sorted(by_city.items()))
    else:
        lines.append("  Немає даних")

    if longest is None:
        lines.append("\nНайдовша доставка: немає даних")
    else:
        lines.append(
            f"\nНайдовша доставка: {longest.tracking} — {longest.days} дн. "
            f"({longest.city})"
        )

    return "\n".join(lines) + "\n"


def write_report(result: Mapping[str, Any], path: str | Path) -> None:
    """Записати звіт у файл із кодуванням UTF-8."""
    target = Path(path)
    target.parent.mkdir(parents=True, exist_ok=True)
    with target.open("w", encoding="utf-8", newline="\n") as file:
        file.write(format_report(result))