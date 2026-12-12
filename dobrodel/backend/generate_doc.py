import os
import math


def get_file_description(filepath):
    try:
        with open(filepath, 'r', encoding='utf-8') as f:
            for line in f:
                stripped_line = line.strip()
                if stripped_line.startswith('# Описание:'):
                    return stripped_line.split('# Описание:')[1].strip()
            return "Описание отсутствует"
    except Exception as e:
        return f"Ошибка чтения файла: {e}"


def main():
    directory = '.'  # Текущая директория
    all_files = os.listdir(directory)
    py_files = sorted(
        [f for f in all_files
         if f.endswith('.py') and os.path.isfile(os.path.join(directory, f))]
    )

    data = []
    for idx, filename in enumerate(py_files, start=1):
        filepath = os.path.join(directory, filename)
        size_bytes = os.path.getsize(filepath)
        size_kb = math.ceil(size_bytes / 1024)  # Округление вверх
        line_count = 0

        with open(filepath, 'r', encoding='utf-8') as f:
            line_count = sum(1 for _ in f)

        description = get_file_description(filepath)
        data.append({
            'num': idx,
            'filename': filename,
            'description': description,
            'line_count': line_count,
            'size_kb': f"{size_kb} КБ"
        })

    # Формирование таблицы
    print("Приложение API")
    headers = ["№", "Название", "Описание", "Количество строк", "Размер файла в Кб"]
    print("\t".join(headers))
    print("1\t2\t3\t4\t5")  # Разделитель
    for item in data:
        print(f"{item['num']}\t{item['filename']}\t{item['description']}\t{item['line_count']}\t{item['size_kb']}")


if __name__ == "__main__":
    main()