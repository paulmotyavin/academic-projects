import asyncio
from contextlib import asynccontextmanager

from fastapi import FastAPI, UploadFile, File, HTTPException
from fastapi.responses import Response
from starlette.middleware.cors import CORSMiddleware
from strawberry.fastapi import GraphQLRouter

from app.core.expiry import smart_scheduler
from app.core.storage import generate_presigned_url
from app.core.upload_file import upload_file
from app.graphql.schema import schema


@asynccontextmanager
async def lifespan(app: FastAPI):
    # Запуск фоновой задачи для планировщика
    task = asyncio.create_task(smart_scheduler())
    yield
    task.cancel()  # Отмена задачи при завершении приложения
    try:
        await task  # Ожидание завершения задачи
    except asyncio.CancelledError:
        pass

# Создание экземпляра FastAPI с кастомным контекстом жизни
app = FastAPI(title="DobroDel", lifespan=lifespan)

@app.post("/upload")
async def upload_file_endpoint(file: UploadFile = File(...)):
    # Эндпоинт для загрузки файла
    try:
        file_url = await upload_file(file)  # Загрузка файла
        return Response(content=file_url, media_type="text/plain")  # Возврат URL загруженного файла

    except HTTPException as http_error:
        raise http_error  # Повторное возбуждение HTTP ошибок
    except Exception as e:
        raise HTTPException(status_code=500, detail="File upload failed")  # Обработка других ошибок

@app.get("/get-apk-url")
async def get_apk_url():
    # Эндпоинт для получения URL APK
    try:
        object_name = "other/dobrodel_v1.apk"  # Имя объекта в хранилище
        download_url = generate_presigned_url(object_name)  # Генерация предустановленного URL
        return Response(
            content=download_url,
            media_type="text/plain"  # Возврат URL
        )
    except HTTPException as he:
        raise he  # Повторное возбуждение HTTP ошибок
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))  # Обработка других ошибок

# Настройка CORS
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],  # Разрешение всех источников
    allow_methods=["*"],   # Разрешение всех методов
    allow_headers=["*"],   # Разрешение всех заголовков
    allow_credentials=True,
    expose_headers=["Content-Disposition"]  # Экспонирование заголовка
)

# Настройка маршрутизатора GraphQL
graphql_app = GraphQLRouter(schema)
app.include_router(graphql_app, prefix="/graphql")  # Включение маршрутизатора в приложение

if __name__ == "__main__":
    import uvicorn
    # Запуск приложения с помощью Uvicorn
    uvicorn.run(
        "main:app",
        host="0.0.0.0",  # Доступность для всех IP
        port=8000,
        log_level="info"  # Уровень логирования
    )
