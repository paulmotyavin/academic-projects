import logging
import sys
from loguru import logger


class InterceptHandler(logging.Handler):
    """
    Обработчик для перехвата логов стандартного модуля logging
    и их перенаправления в loguru.
    """
    def emit(self, record):
        """
        Выполняет логику обработки логов.

        :param record: Запись лога, содержащая информацию о событии.
        """
        try:
            level = logger.level(record.levelname).name  # Получение уровня логирования из loguru
        except ValueError:
            level = record.levelno  # Если уровень не найден, используем числовой уровень

        frame, depth = logging.currentframe(), 2  # Получение текущего кадра и установка глубины
        while frame.f_code.co_filename == logging.__file__:
            frame = frame.f_back  # Переход к предыдущему кадру
            depth += 1  # Увеличение глубины для корректного отображения в логах

        # Логирование сообщения с учетом глубины и информации об исключениях
        logger.opt(depth=depth, exception=record.exc_info).log(level, record.getMessage())


# Настройка базового конфигуратора для стандартного модуля logging
logging.basicConfig(handlers=[InterceptHandler()], level=20)  # Установка обработчика и уровня логирования

# Убираем вывод значений локальных переменных при ошибках.
logger.remove()
logger.add(sys.stderr, level="INFO", diagnose=False)
