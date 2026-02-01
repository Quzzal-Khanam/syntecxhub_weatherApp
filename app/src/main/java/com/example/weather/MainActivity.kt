package com.example.weather

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.weather.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: WeatherViewModel by viewModels()
    private val API_KEY = "32cdcc3e28497978dba07dd1c6ff6028"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Listen for Search Button clicks
        binding.btnSearch.setOnClickListener {
            val city = binding.etCity.text.toString().trim()
            if (city.isNotEmpty()) {
                viewModel.fetchWeather(city, API_KEY)
            } else {
                Toast.makeText(this, "Please enter a city name", Toast.LENGTH_SHORT).show()
            }
        }

        // 2. Observe the Weather Data from ViewModel
        viewModel.weatherData.observe(this) { weather ->
            weather?.let {
                binding.tvCityName.text = it.cityName
                binding.tvTemp.text = "${it.main.temp.toInt()}°C"
                binding.tvDescription.text = it.weather[0].description.replaceFirstChar { it.uppercase() }

                val iconCode = it.weather[0].icon
                val iconUrl = "https://openweathermap.org/img/wn/$iconCode@4x.png"

                Glide.with(this)
                    .load(iconUrl)
                    .into(binding.ivWeatherIcon)
            }
        }

        // 3. Observe Error Messages
        viewModel.errorMessage.observe(this) { message ->
            message?.let {
                Toast.makeText(this, it, Toast.LENGTH_LONG).show()
            }
        }

        // 4. NEW: Observe the Loading State
        viewModel.isLoading.observe(this) { isLoading ->
            if (isLoading) {
                binding.progressBar.visibility = View.VISIBLE
                // Optionally hide old data while loading new data
                binding.ivWeatherIcon.visibility = View.INVISIBLE
                binding.tvTemp.visibility = View.INVISIBLE
            } else {
                binding.progressBar.visibility = View.GONE
                binding.ivWeatherIcon.visibility = View.VISIBLE
                binding.tvTemp.visibility = View.VISIBLE
            }
        }
    }
}