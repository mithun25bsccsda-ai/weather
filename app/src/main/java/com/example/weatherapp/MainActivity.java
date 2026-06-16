package com.example.weatherapp;

import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private static final String API_KEY = "8bab7f1d80b06a167c6b25195f0d8f71";
    
    private EditText city;
    private TextView txtcity, txttemp, txtCondition, txtHumidity, txtPressure, txtWind;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        city = findViewById(R.id.city);
        Button btn = findViewById(R.id.btn);
        txtcity = findViewById(R.id.txtcity);
        txttemp = findViewById(R.id.txttemp);
        txtCondition = findViewById(R.id.txtCondition);
        txtHumidity = findViewById(R.id.txtHumidity);
        txtPressure = findViewById(R.id.txtPressure);
        txtWind = findViewById(R.id.txtWind);

        btn.setOnClickListener(v -> {
            String cityName = city.getText().toString().trim();
            if (cityName.isEmpty()) {
                Toast.makeText(MainActivity.this, getString(R.string.error_city_empty), Toast.LENGTH_SHORT).show();
            } else {
                getWeatherInfo(cityName);
            }
        });
    }

    private void getWeatherInfo(String cityName) {
        String encodedCity;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                encodedCity = URLEncoder.encode(cityName, StandardCharsets.UTF_8.name());
            } else {
                encodedCity = URLEncoder.encode(cityName, "UTF-8");
            }
        } catch (UnsupportedEncodingException e) {
            Log.e(TAG, "Encoding error", e);
            encodedCity = cityName;
        }

        String url = "https://api.openweathermap.org/data/2.5/weather?q=" + encodedCity + "&appid=" + API_KEY + "&units=metric";

        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        String name = response.getString("name");
                        txtcity.setText(getString(R.string.weather_city, name));

                        JSONObject main = response.getJSONObject("main");
                        double temp = main.getDouble("temp");
                        txttemp.setText(getString(R.string.weather_temp, temp));

                        int humidity = main.getInt("humidity");
                        txtHumidity.setText(getString(R.string.weather_humidity, humidity));

                        int pressure = main.getInt("pressure");
                        txtPressure.setText(getString(R.string.weather_pressure, pressure));

                        JSONArray weatherArray = response.getJSONArray("weather");
                        if (weatherArray.length() > 0) {
                            JSONObject weatherObject = weatherArray.getJSONObject(0);
                            String condition = weatherObject.getString("description");
                            txtCondition.setText(getString(R.string.weather_condition, condition));
                        }

                        JSONObject wind = response.getJSONObject("wind");
                        double windSpeed = wind.getDouble("speed");
                        txtWind.setText(getString(R.string.weather_wind, windSpeed));

                    } catch (JSONException e) {
                        Log.e(TAG, "JSON parsing error", e);
                        Toast.makeText(MainActivity.this, getString(R.string.error_parsing), Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    String message = error.getMessage() != null ? error.getMessage() : "Unknown error";
                    Toast.makeText(MainActivity.this, getString(R.string.error_fetching, message), Toast.LENGTH_SHORT).show();
                });

        queue.add(jsonObjectRequest);
    }
}
