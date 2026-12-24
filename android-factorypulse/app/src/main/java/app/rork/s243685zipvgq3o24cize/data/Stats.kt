package app.rork.s243685zipvgq3o24cize.data

import java.time.LocalDate
import kotlin.math.roundToInt

data class DayStats(
    val date: String,
    val target: Int = 0,
    val produced: Int = 0,
    val rejected: Int = 0,
    val downtimeMinutes: Int = 0,
    val pending: Int = 0,
) {
    val good: Int get() = (produced - rejected).coerceAtLeast(0)
    val efficiency: Int get() = if (target > 0) ((produced.toFloat() / target) * 100f).roundToInt() else 0
}

fun List<ProductionEntry>.statsForDate(date: String): DayStats = statsForRange(date, date)

/** Totals over an inclusive date range (ISO yyyy-MM-dd strings compare correctly). */
fun List<ProductionEntry>.statsForRange(from: String, to: String): DayStats {
    val rows = filter { it.entryDate >= from && it.entryDate <= to }
    return DayStats(
        date = if (from == to) from else "$from~$to",
        target = rows.sumOf { it.targetQty },
        produced = rows.sumOf { it.producedQty },
        rejected = rows.sumOf { it.rejectedQty },
        downtimeMinutes = rows.sumOf { it.downtimeMinutes },
        pending = rows.sumOf { it.pendingQty },
    )
}

fun List<ProductionEntry>.statsByDepartment(date: String): List<Pair<Department, DayStats>> =
    statsByDepartment(date, date)

fun List<ProductionEntry>.statsByDepartment(from: String, to: String): List<Pair<Department, DayStats>> {
    val rows = filter { it.entryDate >= from && it.entryDate <= to }
    return groupBy { it.departmentId }.mapNotNull { (deptId, deptRows) ->
        val dept = deptRows.firstOrNull()?.let { first ->
            Department(id = deptId, name = "", isDemo = first.isDemo)
        } ?: return@mapNotNull null
        dept to DayStats(
            date = if (from == to) from else "$from~$to",
            target = deptRows.sumOf { it.targetQty },
            produced = deptRows.sumOf { it.producedQty },
            rejected = deptRows.sumOf { it.rejectedQty },
            downtimeMinutes = deptRows.sumOf { it.downtimeMinutes },
            pending = deptRows.sumOf { it.pendingQty },
        )
    }
}

fun List<ProductionEntry>.last7Days(today: LocalDate): List<DayStats> {
    val fmt = java.time.format.DateTimeFormatter.ISO_LOCAL_DATE
    return (6 downTo 0).map { offset ->
        val date = today.minusDays(offset.toLong()).format(fmt)
        statsForDate(date)
    }
}

