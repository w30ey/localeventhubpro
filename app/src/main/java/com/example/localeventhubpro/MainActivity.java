package com.example.localeventhubpro;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.example.localeventhubpro.activities.ProfileActivity;
import com.example.localeventhubpro.models.Event;
import com.example.localeventhubpro.utils.FirebaseHelper;
import com.example.localeventhubpro.viewmodels.EventViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.Chip;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerViewEvents;
    private EventAdapter eventAdapter;
    private List<Event> eventList;
    private LinearLayout layoutDistrictChips;
    private FloatingActionButton fabAddEvent;
    private EventViewModel eventViewModel;
    private ShimmerFrameLayout shimmerFrameLayout;
    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        eventViewModel = new ViewModelProvider(this).get(EventViewModel.class);
        eventViewModel.init(FirebaseHelper.getInstance(this));

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        recyclerViewEvents = findViewById(R.id.recyclerViewEvents);
        layoutDistrictChips = findViewById(R.id.layoutDistrictChips);
        fabAddEvent = findViewById(R.id.fabAddEvent);
        shimmerFrameLayout = findViewById(R.id.shimmer_view_container);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        // Setup District Chips
        setupDistrictChips();

        // Setup Events RecyclerView
        setupEventsRecyclerView();

        // Observe Events
        observeEvents();

        fabAddEvent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainActivity.this, CreateEventActivity.class));
            }
        });

        bottomNavigation.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_profile) {
                startActivity(new Intent(MainActivity.this, ProfileActivity.class));
            }
            return true;
        });
    }

    private void setupDistrictChips() {
        String[] districts = {"Bole", "Arada", "Yeka", "Nifas Silk"};
        for (String district : districts) {
            Chip chip = new Chip(this);
            chip.setText(district);
            chip.setCheckable(true);
            chip.setChipBackgroundColorResource(R.color.chip_background_selector);
            chip.setTextColor(ContextCompat.getColorStateList(this, R.color.chip_text_selector));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.setMargins(0, 0, 16, 0);
            chip.setLayoutParams(params);
            layoutDistrictChips.addView(chip);
        }
    }

    private void setupEventsRecyclerView() {
        recyclerViewEvents.setLayoutManager(new LinearLayoutManager(this));
        eventList = new ArrayList<>();
        eventAdapter = new EventAdapter(eventList);
        recyclerViewEvents.setAdapter(eventAdapter);
    }

    private void observeEvents() {
        eventViewModel.getIsLoading().observe(this, isLoading -> {
            if (isLoading) {
                shimmerFrameLayout.startShimmer();
                shimmerFrameLayout.setVisibility(View.VISIBLE);
            } else {
                shimmerFrameLayout.stopShimmer();
                shimmerFrameLayout.setVisibility(View.GONE);
            }
        });

        eventViewModel.getEvents().observe(this, events -> {
            eventList.clear();
            eventList.addAll(events);
            eventAdapter.notifyDataSetChanged();
        });
    }
}
