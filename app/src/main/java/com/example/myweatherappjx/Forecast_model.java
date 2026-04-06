package com.example.myweatherappjx;

public class Forecast_model {

    String time ;
    int icon ;
    String temp;
    public Forecast_model(String time, int icon, String temp) {
        this.time = time;
       this.temp = temp;
        this.icon = icon;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public int getIcon() {
        return icon;
    }

    public void setIcon(int icon) {
        this.icon = icon;
    }

    public String getTemp() {
        return temp;
    }

    public void setTemp(String temp) {
        this.temp = temp;
    }
}
