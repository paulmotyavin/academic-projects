import logging

# Настройка базовой конфигурации логирования
logging.basicConfig(
    level=logging.INFO,  # Уровень логирования (INFO и выше)
    format="%(asctime)s - %(name)s - %(levelname)s - %(message)s"  # Формат сообщения
)

# Создание логгера с именем текущего модуля
logger = logging.getLogger(__name__)  # Получение логгера для текущего модуля
