package com.example.myweatherappjx;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class ForecastAdapter extends RecyclerView.Adapter<ForecastAdapter.ViewHolder> {


    ArrayList<Forecast_model> forecastList ;

    public ForecastAdapter(ArrayList<Forecast_model> forecastList) {
        this.forecastList = forecastList;
    }

    @NonNull
    @Override
    public ForecastAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_forecast , parent , false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ForecastAdapter.ViewHolder holder, int position) {
        Forecast_model model = forecastList.get(position);
        holder.time.setText(model.getTime());
        holder.imgIcon.setImageResource(model.getIcon());
        holder.temp.setText(model.getTemp() + "°c");


    }

    @Override
    public int getItemCount() {
        return forecastList.size();
    }


    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView time , temp;
        ImageView imgIcon;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            time = itemView.findViewById(R.id.forecastTime);
            imgIcon = itemView.findViewById(R.id.forecastWeatherIcon);
            temp = itemView.findViewById(R.id.forecastTemp);

        }
    }

}
