package com.example.wetter_app.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.wetter_app.model.DataModels.WeatherResponse;
import com.example.wetter_app.repository.WeatherRepository;
import com.example.wetter_app.util.Resource;

/**
 * Manages UI-related data in a lifecycle-conscious way.
 */
public class WeatherViewModel extends ViewModel {

    private final WeatherRepository repository;
    private final MutableLiveData<Resource<WeatherResponse>> weatherState = new MutableLiveData<>();
    private String lastResolvedCityName = "";

    public WeatherViewModel(WeatherRepository repository) {
        this.repository = repository;
    }

    public LiveData<Resource<WeatherResponse>> getWeatherState() {
        return weatherState;
    }

    public String getLastResolvedCityName() {
        return lastResolvedCityName;
    }

    public void fetchWeatherForCity(String cityName) {
        if (cityName == null || cityName.trim().isEmpty()) {
            weatherState.setValue(Resource.error("Please enter a valid city name.", null));
            return;
        }

        weatherState.setValue(Resource.loading(null));

        repository.getWeatherData(cityName, new WeatherRepository.WeatherCallback() {
            @Override
            public void onSuccess(WeatherResponse weatherData, String resolvedCityName) {
                lastResolvedCityName = resolvedCityName;
                weatherState.postValue(Resource.success(weatherData));
            }

            @Override
            public void onError(String errorMessage) {
                weatherState.postValue(Resource.error(errorMessage, null));
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        // Masterclass: Cleanup resources when ViewModel dies (e.g., app closed)
        repository.cancelOngoingRequests();
    }
}
