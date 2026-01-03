package com.example.localeventhubpro;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.localeventhubpro.models.Event;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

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
        holder.textOrganizer.setText("By: " + event.getOrganizerName());
        
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.US);
        holder.textDate.setText(sdf.format(event.getDate()));
        
        holder.textDistrict.setText(event.getDistrict());

        // Set district color
        int colorRes = getDistrictColor(event.getDistrict());
        holder.textDistrict.setBackgroundResource(colorRes);

        // Quick approve/reject buttons (you can add listeners here if needed)
    }

    @Override
    public int getItemCount() {
        return events.size();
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
