package com.example.util

import com.example.viewmodel.CrmUiState
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Generates a real Office Open XML (.xlsx) workbook containing all 8 CRM tables
 * as separate worksheets with styled headers and full UTF-8 Cyrillic support.
 */
object CrmExcelExporter {

    private data class SheetData(
        val name: String,
        val headers: List<String>,
        val rows: List<List<CellValue>>
    )

    private sealed class CellValue {
        data class Text(val value: String) : CellValue()
        data class Number(val value: Long) : CellValue()
    }

    fun exportToXlsx(uiState: CrmUiState, outputStream: OutputStream): Int {
        val sheets = listOf(
            SheetData(
                name = "Заявки",
                headers = listOf(
                    "ID", "Клиент", "Телефон", "Программа", "Цена (₽)",
                    "Тип оплаты", "Статус оплаты", "Локация / Турбаза",
                    "Специалист", "Дата", "Время", "Статус", "Создано"
                ),
                rows = uiState.bookings.map { b ->
                    listOf(
                        CellValue.Text(b.id),
                        CellValue.Text(b.clientName),
                        CellValue.Text(b.clientPhone.orEmpty()),
                        CellValue.Text(b.programName),
                        CellValue.Number(b.programPrice.toLong()),
                        CellValue.Text(b.paymentType.orEmpty()),
                        CellValue.Text(b.paymentStatus.orEmpty()),
                        CellValue.Text(b.locationCamp.orEmpty()),
                        CellValue.Text(b.specialistName.orEmpty()),
                        CellValue.Text(b.bookingDate.orEmpty()),
                        CellValue.Text(b.bookingTime.orEmpty()),
                        CellValue.Text(b.status.orEmpty()),
                        CellValue.Text(b.createdAt.orEmpty())
                    )
                }
            ),
            SheetData(
                name = "Клиенты",
                headers = listOf(
                    "ID", "ФИО", "Телефон", "Возраст", "Сегмент",
                    "Баллы теста", "Рекомендованный тариф",
                    "Дневник сна (%)", "Согласие 152-ФЗ", "Источник", "Создано"
                ),
                rows = uiState.clients.map { c ->
                    listOf(
                        CellValue.Text(c.id),
                        CellValue.Text(c.fullName),
                        CellValue.Text(c.phone.orEmpty()),
                        c.age?.let { CellValue.Number(it.toLong()) } ?: CellValue.Text(""),
                        CellValue.Text(c.segment.orEmpty()),
                        CellValue.Number((c.testScore ?: 0).toLong()),
                        CellValue.Text(c.recommendedTariff.orEmpty()),
                        CellValue.Number((c.sleepDiaryProgress ?: 0).toLong()),
                        CellValue.Text(if (c.pdnConsentSigned == true) "Да" else "Нет"),
                        CellValue.Text(c.source.orEmpty()),
                        CellValue.Text(c.createdAt.orEmpty())
                    )
                }
            ),
            SheetData(
                name = "Программы",
                headers = listOf(
                    "ID", "Название", "Описание", "Цена (₽)",
                    "Длительность", "Рассрочка 0%", "Активна", "Создано"
                ),
                rows = uiState.courses.map { c ->
                    listOf(
                        CellValue.Text(c.id),
                        CellValue.Text(c.title),
                        CellValue.Text(c.description.orEmpty()),
                        CellValue.Number(c.price.toLong()),
                        CellValue.Text(c.duration.orEmpty()),
                        CellValue.Text(if (c.hasInstallment0 == true) "Да" else "Нет"),
                        CellValue.Text(if (c.isActive == true) "Да" else "Нет"),
                        CellValue.Text(c.createdAt.orEmpty())
                    )
                }
            ),
            SheetData(
                name = "Товары_ВК",
                headers = listOf("ID", "Название", "Цена (₽)", "Описание", "Ссылка ВК", "В наличии"),
                rows = uiState.vkProducts.map { p ->
                    listOf(
                        CellValue.Text(p.id),
                        CellValue.Text(p.title),
                        CellValue.Number(p.price.toLong()),
                        CellValue.Text(p.description.orEmpty()),
                        CellValue.Text(p.vkUrl.orEmpty()),
                        CellValue.Text(if (p.inStock == true) "Да" else "Нет")
                    )
                }
            ),
            SheetData(
                name = "Расписание",
                headers = listOf("ID", "Специалист", "Дата", "Время", "Слот закрыт", "Примечание", "Создано"),
                rows = uiState.specialistSlots.map { s ->
                    listOf(
                        CellValue.Text(s.id),
                        CellValue.Text(s.specialistName),
                        CellValue.Text(s.slotDate),
                        CellValue.Text(s.slotTime),
                        CellValue.Text(if (s.isBlocked == true) "Да" else "Нет"),
                        CellValue.Text(s.note.orEmpty()),
                        CellValue.Text(s.createdAt.orEmpty())
                    )
                }
            ),
            SheetData(
                name = "Push_и_Эфиры",
                headers = listOf("ID", "Заголовок", "Сообщение", "Ссылка ВК", "Дата", "Время", "Сегмент", "Активно", "Создано"),
                rows = uiState.pushStreams.map { ps ->
                    listOf(
                        CellValue.Text(ps.id),
                        CellValue.Text(ps.title),
                        CellValue.Text(ps.message.orEmpty()),
                        CellValue.Text(ps.vkStreamUrl.orEmpty()),
                        CellValue.Text(ps.eventDate.orEmpty()),
                        CellValue.Text(ps.eventTime.orEmpty()),
                        CellValue.Text(ps.targetSegment.orEmpty()),
                        CellValue.Text(if (ps.isActive == true) "Да" else "Нет"),
                        CellValue.Text(ps.createdAt.orEmpty())
                    )
                }
            ),
            SheetData(
                name = "Отзывы",
                headers = listOf("ID", "Клиент", "Специалист", "Оценка", "Комментарий", "Опубликован", "Создано"),
                rows = uiState.reviews.map { r ->
                    listOf(
                        CellValue.Text(r.id),
                        CellValue.Text(r.clientName),
                        CellValue.Text(r.specialistName.orEmpty()),
                        CellValue.Number((r.rating ?: 5).toLong()),
                        CellValue.Text(r.comment.orEmpty()),
                        CellValue.Text(if (r.isPublished == true) "Да" else "Нет"),
                        CellValue.Text(r.createdAt.orEmpty())
                    )
                }
            ),
            SheetData(
                name = "Чат_поддержки",
                headers = listOf("ID", "ID клиента", "Клиент", "Отправитель", "Сообщение", "Прочитано", "Создано"),
                rows = uiState.supportMessages.map { m ->
                    listOf(
                        CellValue.Text(m.id),
                        CellValue.Text(m.clientId.orEmpty()),
                        CellValue.Text(m.clientName),
                        CellValue.Text(m.sender.orEmpty()),
                        CellValue.Text(m.message),
                        CellValue.Text(if (m.isRead == true) "Да" else "Нет"),
                        CellValue.Text(m.createdAt.orEmpty())
                    )
                }
            )
        )

        ZipOutputStream(outputStream).use { zip ->
            writeZipEntry(zip, "[Content_Types].xml", buildContentTypesXml(sheets.size))
            writeZipEntry(zip, "_rels/.rels", buildRootRelsXml())
            writeZipEntry(zip, "xl/workbook.xml", buildWorkbookXml(sheets))
            writeZipEntry(zip, "xl/_rels/workbook.xml.rels", buildWorkbookRelsXml(sheets.size))
            writeZipEntry(zip, "xl/styles.xml", buildStylesXml())
            sheets.forEachIndexed { index, sheet ->
                writeZipEntry(zip, "xl/worksheets/sheet${index + 1}.xml", buildSheetXml(sheet))
            }
        }

        return sheets.sumOf { it.rows.size }
    }

    private fun writeZipEntry(zip: ZipOutputStream, path: String, content: String) {
        zip.putNextEntry(ZipEntry(path))
        zip.write(content.toByteArray(Charsets.UTF_8))
        zip.closeEntry()
    }

    private fun buildContentTypesXml(sheetCount: Int): String = buildString {
        append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        append("""<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">""")
        append("""<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>""")
        append("""<Default Extension="xml" ContentType="application/xml"/>""")
        append("""<Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>""")
        append("""<Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>""")
        for (i in 1..sheetCount) {
            append("""<Override PartName="/xl/worksheets/sheet$i.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>""")
        }
        append("""</Types>""")
    }

    private fun buildRootRelsXml(): String =
        """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""" +
            """<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">""" +
            """<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>""" +
            """</Relationships>"""

    private fun buildWorkbookXml(sheets: List<SheetData>): String = buildString {
        append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        append("""<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">""")
        append("""<sheets>""")
        sheets.forEachIndexed { idx, sheet ->
            append("""<sheet name="${escapeXml(sheet.name)}" sheetId="${idx + 1}" r:id="rId${idx + 1}"/>""")
        }
        append("""</sheets></workbook>""")
    }

    private fun buildWorkbookRelsXml(sheetCount: Int): String = buildString {
        append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        append("""<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">""")
        for (i in 1..sheetCount) {
            append("""<Relationship Id="rId$i" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet$i.xml"/>""")
        }
        append("""<Relationship Id="rId${sheetCount + 1}" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>""")
        append("""</Relationships>""")
    }

    private fun buildStylesXml(): String =
        """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""" +
            """<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">""" +
            """<fonts count="2">""" +
            """<font><sz val="11"/><color rgb="FF2D2A32"/><name val="Calibri"/></font>""" +
            """<font><b/><sz val="11"/><color rgb="FFFFFFFF"/><name val="Calibri"/></font>""" +
            """</fonts>""" +
            """<fills count="3">""" +
            """<fill><patternFill patternType="none"/></fill>""" +
            """<fill><patternFill patternType="gray125"/></fill>""" +
            """<fill><patternFill patternType="solid"><fgColor rgb="FF7C6D9E"/><bgColor indexed="64"/></patternFill></fill>""" +
            """</fills>""" +
            """<borders count="1"><border><left/><right/><top/><bottom/><diagonal/></border></borders>""" +
            """<cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>""" +
            """<cellXfs count="2">""" +
            """<xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>""" +
            """<xf numFmtId="0" fontId="1" fillId="2" borderId="0" xfId="0" applyFont="1" applyFill="1"/>""" +
            """</cellXfs>""" +
            """</styleSheet>"""

    private fun buildSheetXml(sheet: SheetData): String = buildString {
        append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">""")
        append("""<cols>""")
        sheet.headers.forEachIndexed { colIdx, header ->
            val maxLen = maxOf(
                header.length,
                sheet.rows.maxOfOrNull { row ->
                    when (val cell = row.getOrNull(colIdx)) {
                        is CellValue.Text -> cell.value.length
                        is CellValue.Number -> cell.value.toString().length
                        null -> 0
                    }
                } ?: 0
            ).coerceIn(12, 46)
            append("""<col min="${colIdx + 1}" max="${colIdx + 1}" width="${maxLen + 4}" customWidth="1"/>""")
        }
        append("""</cols>""")
        append("""<sheetData>""")

        // Header Row (Row 1, style s="1")
        append("""<row r="1">""")
        sheet.headers.forEachIndexed { colIdx, header ->
            val ref = "${columnLetter(colIdx)}1"
            append("""<c r="$ref" s="1" t="inlineStr"><is><t>${escapeXml(header)}</t></is></c>""")
        }
        append("""</row>""")

        // Data Rows
        sheet.rows.forEachIndexed { rowIdx, cells ->
            val r = rowIdx + 2
            append("""<row r="$r">""")
            cells.forEachIndexed { colIdx, cell ->
                val ref = "${columnLetter(colIdx)}$r"
                when (cell) {
                    is CellValue.Number -> append("""<c r="$ref" t="n"><v>${cell.value}</v></c>""")
                    is CellValue.Text -> append("""<c r="$ref" t="inlineStr"><is><t>${escapeXml(cell.value)}</t></is></c>""")
                }
            }
            append("""</row>""")
        }

        append("""</sheetData></worksheet>""")
    }

    private fun columnLetter(index: Int): String {
        var n = index
        val sb = StringBuilder()
        while (n >= 0) {
            sb.insert(0, ('A'.code + (n % 26)).toChar())
            n = n / 26 - 1
        }
        return sb.toString()
    }

    private fun escapeXml(raw: String): String {
        val sb = StringBuilder(raw.length + 16)
        for (ch in raw) {
            when (ch) {
                '&' -> sb.append("&amp;")
                '<' -> sb.append("&lt;")
                '>' -> sb.append("&gt;")
                '"' -> sb.append("&quot;")
                '\'' -> sb.append("&apos;")
                else -> {
                    // Strip invalid XML 1.0 control chars
                    if (ch == '\t' || ch == '\n' || ch == '\r' || ch.code >= 0x20) {
                        sb.append(ch)
                    }
                }
            }
        }
        return sb.toString()
    }
}
