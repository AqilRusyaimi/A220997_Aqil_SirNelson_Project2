package com.example.a220997_aqil_sirnelson_project2.ui.report

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.a220997_aqil_sirnelson_project2.data.Report
import com.example.a220997_aqil_sirnelson_project2.data.ReportsRepository
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ReportEntryViewModel(private val reportsRepository: ReportsRepository) : ViewModel() {

    /**
     * Holds current item ui state
     */
    var reportUiState by mutableStateOf(ReportEntryUiState())
        private set

    /**
     * Updates the [reportUiState] with the value provided in the argument. This method also triggers
     * a validation for input values.
     */
    fun updateUiState(reportDetails: ReportDetails) {
        reportUiState = ReportEntryUiState(
            reportDetails = reportDetails,
            isEntryValid = validateInput(reportDetails)
        )
    }

    private fun validateInput(uiState: ReportDetails = reportUiState.reportDetails): Boolean {
        return with(uiState) {
            subject.isNotBlank() && category.isNotBlank() && description.isNotBlank() && location.isNotBlank()
        }
    }

    suspend fun saveReport(userId: Int = 0) {
        if (validateInput()) {
            reportsRepository.insertReport(reportUiState.reportDetails.toItem(userId))
        }
    }

    suspend fun updateReport(userId: Int = 0) {
        if (validateInput()) {
            reportsRepository.updateReport(reportUiState.reportDetails.toItem(userId))
        }
    }

    suspend fun deleteReport(report: Report) {
        reportsRepository.deleteReport(report)
    }
}

data class ReportEntryUiState(
    val reportDetails: ReportDetails = ReportDetails(),
    val isEntryValid: Boolean = false
)

data class ReportDetails(
    val id: Int = 0,
    val subject: String = "",
    val category: String = "",
    val description: String = "",
    val location: String = "",
    val date: String = "",
    val evidenceImage: String? = null
)

fun ReportDetails.toItem(userId: Int = 0): Report {
    val formatter = SimpleDateFormat("E MMM d", Locale.getDefault())
    val calendar = Calendar.getInstance()

    return Report(
        id = id,
        userId = userId,
        subject = subject,
        category = category,
        description = description,
        location = location,
        date = formatter.format(calendar.time),
        evidenceImage = evidenceImage
    )
}

/**
 * Extension function to convert [Report] to [ReportEntryUiState]
 */
fun Report.toItemUiState(isEntryValid: Boolean = false): ReportEntryUiState = ReportEntryUiState(
    reportDetails = this.toReportDetails(),
    isEntryValid = isEntryValid
)

/**
 * Extension function to convert [Report] to [ReportDetails]
 */
fun Report.toReportDetails(): ReportDetails = ReportDetails(
    id = id,
    subject = subject,
    category = category,
    description = description,
    location = location,
    date = date,
    evidenceImage = evidenceImage
)
