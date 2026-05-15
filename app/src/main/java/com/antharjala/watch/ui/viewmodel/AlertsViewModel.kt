package com.antharjala.watch.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antharjala.watch.data.model.BorewellEntry
import com.antharjala.watch.data.repository.BorewellRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class AlertsViewModel @Inject constructor(
    private val repository: BorewellRepository
) : ViewModel() {

    val alerts: StateFlow<List<BorewellEntry>> = repository.getAllEntries()
        .map { entries ->
            // Filter and sort alerts by severity and recency
            entries.sortedWith(
                compareBy<BorewellEntry> { it.status != "Critical Zone" }
                    .thenBy { it.status != "Medium Zone" }
                    .thenBy { -it.createdAt }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun getSeverity(status: String): String {
        return when (status) {
            "Critical Zone" -> "high"
            "Medium Zone" -> "medium"
            else -> "low"
        }
    }
}
