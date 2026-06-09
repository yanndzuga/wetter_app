package com.example.wetter_app.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * Encapsulates Data Transfer Objects (DTOs) for the Open-Meteo API.
 */
public class DataModels {

    public static class GeocodingResponse {
        @SerializedName("results")
        private List<CityLocation> results;
        public List<CityLocation> getResults() { return results; }
    }

    public static class CityLocation {
        @SerializedName("name")
        private String name;
        @SerializedName("country")
        private String country;
        @SerializedName("latitude")
        private double latitude;
        @SerializedName("longitude")
        private double longitude;

        public String getName() { return name; }
        public String getCountry() { return country; }
        public double getLatitude() { return latitude; }
        public double getLongitude() { return longitude; }
    }

    public static class WeatherResponse {
        @SerializedName("current_weather")
        private CurrentWeather currentWeather;
        public CurrentWeather getCurrentWeather() { return currentWeather; }
    }

    public static class CurrentWeather {
        @SerializedName("temperature")
        private double temperature;
        @SerializedName("windspeed")
        private double windspeed;
        @SerializedName("weathercode")
        private int weatherCode;

        public double getTemperature() { return temperature; }
        public double getWindspeed() { return windspeed; }
        public int getWeatherCode() { return weatherCode; }
    }
}