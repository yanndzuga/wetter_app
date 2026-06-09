package com.example.wetter_app.repository;
import androidx.annotation.NonNull;

import com.example.wetter_app.api.OpenMeteoApi;
import com.example.wetter_app.model.DataModels.CityLocation;
import com.example.wetter_app.model.DataModels.GeocodingResponse;
import com.example.wetter_app.model.DataModels.WeatherResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Handles data operations. Orchestrates the 2-step API call (Geocoding -> Weather).
 */
public class WeatherRepository {

    private static final String GEOCODING_URL = "https://geocoding-api.open-meteo.com/v1/search";
    private static final String WEATHER_URL = "https://api.open-meteo.com/v1/forecast";

    private final OpenMeteoApi api;
    private Call<GeocodingResponse> currentGeoCall;
    private Call<WeatherResponse> currentWeatherCall;

    public interface WeatherCallback {
        void onSuccess(WeatherResponse weatherData, String resolvedCityName);
        void onError(String errorMessage);
    }

    public WeatherRepository() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://api.open-meteo.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        this.api = retrofit.create(OpenMeteoApi.class);
    }

    public void getWeatherData(String cityName, WeatherCallback callback) {
        // Cancel any ongoing requests to prevent UI glitches if user types fast
        cancelOngoingRequests();

        currentGeoCall = api.searchCity(GEOCODING_URL, cityName, 1);
        currentGeoCall.enqueue(new Callback<GeocodingResponse>() {
            @Override
            public void onResponse(@NonNull Call<GeocodingResponse> call, @NonNull Response<GeocodingResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    GeocodingResponse geoResponse = response.body();

                    if (geoResponse.getResults() != null && !geoResponse.getResults().isEmpty()) {
                        CityLocation location = geoResponse.getResults().get(0);
                        String fullName = location.getName() + ", " + location.getCountry();
                        fetchWeatherForCoordinates(location.getLatitude(), location.getLongitude(), fullName, callback);
                    } else {
                        callback.onError("City not found: " + cityName);
                    }
                } else {
                    callback.onError("Server error during geocoding.");
                }
            }

            @Override
            public void onFailure(@NonNull Call<GeocodingResponse> call, @NonNull Throwable t) {
                if (!call.isCanceled()) callback.onError("Network failure: " + t.getLocalizedMessage());
            }
        });
    }

    private void fetchWeatherForCoordinates(double lat, double lon, String fullName, WeatherCallback callback) {
        currentWeatherCall = api.getCurrentWeather(WEATHER_URL, lat, lon, true);
        currentWeatherCall.enqueue(new Callback<WeatherResponse>() {
            @Override
            public void onResponse(@NonNull Call<WeatherResponse> call, @NonNull Response<WeatherResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body(), fullName);
                } else {
                    callback.onError("Server error fetching weather.");
                }
            }

            @Override
            public void onFailure(@NonNull Call<WeatherResponse> call, @NonNull Throwable t) {
                if (!call.isCanceled()) callback.onError("Network failure: " + t.getLocalizedMessage());
            }
        });
    }

    /**
     * Prevents memory leaks by cancelling network calls when ViewModel is destroyed.
     */
    public void cancelOngoingRequests() {
        if (currentGeoCall != null && !currentGeoCall.isExecuted()) currentGeoCall.cancel();
        if (currentWeatherCall != null && !currentWeatherCall.isExecuted()) currentWeatherCall.cancel();
    }
}
