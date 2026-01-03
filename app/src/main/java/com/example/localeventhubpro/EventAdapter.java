package com.example.localeventhubpro;

import android.app.Activity;
import android.app.ActivityOptions;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.localeventhubpro.models.Event;
import com.makeramen.roundedimageview.RoundedImageView;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.ViewHolder> {
    private List<Event> eventList;

    public EventAdapter(List<Event> eventList) {
        this.eventList = eventList;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        RoundedImageView imageEvent;
        TextView textTitle, textDistrict, textDate;
        ImageView imageFavorite;

        ViewHolder(View itemView) {
            super(itemView);
            imageEvent = itemView.findViewById(R.id.imageEvent);
            textTitle = itemView.findViewById(R.id.textEventTitle);
            textDistrict = itemView.findViewById(R.id.textDistrict);
            textDate = itemView.findViewById(R.id.textEventDate);
            imageFavorite = itemView.findViewById(R.id.imageFavorite);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_event, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Event event = eventList.get(position);

        // Set data
        holder.textTitle.setText(event.getTitle());
        holder.textDistrict.setText(event.getDistrict());
        
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.US);
        holder.textDate.setText(sdf.format(event.getDate()));

        // Set district color
        int colorRes = getDistrictColor(event.getDistrict());
        holder.textDistrict.setBackgroundResource(colorRes);

        // Favorite click (logic will be added in a later step)

        // Load image with Glide
        Glide.with(holder.itemView.getContext())
                .load(event.getImageUrl())
                .placeholder(R.drawable.event_placeholder)
                .into(holder.imageEvent);

        // Item click
        holder.itemView.setOnClickListener(v -> {
            // Open detail with animation
            Intent intent = new Intent(v.getContext(), EventDetailActivity.class);
            intent.putExtra("EVENT_ID", event.getId()); // Pass event ID
            ActivityOptions options = ActivityOptions
                    .makeSceneTransitionAnimation((Activity) v.getContext(),
                            holder.imageEvent, "eventImage");
            v.getContext().startActivity(intent, options.toBundle());
        });
    }

    @Override
    public int getItemCount() {
        return eventList.size();
    }

    private int getDistrictColor(String district) {
        if (district == null) return R.drawable.badge_default;
        switch (district) {
            case "Bole": return R.drawable.badge_bole;
            case "Arada": return R.drawable.badge_arada;
            case "Yeka": return R.drawable.badge_yeka;
            case "Nifas Silk": return R.drawable.badge_nifas_silk;
            default: return R.drawable.badge_default;
        }
    }
}
