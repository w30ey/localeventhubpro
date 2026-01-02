package com.example.localeventhubpro;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.widget.NestedScrollView;

import com.airbnb.lottie.LottieAnimationView;
import com.bumptech.glide.Glide;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.firebase.firestore.FirebaseFirestore;
import com.makeramen.roundedimageview.RoundedImageView;

public class EventDetailActivity extends AppCompatActivity {

    private CollapsingToolbarLayout collapsingToolbar;
    private RoundedImageView imageEvent;
    private TextView textTitle, textDescription, textDate, textTime, textLocation;
    private TextView textOrganizer, textCapacity, textPrice;
    private MaterialButton buttonJoin, buttonShare, buttonFavorite;
    private Chip chipDistrict, chipCategory;
    private CardView cardOrganizer, cardMap;
    private NestedScrollView scrollView;
    private AppBarLayout appBarLayout;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_detail);

        db = FirebaseFirestore.getInstance();

        // Initialize all views
        initViews();
        setupToolbar();
        setupParallax();
        loadEventData();
        setupButtons();
        setupAnimations();
    }

    private void initViews() {
        collapsingToolbar = findViewById(R.id.collapsing_toolbar);
        imageEvent = findViewById(R.id.image_event_detail);
        textTitle = findViewById(R.id.text_event_title);
        textDescription = findViewById(R.id.text_event_description);
        textDate = findViewById(R.id.text_event_date);
        textTime = findViewById(R.id.text_event_time);
        textLocation = findViewById(R.id.text_event_location);
        textOrganizer = findViewById(R.id.text_organizer_name);
        textCapacity = findViewById(R.id.text_event_capacity);
        textPrice = findViewById(R.id.text_event_price);
        buttonJoin = findViewById(R.id.button_join_event);
        buttonShare = findViewById(R.id.button_share_event);
        buttonFavorite = findViewById(R.id.button_favorite_event);
        chipDistrict = findViewById(R.id.chip_district);
        chipCategory = findViewById(R.id.chip_category);
        cardOrganizer = findViewById(R.id.card_organizer);
        cardMap = findViewById(R.id.card_map);
        scrollView = findViewById(R.id.scroll_view);
        appBarLayout = findViewById(R.id.app_bar);
    }

    private void setupToolbar() {
        collapsingToolbar.setTitle("");
        collapsingToolbar.setExpandedTitleColor(Color.TRANSPARENT);
        collapsingToolbar.setCollapsedTitleTextColor(Color.WHITE);

        // Back button
        findViewById(R.id.button_back).setOnClickListener(v -> finish());
    }

    private void setupParallax() {
        appBarLayout.addOnOffsetChangedListener((appBarLayout, verticalOffset) -> {
            int scrollRange = appBarLayout.getTotalScrollRange();
            float percentage = (float) Math.abs(verticalOffset) / scrollRange;

            // Fade in title as we scroll
            textTitle.setAlpha(1 - percentage);

            // Scale image slightly
            float scale = 1 - (percentage * 0.3f);
            imageEvent.setScaleX(scale);
            imageEvent.setScaleY(scale);
        });
    }

    private void loadEventData() {
        // Replace with actual event ID passed from previous activity
        String eventId = "your_event_id_here"; 

        db.collection("events").document(eventId).get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                Event event = documentSnapshot.toObject(Event.class);

                textTitle.setText(event.getTitle());
                textDescription.setText(event.getDescription());
                textDate.setText(event.getDate());
                textTime.setText(event.getTime());
                textLocation.setText(event.getLocation());
                textOrganizer.setText(event.getOrganizerId());
                textPrice.setText(event.getPrice());

                chipDistrict.setText(event.getDistrict());
                chipDistrict.setChipBackgroundColorResource(getDistrictColor(event.getDistrict()));

                Glide.with(this)
                        .load(event.getImageUrl())
                        .placeholder(R.drawable.event_placeholder)
                        .into(imageEvent);
            }
        });
    }

    private int getDistrictColor(String district) {
        switch (district) {
            case "Bole":
                return R.color.bole;
            case "Arada":
                return R.color.arada;
            case "Yeka":
                return R.color.yeka;
            case "Nifas Silk":
                return R.color.nifas_silk;
            default:
                return R.color.primary;
        }
    }

    private void setupButtons() {
        // Join button with animation
        buttonJoin.setOnClickListener(v -> {
            // Pulse animation
            v.animate()
                    .scaleX(0.9f).scaleY(0.9f)
                    .setDuration(100)
                    .withEndAction(() -> v.animate()
                            .scaleX(1f).scaleY(1f)
                            .setDuration(100)
                            .start())
                    .start();

            // Toggle join state
            if (buttonJoin.getText().toString().equals("JOIN EVENT")) {
                buttonJoin.setText("JOINED ✓");
                buttonJoin.setBackgroundColor(getColor(R.color.success_green));

                // Show success animation
                LottieAnimationView successAnim = new LottieAnimationView(this);
                successAnim.setAnimation(R.raw.success_check);
                successAnim.playAnimation();
            }
        });

        // Share button
        buttonShare.setOnClickListener(v -> {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT,
                    "Check out this event: " + textTitle.getText());
            startActivity(Intent.createChooser(shareIntent, "Share Event"));
        });

        // Favorite button with heart animation
        buttonFavorite.setOnClickListener(v -> {
            boolean isFavorite = v.getTag() == null || !(boolean) v.getTag();
            v.setTag(isFavorite);

            // Heart beat animation
            v.animate()
                    .scaleX(1.3f).scaleY(1.3f)
                    .setDuration(200)
                    .withEndAction(() -> v.animate()
                            .scaleX(1f).scaleY(1f)
                            .setDuration(200)
                            .start())
                    .start();

            buttonFavorite.setIconResource(isFavorite ?
                    R.drawable.ic_favorite_filled : R.drawable.ic_favorite_border);
            buttonFavorite.setIconTintResource(isFavorite ?
                    R.color.secondary : R.color.text_secondary);
        });
    }

    private void setupAnimations() {
        // Animate cards on scroll
        scrollView.setOnScrollChangeListener((NestedScrollView.OnScrollChangeListener)
                (v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
                    animateCardOnScroll(cardOrganizer, scrollY);
                    animateCardOnScroll(cardMap, scrollY);
                });

        // Initial entrance animations
        runOnUiThreadDelayed(() -> {
            animateViewEntrance(buttonJoin, 300);
            animateViewEntrance(buttonShare, 400);
            animateViewEntrance(buttonFavorite, 500);
            animateViewEntrance(cardOrganizer, 600);
            animateViewEntrance(cardMap, 700);
        }, 500);
    }

    private void animateCardOnScroll(CardView card, int scrollY) {
        float translationY = Math.max(0, 100 - scrollY * 0.5f);
        card.setTranslationY(translationY);
        float alpha = Math.max(0.5f, 1 - scrollY * 0.002f);
        card.setAlpha(alpha);
    }

    private void animateViewEntrance(View view, long delay) {
        view.setAlpha(0f);
        view.setTranslationY(50f);
        view.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(delay)
                .setDuration(500)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();
    }

    private void runOnUiThreadDelayed(Runnable runnable, long delayMillis) {
        new Handler().postDelayed(() -> runOnUiThread(runnable), delayMillis);
    }
}
