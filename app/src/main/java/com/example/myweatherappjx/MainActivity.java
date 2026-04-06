package com.example.myweatherappjx;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private ImageView bgImage , WeatherIcon  ;
    private TextView tvCity, tvDate, tvTemp, tvCondition, tvHumidity, tvWind, tvPressure;

    SearchView searchView;
    RecyclerView recyclerView ;

    ImageView locationBtn;
    ArrayList<Forecast_model> list ;
    ForecastAdapter adapter ;
    ProgressBar progressBar;

    private FusedLocationProviderClient fusedLocationClient;
    private static final int LOCATION_PERMISSION_REQUEST = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bgImage = findViewById(R.id.bgImage);
        WeatherIcon = findViewById(R.id.currentWeatherIcon);
        tvCity = findViewById(R.id.tvCity);
        tvTemp = findViewById(R.id.tvTemp);
        tvDate = findViewById(R.id.tvDate);
        tvHumidity = findViewById(R.id.tvHumidity);
        tvWind = findViewById(R.id.tvWind);
        tvPressure = findViewById(R.id.tvPressure);
        tvCondition = findViewById(R.id.tvCondition);
        recyclerView = findViewById(R.id.rvForecast);
        progressBar = findViewById(R.id.progressBar);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        locationBtn = findViewById(R.id.locationBtn);
        setUpLocationBtn();

        list = new ArrayList<>();
        adapter = new ForecastAdapter(list);

        recyclerView.setLayoutManager( new LinearLayoutManager(this , LinearLayoutManager.HORIZONTAL , false));
        recyclerView.setAdapter(adapter);

        searchView = findViewById(R.id.searchView);

        setSearchView();

        String date = new SimpleDateFormat("EEEE, dd MMMM", Locale.getDefault()).format(new Date());
        tvDate.setText(date);

        // Fetch weather for a default city on startup
        fetchCurrentWeather("Mumbai");
        fetchForeCaste("Mumbai");

    }

    private void setUpLocationBtn(){
        locationBtn.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this , Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED){
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                        LOCATION_PERMISSION_REQUEST);
            }else {
                getCurrentLocation();
            }
        });
    }

    private void getCurrentLocation() {
        progressBar.setVisibility(View.VISIBLE);
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // Re-request permission if it was denied
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST);
            return;
        }
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        double lat = location.getLatitude();
                        double lon = location.getLongitude();
                        // Call the new overloaded methods
                        fetchCurrentWeather(lat, lon);
                        fetchForeCaste(lat, lon);
                    } else {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(this, "Unable to get location. Please ensure location is enabled.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocation();
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void setSearchView(){
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String city) {
                city = city.trim();
                if (!city.isEmpty()){
                    progressBar.setVisibility(View.VISIBLE);
                    fetchCurrentWeather(city);
                    fetchForeCaste(city);
                    searchView.clearFocus();
                }
                return true;
            }
            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }
        });
    }

    // --- METHODS FOR FETCHING BY CITY NAME ---
    private void fetchCurrentWeather(String city){
        progressBar.setVisibility(View.VISIBLE);
        String url = "https://api.openweathermap.org/data/2.5/weather?q="+city+"&appid=acda94344e6eb700a7a2c0e6873b3bc6&units=metric";
        fetchCurrentWeatherData(url);
    }

    private void fetchForeCaste(String city){
        String url = "https://api.openweathermap.org/data/2.5/forecast?q=" + city + "&appid=acda94344e6eb700a7a2c0e6873b3bc6&units=metric";
        fetchForecastData(url);
    }

    // --- NEW METHODS FOR FETCHING BY LATITUDE/LONGITUDE ---
    private void fetchCurrentWeather(double lat, double lon) {
        progressBar.setVisibility(View.VISIBLE);
        String url = "https://api.openweathermap.org/data/2.5/weather?lat=" + lat + "&lon=" + lon + "&appid=acda94344e6eb700a7a2c0e6873b3bc6&units=metric";
        fetchCurrentWeatherData(url);
    }

    private void fetchForeCaste(double lat, double lon) {
        String url = "https://api.openweathermap.org/data/2.5/forecast?lat=" + lat + "&lon=" + lon + "&appid=acda94344e6eb700a7a2c0e6873b3bc6&units=metric";
        fetchForecastData(url);
    }

    // --- REFACTORED LOGIC INTO SEPARATE METHODS TO AVOID DUPLICATION ---
    private void fetchCurrentWeatherData(String url) {
        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest request = new StringRequest(Request.Method.GET , url ,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);

                        JSONArray weatherArray = jsonObject.getJSONArray("weather");
                        JSONObject weatherObject = weatherArray.getJSONObject(0);
                        String condition = weatherObject.getString("main");
                        String description = weatherObject.getString("description");

                        JSONObject mainObject = jsonObject.getJSONObject("main");
                        String temperature = mainObject.getString("temp");
                        int humidity = mainObject.getInt("humidity");
                        int pressure = mainObject.getInt("pressure");

                        JSONObject windObj = jsonObject.getJSONObject("wind");
                        double windSpeed = windObj.getDouble("speed");

                        String cityName = jsonObject.getString("name");

                        tvTemp.setText(Math.round(Double.parseDouble(temperature)) + "°C");
                        tvCity.setText(cityName);
                        tvHumidity.setText(humidity + "%");
                        tvWind.setText(Math.round(windSpeed) + " km/h");
                        tvPressure.setText(pressure + " hPa");
                        tvCondition.setText(description.substring(0, 1).toUpperCase() + description.substring(1));

                        updateWeather(condition);
                        progressBar.setVisibility(View.GONE);

                    }catch (JSONException e) {
                        e.printStackTrace();
                    }
                }, error -> {
            progressBar.setVisibility(View.GONE);
            Log.d("Error" , error.toString());
            Toast.makeText(MainActivity.this, "City not found!", Toast.LENGTH_SHORT).show();
            list.clear();
            adapter.notifyDataSetChanged();
        });
        queue.add(request);
    }

    private void fetchForecastData(String url) {
        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest request = new StringRequest(Request.Method.GET , url ,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        JSONArray listArray = jsonObject.getJSONArray("list");
                        list.clear();

                        for (int i = 0 ; i < listArray.length() ; i++ ){
                            JSONObject listObject = listArray.getJSONObject(i);
                            String datetime = listObject.getString("dt_txt");
                            String time = datetime.substring(11,16);

                            JSONObject mainObj = listObject.getJSONObject("main");
                            String temp = mainObj.getString("temp");

                            JSONObject weatherObj = listObject.getJSONArray("weather").getJSONObject(0);
                            String condition = weatherObj.getString("main");
                            int iconId = getForecastIcon(condition);

                            list.add(new Forecast_model(time, iconId, Math.round(Double.parseDouble(temp)) +"°c"));
                        }
                        adapter.notifyDataSetChanged();
                        progressBar.setVisibility(View.GONE);

                    } catch (Exception e) {
                        progressBar.setVisibility(View.GONE);
                        e.printStackTrace();
                    }
                }, error -> {
            progressBar.setVisibility(View.GONE);
            Log.d("Forecast API Error", error.toString());
        });
        queue.add(request);
    }

    private void updateWeather( String condition){
        switch (condition.toLowerCase()){
            case "clear":
                bgImage.setImageResource(R.drawable.bg_clear);
                WeatherIcon.setImageResource(R.drawable.clear);
                break;
            case "clouds":
                bgImage.setImageResource(R.drawable.bg_cloudy);
                WeatherIcon.setImageResource(R.drawable.cloudy);
                break;
            case "rain":
            case "drizzle":
                bgImage.setImageResource(R.drawable.bg_rain);
                WeatherIcon.setImageResource(R.drawable.rain);
                break;
            case "thunderstorm":
                bgImage.setImageResource(R.drawable.bg_thunder);
                WeatherIcon.setImageResource(R.drawable.thunder);
                break;
            case "snow":
                bgImage.setImageResource(R.drawable.bg_snow);
                WeatherIcon.setImageResource(R.drawable.snow);
                break;
            case "mist":
            case "smoke":
            case "haze":
            case "dust":
            case "fog":
            case "sand":
                bgImage.setImageResource(R.drawable.bg_atmosphere);
                WeatherIcon.setImageResource(R.drawable.autumn);
                break;
            default:
                bgImage.setImageResource(R.drawable.bg_default);
                WeatherIcon.setImageResource(R.drawable.clear);
                break;
        }
    }
    private int getForecastIcon(String condition) {
        switch (condition.toLowerCase()) {
            case "clear": return R.drawable.clear;
            case "clouds": return R.drawable.cloudy;
            case "rain":
            case "drizzle": return R.drawable.rain;
            case "thunderstorm": return R.drawable.thunder;
            case "snow":
            case "mist":
            case "smoke":
            case "haze":
            case "dust":
            case "fog":
            case "sand":
            case "ash":
            case "squall":
            case "tornado":
                return R.drawable.cloudy;
            default: return R.drawable.clear;
        }
    }
}