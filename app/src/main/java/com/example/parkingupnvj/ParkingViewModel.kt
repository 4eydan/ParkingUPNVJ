package com.example.parkingupnvj

import android.app.Application
import androidx.lifecycle.*
import kotlinx.coroutines.*

class ParkingViewModel(app: Application) : AndroidViewModel(app) {
    val areaId = MutableLiveData<String>()
    val failed = MutableLiveData<Boolean>()
    var zone = 0
    private var loading = false

    fun load(name: String) {
        if (loading || areaId.value != null) return
        loading = true
        viewModelScope.launch {
            try {
                areaId.value = withContext(Dispatchers.IO) {
                    ParkingCore.ensureArea(AppDatabase.getInstance(getApplication<Application>()), name).id
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                failed.value = true
            } finally {
                loading = false
            }
        }
    }
}
