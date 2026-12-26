"""Контекстний менеджер для читання CSV."""

from pathlib import Path
from types import TracebackType
from typing import TextIO


class CsvSource:
    """Відкриває CSV у UTF-8 і закриває його під час виходу з with."""

    def __init__(self, path: str | Path) -> None:
        self.path = Path(path)
        self._stream: TextIO | None = None

    def __enter__(self) -> TextIO:
        if self._stream is not None:
            raise RuntimeError("CSV уже відкрито цим контекстним менеджером")

        self._stream = self.path.open("r", encoding="utf-8", newline="")
        return self._stream

    def __exit__(
        self,
        exc_type: type[BaseException] | None,
        exc_value: BaseException | None,
        traceback: TracebackType | None,
    ) -> None:
        stream = self._stream
        self._stream = None
        if stream is not None:
            stream.close()
