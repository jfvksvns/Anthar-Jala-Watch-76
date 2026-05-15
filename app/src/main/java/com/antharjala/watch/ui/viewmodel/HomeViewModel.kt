package com.antharjala.watch.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antharjala.watch.data.model.BorewellEntry
import com.antharjala.watch.data.model.WaterStatus
import com.antharjala.watch.data.preferences.PreferencesManager
import com.antharjala.watch.data.repository.BorewellRepository
import com.antharjala.watch.domain.service.WaterStatusService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: BorewellRepository,
    private val waterStatusService: WaterStatusService,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _latestStatus = MutableLiveData<WaterStatus?>()
    val latestStatus: LiveData<WaterStatus?> = _latestStatus

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    fun submitBorewellEntry(depth: Double, yield: Double, soilType: String, lat: Double, lng: Double) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val user = preferencesManager.getUser()
                val status = waterStatusService.getStatus(yield)
                val alert = waterStatusService.buildAlert(depth, yield, status.zone)

                val entry = BorewellEntry(
                    depth = depth,
                    yield = yield,
                    soilType = soilType,
                    latitude = lat,
                    longitude = lng,
                    status = status.zone,
                    alert = alert,
                    userName = user?.name ?: "",
                    userMobile = user?.mobile ?: ""
                )

                repository.insertEntry(entry)
                _latestStatus.value = status
                _errorMessage.value = null
                preferencesManager.setLastLocation(lat, lng)
            } catch (e: Exception) {
                _errorMessage.value = "Failed to save entry: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearStatus() {
        _latestStatus.value = null
    }
}
