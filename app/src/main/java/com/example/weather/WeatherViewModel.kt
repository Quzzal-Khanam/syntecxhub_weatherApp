package com.example.weather

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class WeatherViewModel : ViewModel() {

    // Internal mutable data to update values
    private val _weatherData = MutableLiveData<WeatherResponse?>()
    // External immutable data for the Activity to observe
    val weatherData: LiveData<WeatherResponse?> get() = _weatherData

    // LiveData for Error Messages
    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> get() = _errorMessage

    // NEW: LiveData to track loading state
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    fun fetchWeather(city: String, apiKey: String) {
        // Set loading to true before starting the network call
        _isLoading.value = true

        viewModelScope.launch {
            try {
                val response = RetrofitInstance.api.getWeather(city, apiKey)

                if (response.isSuccessful) {
                    _weatherData.postValue(response.body())
                    _errorMessage.postValue(null)
                } else {
                    _errorMessage.postValue("City not found. Please check spelling.")
                }
            } catch (e: Exception) {
                _errorMessage.postValue("Check your internet connection.")
            } finally {
                // This runs no matter what (success or error) to hide the spinner
                _isLoading.postValue(false)
            }
        }
    }
}