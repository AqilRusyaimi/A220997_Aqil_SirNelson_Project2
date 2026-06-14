package com.example.a220997_aqil_sirnelson_project2.ui.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a220997_aqil_sirnelson_project2.data.Report
import com.example.a220997_aqil_sirnelson_project2.data.ReportsRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class ReportUiState(
    val subject: String = "",
    val category: String = "",
    val description: String = "",
    val location: String = "",
    val date: String = "",
    val evidenceImage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class ReportViewModel(private val reportsRepository: ReportsRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()

    private val _currentUserId = MutableStateFlow<Int?>(null)

    val userReports: StateFlow<List<Report>> = _currentUserId
        .flatMapLatest { userId ->
            if (userId == null) flowOf(emptyList())
            else reportsRepository.getReportsByUserIdStream(userId)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun setUserId(userId: Int) {
        _currentUserId.value = userId
    }

    fun getUserReports(userId: Int): Flow<List<Report>> {
        return reportsRepository.getReportsByUserIdStream(userId)
    }

    fun setData(subject: String, category: String, description: String, location: String, evidenceImage: String? = null) {
        val formatter = SimpleDateFormat("E MMM d", Locale.getDefault())
        val date = formatter.format(Calendar.getInstance().time)
        _uiState.update {
            it.copy(
                subject = subject,
                category = category,
                description = description,
                location = location,
                date = date,
                evidenceImage = evidenceImage
            )
        }
    }

    fun resetReport() {
        _uiState.value = ReportUiState()
    }
}
