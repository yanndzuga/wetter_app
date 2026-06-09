package com.example.wetter_app.api;

import com.example.wetter_app.model.DataModels.GeocodingResponse;
import com.example.wetter_app.model.DataModels.WeatherResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;
import retrofit2.http.Url;


    /**
     * Defines REST API endpoints. We use @Url because the Open-Meteo API
     * uses different subdomains for Geocoding and Weather Data.
     */
    public interface OpenMeteoApi {

        @GET
        Call<GeocodingResponse> searchCity(
                @Url String url,
                @Query("name") String cityName,
                @Query("count") int count
        );

        @GET
        Call<WeatherResponse> getCurrentWeather(
                @Url String url,
                @Query("latitude") double latitude,
                @Query("longitude") double longitude,
                @Query("current_weather") boolean requestCurrentWeather
        );
    }

