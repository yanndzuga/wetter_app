package com.example.wetter_app.ui;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.wetter_app.R;
import com.example.wetter_app.model.DataModels.WeatherResponse;
import com.example.wetter_app.repository.WeatherRepository;
import com.example.wetter_app.viewmodel.WeatherViewModel;
import com.example.wetter_app.viewmodel.WeatherViewModelFactory;

/**
 * Controller for the UI. Observes state and updates views.
 */
public class MainActivity extends AppCompatActivity {

    private WeatherViewModel viewModel;

    private EditText etCityInput;
    private Button btnSearch;
    private ProgressBar progressBar;
    private LinearLayout weatherContainer;
    private TextView tvCityNameDisplay;
    private TextView tvTemperature;
    private TextView tvWindSpeed;
    private TextView tvWeatherConditionEmoji;
    private TextView tvConditionText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupViewModel();
        setupObservers();

        btnSearch.setOnClickListener(v -> {
            String city = etCityInput.getText().toString();
            hideKeyboard();
            viewModel.fetchWeatherForCity(city);
        });
    }

    private void initViews() {
        etCityInput = findViewById(R.id.et_city_input);
        btnSearch = findViewById(R.id.btn_search);
        progressBar = findViewById(R.id.progress_bar);
        weatherContainer = findViewById(R.id.weather_container);
        tvCityNameDisplay = findViewById(R.id.tv_city_name_display);
        tvTemperature = findViewById(R.id.tv_temperature);
        tvWindSpeed = findViewById(R.id.tv_wind_speed);
        tvWeatherConditionEmoji = findViewById(R.id.tv_weather_condition);
        tvConditionText = findViewById(R.id.tv_condition_text);
    }

    private void setupViewModel() {
        WeatherRepository repository = new WeatherRepository();
        WeatherViewModelFactory factory = new WeatherViewModelFactory(repository);
        viewModel = new ViewModelProvider(this, factory).get(WeatherViewModel.class);
    }

    private void setupObservers() {
        viewModel.getWeatherState().observe(this, resource -> {
            switch (resource.status) {
                case LOADING:
                    showLoading();
                    break;
                case SUCCESS:
                    showSuccess(resource.data, viewModel.getLastResolvedCityName());
                    break;
                case ERROR:
                    showError(resource.message);
                    break;
            }
        });
    }

    private void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
        weatherContainer.setVisibility(View.GONE);
        btnSearch.setEnabled(false);
    }

    private void showSuccess(WeatherResponse data, String cityName) {
        progressBar.setVisibility(View.GONE);
        weatherContainer.setVisibility(View.VISIBLE);
        btnSearch.setEnabled(true);

        if (data != null && data.getCurrentWeather() != null) {
            tvCityNameDisplay.setText(cityName);
            tvTemperature.setText(data.getCurrentWeather().getTemperature() + " °C");
            tvWindSpeed.setText("Wind: " + data.getCurrentWeather().getWindspeed() + " km/h");

            int code = data.getCurrentWeather().getWeatherCode();
            tvWeatherConditionEmoji.setText(getWeatherEmoji(code));
            tvConditionText.setText(getWeatherDescription(code));
        }
    }

    private void showError(String message) {
        progressBar.setVisibility(View.GONE);
        weatherContainer.setVisibility(View.GONE);
        btnSearch.setEnabled(true);
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private void hideKeyboard() {
        View view = this.getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    /** Helper to map WMO code to Emoji */
    private String getWeatherEmoji(int code) {
        if (code == 0) return "☀️";
        if (code >= 1 && code <= 3) return "⛅";
        if (code >= 45 && code <= 48) return "🌫️";
        if (code >= 51 && code <= 67) return "🌧️";
        if (code >= 71 && code <= 77) return "❄️";
        if (code >= 95) return "⛈️";
        return "❓";
    }

    /** Helper to map WMO code to Text */
    private String getWeatherDescription(int code) {
        if (code == 0) return "Clear sky";
        if (code >= 1 && code <= 3) return "Partly cloudy";
        if (code >= 45 && code <= 48) return "Fog";
        if (code >= 51 && code <= 67) return "Rain / Drizzle";
        if (code >= 71 && code <= 77) return "Snowfall";
        if (code >= 95) return "Thunderstorm";
        return "Unknown Weather";
    }
}