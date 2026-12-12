import uuid
from datetime import datetime
from io import BytesIO

from reportlab.lib.colors import HexColor
from reportlab.lib.enums import TA_CENTER
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle
from reportlab.lib.units import cm
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.pdfgen import canvas
from reportlab.platypus import Paragraph, Spacer, Image, Frame

from app.core.upload_file import upload_file_from_buffer
from app.db.models import User, Project

# Определение цветовых значений
Brilliant = HexColor('#3888FC')
Cornflower = HexColor('#5E99FF')
Lavender = HexColor('#E6E8FF')
YellowBright = HexColor('#FFB02F')
VioletBlue = HexColor('#787ED2')
Rajah = HexColor('#FFBB61')

# Регистрация шрифтов для использования в PDF
pdfmetrics.registerFont(TTFont('Exo2 Bold', 'res/fonts/Exo2-Bold.ttf'))
pdfmetrics.registerFont(TTFont('Exo2 SemiBold', 'res/fonts/Exo2-SemiBold.ttf'))
pdfmetrics.registerFont(TTFont('Fira Sans', 'res/fonts/FiraSans-Regular.ttf'))


async def generate_certificate(user: User, project: Project) -> str:
    # Создание буфера для хранения PDF
    buffer = BytesIO()
    c = canvas.Canvas(buffer, pagesize=A4)
    width, height = A4

    # Заполнение фона сертификата
    c.setFillColor(Lavender)
    c.rect(0, 0, width, height, fill=1, stroke=0)

    # Добавление логотипа
    logo_path = "res/images/logo.png"
    try:
        original_width = 647
        original_height = 126

        # Преобразование размеров логотипа из дюймов в сантиметры
        width_cm = (original_width / 72) * 2.54
        height_cm = (original_height / 72) * 2.54

        max_logo_width = 15 * cm
        scale_factor = min(max_logo_width / width_cm, 15.0)

        scaled_width = width_cm * scale_factor
        scaled_height = height_cm * scale_factor

        # Центрирование логотипа
        x_position = (width - scaled_width) / 2
        y_position = height - 4 * cm - scaled_height

        logo = Image(logo_path, width=scaled_width, height=scaled_height)
        logo.drawOn(c, x_position, y_position)

    except Exception as e:
        print(f"Ошибка загрузки логотипа: {e}")

    # Определение стилей для текста сертификата
    styles = {
        'title': ParagraphStyle(
            name='Title',
            fontName='Exo2 Bold',
            fontSize=34,
            leading=42,
            textColor=VioletBlue,
            alignment=TA_CENTER,
            spaceAfter=14
        ),
        'name': ParagraphStyle(
            name='Name',
            fontName='Exo2 Bold',
            fontSize=32,
            leading=38,
            textColor=Brilliant,
            alignment=TA_CENTER,
            spaceAfter=8
        ),
        'subtitle': ParagraphStyle(
            name='Subtitle',
            fontName='Exo2 SemiBold',
            fontSize=16,
            leading=20,
            textColor=VioletBlue,
            alignment=TA_CENTER,
            spaceAfter=6
        ),
        'text': ParagraphStyle(
            name='Text',
            fontName='Fira Sans',
            fontSize=13,
            leading=17,
            textColor=HexColor('#444444'),
            alignment=TA_CENTER,
            spaceAfter=4
        ),
        'highlight': ParagraphStyle(
            name='Highlight',
            fontName='Exo2 SemiBold',
            fontSize=18,
            leading=22,
            textColor=YellowBright,
            alignment=TA_CENTER,
            spaceAfter=12
        )
    }

    # Получение дат начала и окончания проекта
    start_date = project.start_date.date()
    end_date = project.end_date.date()

    # Форматирование текста даты
    date_text = (
        f"Дата проведения: {start_date.strftime('%d.%m.%Y')}"
        if start_date == end_date
        else f"Период проведения: {start_date.strftime('%d.%m.%Y')} - {end_date.strftime('%d.%m.%Y')}"
    )

    # Содержимое сертификата
    content = [
        Spacer(1, 6 * cm),
        Paragraph("СЕРТИФИКАТ УЧАСТНИКА", styles['title']),
        Paragraph("Настоящим удостоверяется, что", styles['subtitle']),
        Spacer(1, 1.2 * cm),
        Paragraph(f"{user.name} {user.surname}", styles['name']),
        Spacer(1, 1.2 * cm),
        Paragraph("успешно принял(а) участие в", styles['subtitle']),
        Spacer(1, 0.4 * cm),
        Paragraph(f"«{project.title}»", styles['highlight']),
        Spacer(1, 0.6 * cm),
        Paragraph(f"Категория: {project.category.name}", styles['text']),
        Paragraph(date_text, styles['text']),
        Paragraph(f"Организатор: {project.organization.name}", styles['text']),
        Spacer(1, 2.5 * cm),
        Paragraph("Данный сертификат подтверждает добровольческое участие", styles['text']),
        Paragraph("и вклад в развитие социальных инициатив", styles['text']),
    ]

    # Создание рамки для содержимого сертификата
    frame = Frame(2.5 * cm, 2 * cm, width - 5 * cm, height - 4 * cm, showBoundary=0)
    frame.addFromList(content, c)

    # Добавление декоративных элементов в нижней части сертификата
    draw_footer_decorations(c, width)

    # Сохранение PDF в буфер
    c.save()

    buffer.seek(0)
    # Генерация уникального имени файла для сертификата
    file_name = f"certificates/{uuid.uuid4()}.pdf"
    # Загрузка файла на сервер
    file_url = await upload_file_from_buffer(buffer, file_name, "application/pdf")

    return file_url


def draw_footer_decorations(c, width):
    # Настройка шрифта и цвета для нижнего колонтитула
    c.setFont("Fira Sans", 10)
    c.setFillColor(VioletBlue)
    unique_id = str(uuid.uuid4()).upper()[:12]  # Генерация уникального идентификатора
    c.drawCentredString(width / 2, 3.8 * cm, f"Уникальный идентификатор: {unique_id}")

    issue_datetime = datetime.now()  # Получение текущей даты и времени

    # Названия месяцев для форматирования даты
    month_names = {
        1: "января", 2: "февраля", 3: "марта", 4: "апреля",
        5: "мая", 6: "июня", 7: "июля", 8: "августа",
        9: "сентября", 10: "октября", 11: "ноября", 12: "декабря"
    }

    # Форматирование даты и времени выдачи сертификата
    formatted_date = (
        f"{issue_datetime.day} "
        f"{month_names[issue_datetime.month]} "
        f"{issue_datetime.year} "
        f"{issue_datetime.strftime('%H:%M')}"
    )

    c.drawCentredString(width / 2, 2.5 * cm, f"Дата и время выдачи: {formatted_date}")
