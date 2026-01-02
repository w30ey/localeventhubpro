package com.example.localeventhubpro;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

class AdminEventAdapter extends RecyclerView.Adapter<AdminEventAdapter.ViewHolder> {

    private List<Event> events;

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textTitle, textOrganizer, textDate, textDistrict;
        ImageView imageEvent;
        CardView cardView;

        ViewHolder(View itemView) {
            super(itemView);
            textTitle = itemView.findViewById(R.id.text_event_title);
            textOrganizer = itemView.findViewById(R.id.text_event_organizer);
            textDate = itemView.findViewById(R.id.text_event_date);
            textDistrict = itemView.findViewById(R.id.text_event_district);
            imageEvent = itemView.findViewById(R.id.image_event);
            cardView = itemView.findViewById(R.id.card_event);
        }
    }

    AdminEventAdapter(List<Event> events) {
        this.events = events;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_event, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Event event = events.get(position);

        holder.textTitle.setText(event.getTitle());
        holder.textOrganizer.setText("By: " + event.getOrganizerId());
        holder.textDate.setText(event.getDate());
        holder.textDistrict.setText(event.getDistrict());

        // Set district color
        int colorRes = getDistrictColor(event.getDistrict());
        holder.textDistrict.setBackgroundResource(colorRes);

        // Quick approve/reject buttons
        holder.itemView.findViewById(R.id.button_approve).setOnClickListener(v -> {
            // Handle quick approve
        });

        holder.itemView.findViewById(R.id.button_reject).setOnClickListener(v -> {
            // Handle quick reject
        });
    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    private int getDistrictColor(String district) {
        switch (district) {
            case "Bole":
                return R.drawable.badge_bole;
            case "Arada":
                return R.drawable.badge_arada;
            case "Yeka":
                return R.drawable.badge_yeka;
            case "Nifas Silk":
                return R.drawable.badge_nifas_silk;
            default:
                return R.drawable.badge_bole;
        }
    }
}
