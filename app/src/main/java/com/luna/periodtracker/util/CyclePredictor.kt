package com.luna.periodtracker.util

import com.luna.periodtracker.data.db.CycleEntity
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

data class PredictionResult(
    val nextPeriodStart: LocalDate?,
    val ovulationDate: LocalDate?,
    val fertileStart: LocalDate?,
    val fertileEnd: LocalDate?,
    val averageCycleLength: Int,
    val averagePeriodLength: Int,
    val cycleVariability: Double, // standard deviation
    val confidence: ConfidenceLevel,
    val currentCycleDay: Int?,
    val daysUntilNextPeriod: Int?,
    val phase: CyclePhase,
    val message: String
)

enum class ConfidenceLevel {
    HIGH, MEDIUM, LOW, INSUFFICIENT
}

enum class CyclePhase {
    MENSTRUATION, FOLLICULAR, OVULATION, LUTEAL, UNKNOWN
}

object CyclePredictor {

    fun predict(
        cycles: List<CycleEntity>,
        today: LocalDate = LocalDate.now(),
        lutealPhaseDays: Int = 14
    ): PredictionResult {
        if (cycles.isEmpty()) {
            return PredictionResult(
                nextPeriodStart = null,
                ovulationDate = null,
                fertileStart = null,
                fertileEnd = null,
                averageCycleLength = 28,
                averagePeriodLength = 5,
                cycleVariability = 0.0,
                confidence = ConfidenceLevel.INSUFFICIENT,
                currentCycleDay = null,
                daysUntilNextPeriod = null,
                phase = CyclePhase.UNKNOWN,
                message = "Chưa có đủ dữ liệu chu kỳ. Hãy ghi nhận ít nhất 1-2 chu kỳ để dự đoán chính xác hơn."
            )
        }

        // Sort by start date ascending
        val sorted = cycles.sortedBy { it.startDate }
        val lengths = mutableListOf<Int>()
        val periodLengths = mutableListOf<Int>()

        for (i in 0 until sorted.size - 1) {
            val start = LocalDate.parse(sorted[i].startDate)
            val nextStart = LocalDate.parse(sorted[i + 1].startDate)
            val len = ChronoUnit.DAYS.between(start, nextStart).toInt()
            if (len in 15..60) lengths.add(len)
        }
        sorted.forEach { c ->
            c.periodLength?.let { if (it in 1..15) periodLengths.add(it) }
            // or from endDate
            if (c.endDate != null) {
                val s = LocalDate.parse(c.startDate)
                val e = LocalDate.parse(c.endDate)
                val pl = ChronoUnit.DAYS.between(s, e).toInt() + 1
                if (pl in 1..15) periodLengths.add(pl)
            }
        }

        val avgCycle = if (lengths.isNotEmpty()) lengths.average().roundToInt() else 28
        val avgPeriod = if (periodLengths.isNotEmpty()) periodLengths.average().roundToInt() else 5
        val variability = if (lengths.size >= 2) {
            val mean = lengths.average()
            sqrt(lengths.map { (it - mean) * (it - mean) }.average())
        } else 0.0

        val confidence = when {
            lengths.size < 2 -> ConfidenceLevel.INSUFFICIENT
            variability > 7 -> ConfidenceLevel.LOW
            variability > 4 -> ConfidenceLevel.MEDIUM
            else -> ConfidenceLevel.HIGH
        }

        val lastCycle = sorted.last()
        val lastStart = LocalDate.parse(lastCycle.startDate)
        val currentDay = ChronoUnit.DAYS.between(lastStart, today).toInt() + 1

        val nextPeriod = lastStart.plusDays(avgCycle.toLong())
        val daysUntil = ChronoUnit.DAYS.between(today, nextPeriod).toInt()

        // Ovulation approx = next period - luteal
        val ovulation = nextPeriod.minusDays(lutealPhaseDays.toLong())
        val fertileStart = ovulation.minusDays(5)
        val fertileEnd = ovulation.plusDays(1)

        val phase = when {
            currentDay in 1..avgPeriod -> CyclePhase.MENSTRUATION
            today.isBefore(ovulation.minusDays(1)) -> CyclePhase.FOLLICULAR
            today == ovulation || (today.isAfter(ovulation.minusDays(1)) && today.isBefore(ovulation.plusDays(2))) -> CyclePhase.OVULATION
            today.isAfter(ovulation) -> CyclePhase.LUTEAL
            else -> CyclePhase.UNKNOWN
        }

        val confMsg = when (confidence) {
            ConfidenceLevel.HIGH -> "Độ tin cậy cao (chu kỳ ổn định)"
            ConfidenceLevel.MEDIUM -> "Độ tin cậy trung bình"
            ConfidenceLevel.LOW -> "Độ tin cậy thấp (chu kỳ không đều). Dự đoán có thể sai lệch."
            ConfidenceLevel.INSUFFICIENT -> "Dữ liệu chưa đủ để dự đoán chính xác"
        }

        return PredictionResult(
            nextPeriodStart = nextPeriod,
            ovulationDate = ovulation,
            fertileStart = fertileStart,
            fertileEnd = fertileEnd,
            averageCycleLength = avgCycle,
            averagePeriodLength = avgPeriod,
            cycleVariability = variability,
            confidence = confidence,
            currentCycleDay = if (currentDay > 0 && currentDay <= avgCycle + 10) currentDay else null,
            daysUntilNextPeriod = daysUntil,
            phase = phase,
            message = confMsg
        )
    }

    fun getDayInfo(
        date: LocalDate,
        prediction: PredictionResult,
        cycles: List<CycleEntity>
    ): DayInfo {
        // Check if period day
        var isPeriod = false
        var flow = ""
        for (c in cycles) {
            val start = LocalDate.parse(c.startDate)
            val end = if (c.endDate != null) LocalDate.parse(c.endDate) else start.plusDays((c.periodLength ?: 5) - 1L)
            if (!date.isBefore(start) && !date.isAfter(end)) {
                isPeriod = true
                flow = c.flowLevel
                break
            }
        }

        val isOvulation = prediction.ovulationDate == date
        val isFertile = prediction.fertileStart != null && prediction.fertileEnd != null &&
                !date.isBefore(prediction.fertileStart) && !date.isAfter(prediction.fertileEnd)

        val riskLevel = when {
            isPeriod -> RiskLevel.PERIOD
            isOvulation -> RiskLevel.HIGH
            isFertile -> RiskLevel.HIGH
            prediction.nextPeriodStart != null && ChronoUnit.DAYS.between(date, prediction.nextPeriodStart) in 1..3 -> RiskLevel.MEDIUM
            else -> RiskLevel.LOWER
        }

        val phaseDesc = when {
            isPeriod -> "Ngày hành kinh"
            isOvulation -> "Ngày dự đoán rụng trứng"
            isFertile -> "Khoảng thời gian có khả năng thụ thai cao hơn"
            riskLevel == RiskLevel.LOWER -> "Ước tính nguy cơ thấp hơn (không phải an toàn tuyệt đối)"
            else -> "Ngày trong chu kỳ"
        }

        return DayInfo(
            date = date,
            isPeriod = isPeriod,
            flowLevel = flow,
            isOvulationPredicted = isOvulation,
            isFertileWindow = isFertile,
            riskLevel = riskLevel,
            phaseDescription = phaseDesc,
            explanation = buildExplanation(isPeriod, isOvulation, isFertile, prediction.confidence),
            confidence = prediction.confidence
        )
    }

    private fun buildExplanation(
        isPeriod: Boolean,
        isOvu: Boolean,
        isFertile: Boolean,
        conf: ConfidenceLevel
    ): String {
        val base = when {
            isPeriod -> "Đây là ngày trong kỳ hành kinh dựa trên dữ liệu bạn đã ghi nhận."
            isOvu -> "Ngày này được ước tính là ngày rụng trứng dựa trên độ dài chu kỳ trung bình và giai đoạn hoàng thể khoảng 14 ngày."
            isFertile -> "Khoảng thời gian trước và quanh ngày rụng trứng có khả năng thụ thai cao hơn vì tinh trùng có thể sống tới ~5 ngày và trứng sống khoảng 12-24 giờ."
            else -> "Ngày này nằm ngoài khoảng dự đoán có khả năng thụ thai cao. Tuy nhiên đây không phải ngày an toàn tuyệt đối."
        }
        val confNote = when (conf) {
            ConfidenceLevel.LOW, ConfidenceLevel.INSUFFICIENT -> " Lưu ý: độ tin cậy dự đoán hiện tại thấp do dữ liệu hạn chế hoặc chu kỳ không đều."
            else -> ""
        }
        return base + confNote + " Phương pháp này không thay thế biện pháp tránh thai đáng tin cậy."
    }
}

enum class RiskLevel {
    PERIOD, HIGH, MEDIUM, LOWER
}

data class DayInfo(
    val date: LocalDate,
    val isPeriod: Boolean,
    val flowLevel: String,
    val isOvulationPredicted: Boolean,
    val isFertileWindow: Boolean,
    val riskLevel: RiskLevel,
    val phaseDescription: String,
    val explanation: String,
    val confidence: ConfidenceLevel
)
