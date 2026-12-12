import os
import re

import requests
from fastapi import HTTPException


async def send_sms_code(phone: str, code: str):
    sms_key = os.getenv("SMS_KEY")
    if not sms_key:
        raise HTTPException(status_code=503, detail="SMS service is not configured")

    # Очистка номера телефона от ненужных символов
    cleaned_phone = re.sub(r'\D', '', phone)

    # URL для отправки SMS через API
    url = "https://admin.p1sms.ru/apiSms/create"
    headers = {
        "Content-Type": "application/json",  # Указываем тип контента
        "Accept": "application/json"          # Указываем ожидаемый тип ответа
    }

    # Формирование полезной нагрузки для запроса
    payload = {
        "apiKey": sms_key,
        "sms": [
            {
                "channel": "telegram_auth",  # Канал отправки SMS
                "phone": cleaned_phone,       # Очищенный номер телефона
                "text": f"Код подтверждения: {code}",  # Сообщение с кодом подтверждения
                "sender": "VIRTA"             # Имя отправителя
            }
        ]
    }

    try:
        # Отправка POST-запроса на указанный URL
        response = requests.post(url, json=payload, headers=headers, timeout=10)
        response.raise_for_status()  # Проверка на наличие ошибок в ответе
        result = response.json()      # Преобразование ответа в JSON

        # Проверка статуса отправки SMS
        if result.get("status") != "success":
            raise HTTPException(
                status_code=400,
                detail=f"SMS sending failed: {result.get('message', 'Unknown error')}"
            )

        # Проверка статуса доставки каждого SMS
        for sms in result.get("data", []):
            if sms.get("status") != "sent":
                raise HTTPException(
                    status_code=500,
                    detail=f"SMS delivery failed for phone {sms.get('phone')}"
                )

    except requests.exceptions.RequestException as e:
        # Обработка ошибок соединения с SMS-сервисом
        raise HTTPException(
            status_code=503,
            detail=f"SMS service connection error: {str(e)}"
        )
    except ValueError:
        # Обработка ошибок при преобразовании ответа в JSON
        raise HTTPException(
            status_code=500,
            detail="Invalid JSON response from SMS service"
        )
    except Exception as e:
        # Обработка неожиданных ошибок
        raise HTTPException(
            status_code=500,
            detail=f"Unexpected error: {str(e)}"
        )
