import argparse
import hashlib
import json
import shutil
import unicodedata
from pathlib import Path

import openpyxl

DOCUMENTS = [
    (0, "図面一覧機能", "Danh sách bản vẽ"),
    (0, "図面メモ", "Ghi chú bản vẽ"),
    (0, "手書き線機能", "Nét vẽ tay"),
    (1, "工事写真（電子納品含む）：写真機能", "Chụp và quản lý ảnh công trình"),
    (1, "工事写真一覧", "Danh sách ảnh công trình"),
    (1, "黒板メモ内編集機能", "Chỉnh sửa ghi chú bảng đen"),
    (2, "資料：アップロード", "Tải tài liệu lên"),
    (2, "資料：一覧・閲覧", "Danh sách và xem tài liệu"),
    (2, "未同期一覧機能", "Danh sách chưa đồng bộ"),
    (3, "標準チェックリスト機能", "Checklist tiêu chuẩn"),
    (3, "表示設定機能", "Cài đặt hiển thị"),
    (4, "選択機能", "Chức năng lựa chọn"),
    (4, "重複ログイン", "Đăng nhập đồng thời"),
]
HEADERS = ["ID", "No", "Đối tượng test", "Điều kiện tiên quyết", "Các bước test", "Quan điểm test", "Hạng mục xác nhận", "Kết quả mong đợi", "Ghi chú thiết kế"]


def normalize(value):
    text = str(value or "").split("/")[-1].replace("đ", "d").replace("Đ", "D")
    return "".join(character.lower() for character in unicodedata.normalize("NFKD", text) if character.isalnum())


def text(value):
    if value is None:
        return ""
    if isinstance(value, float) and value.is_integer():
        return str(int(value))
    return str(value)


def digest(file):
    return hashlib.sha256(file.read_bytes()).hexdigest()


def prepare(source, destination):
    destination.mkdir(parents=True, exist_ok=False)
    aliases = {normalize(header): position for position, header in enumerate(HEADERS)}
    aliases.update({normalize("Điều kiện tiền đề"): 3, normalize("Mục xác nhận"): 6})
    manifest = []
    for index, (project, topic, feature) in enumerate(DOCUMENTS):
        matches = list(source.glob("*(" + topic + ")*.xlsx"))
        if len(matches) != 1:
            raise ValueError("Expected exactly one source: " + topic)
        original = matches[0]
        workbook = openpyxl.load_workbook(original, data_only=False)
        sheet = workbook.active
        columns = {}
        for cell in sheet[1]:
            key = normalize(cell.value)
            if key in aliases:
                if aliases[key] in columns:
                    raise ValueError("Ambiguous header: " + original.name)
                columns[aliases[key]] = cell.column - 1
        if not all(position in columns for position in (0, 2, 4, 7)):
            raise ValueError("Missing source column: " + original.name)
        prepared = openpyxl.Workbook()
        output_sheet = prepared.active
        output_sheet.title = sheet.title
        output_sheet.append(HEADERS)
        seen = set()
        changes = []
        count = 0
        for source_row in list(sheet)[1:]:
            values = [text(source_row[columns[position]].value) if position in columns else "" for position in range(9)]
            if not any(value.strip() for value in values):
                continue
            if any(source_row[column].data_type == "f" for column in columns.values()):
                raise ValueError("Formula in a selected content column")
            original_id = values[0]
            candidate = original_id.strip()
            if not candidate:
                candidate = values[1].strip()
            if not candidate:
                raise ValueError("Missing both ID and No")
            if candidate.upper() in seen:
                candidate += "-R" + str(source_row[0].row)
            if candidate.upper() in seen:
                raise ValueError("Duplicate prepared ID")
            if candidate != original_id:
                changes.append({"cell": "A" + str(source_row[0].row), "before": original_id, "after": candidate})
            values[0] = candidate
            seen.add(candidate.upper())
            for position, value in enumerate(values, start=1):
                cell = output_sheet.cell(source_row[0].row, position, value)
                cell.data_type = "s"
            count += 1
        key = f"{index + 1:02d}"
        original_target = destination / (key + "-original.xlsx")
        prepared_target = destination / (key + "-prepared.xlsx")
        shutil.copyfile(original, original_target)
        prepared.save(prepared_target)
        manifest.append({"project": project, "feature": feature, "fileName": original.name, "sheet": sheet.title, "rows": count,
                         "original": original_target.name, "originalSha256": digest(original),
                         "prepared": prepared_target.name, "preparedSha256": digest(prepared_target), "identityAdjustments": changes})
        print(f"{key}: {count} cases, project {project + 1}, {len(changes)} ID adjustments")
    (destination / "manifest.json").write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print("TOTAL", sum(entry["rows"] for entry in manifest))


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Prepare immutable V47 fixtures; never overwrite a published migration's resources.")
    parser.add_argument("source", type=Path)
    parser.add_argument("destination", type=Path)
    arguments = parser.parse_args()
    prepare(arguments.source, arguments.destination)
