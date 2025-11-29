package com.example.assignment1;


import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TripAdapter extends RecyclerView.Adapter<TripAdapter.TripViewHolder> {

    public interface OnTripClickListener {
        void onTripClick(int position);
        void onTripLongClick(int position);
    }

    private List<Trip> trips;
    private OnTripClickListener listener;

    public TripAdapter(List<Trip> trips, OnTripClickListener listener) {
        this.trips = trips;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TripViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_trip, parent, false);
        return new TripViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull TripViewHolder holder, int position) {
        Trip t = trips.get(position);
        holder.txtTitle.setText(t.title);
        holder.txtDestination.setText(t.destination);
        holder.txtDate.setText(t.date);

    }

    @Override
    public int getItemCount() {
        return trips.size();
    }

    class TripViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitle, txtDestination, txtDate;
        ImageView imgIcon;

        TripViewHolder(View itemView) {
            super(itemView);
            txtTitle = itemView.findViewById(R.id.txtTripTitle);
            txtDestination = itemView.findViewById(R.id.txtTripDestination);
            txtDate = itemView.findViewById(R.id.txtTripDate);


            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (listener != null) {
                        int pos = getAdapterPosition();
                        if (pos != RecyclerView.NO_POSITION) {
                            listener.onTripClick(pos);
                        }
                    }
                }
            });


        }
    }
}
