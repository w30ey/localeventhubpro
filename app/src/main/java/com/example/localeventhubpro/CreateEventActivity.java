package com.example.localeventhubpro;

import android.animation.Animator;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.airbnb.lottie.LottieAnimationView;
import com.bumptech.glide.Glide;
import com.example.localeventhubpro.utils.FirebaseHelper;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;

public class CreateEventActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;

    private EditText editTitle, editDescription, editLocation, editPrice;
    private AutoCompleteTextView editDate, editTime;
    private TextInputLayout layoutTitle, layoutDescription, layoutLocation;
    private ChipGroup chipGroupDistrict, chipGroupCategory;
    private ImageView imageEvent;
    private Button buttonSubmit, buttonPickImage;
    private LottieAnimationView loadingAnimation;
    private Uri imageUri;
    private FirebaseHelper firebaseHelper;

    private final String[] districts = {"Bole", "Arada", "Yeka", "Nifas Silk"};
    private final String[] categories = {"Music", "Art", "Food", "Sports", "Business", "Education"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_event);

        firebaseHelper = FirebaseHelper.getInstance(this);

        initViews();
        setupChips();
        setupDatePicker();
        setupTimePicker();
        setupImagePicker();
        setupSubmitButton();
    }

    private void initViews() {
        editTitle = findViewById(R.id.edit_event_title);
        editDescription = findViewById(R.id.edit_event_description);
        editLocation = findViewById(R.id.edit_event_location);
        editPrice = findViewById(R.id.edit_event_price);
        editDate = findViewById(R.id.edit_event_date);
        editTime = findViewById(R.id.edit_event_time);

        layoutTitle = findViewById(R.id.layout_event_title);
        layoutDescription = findViewById(R.id.layout_event_description);
        layoutLocation = findViewById(R.id.layout_event_location);

        chipGroupDistrict = findViewById(R.id.chip_group_district);
        chipGroupCategory = findViewById(R.id.chip_group_category);

        imageEvent = findViewById(R.id.image_event_upload);
        buttonSubmit = findViewById(R.id.button_submit_event);
        buttonPickImage = findViewById(R.id.button_pick_image);
        loadingAnimation = findViewById(R.id.loading_animation);

        // Back button
        findViewById(R.id.button_back).setOnClickListener(v -> finish());
    }

    private void setupChips() {
        // Add district chips
        for (String district : districts) {
            Chip chip = new Chip(this);
            chip.setText(district);
            chip.setCheckable(true);
            chip.setChipBackgroundColorResource(R.color.selector_chip);
            chip.setTextColor(getColorStateList(R.color.selector_chip_text));
            chipGroupDistrict.addView(chip);
        }

        // Add category chips
        for (String category : categories) {
            Chip chip = new Chip(this);
            chip.setText(category);
            chip.setCheckable(true);
            chip.setChipBackgroundColorResource(R.color.selector_chip);
            chip.setTextColor(getColorStateList(R.color.selector_chip_text));
            chipGroupCategory.addView(chip);
        }
    }

    private void setupDatePicker() {
        editDate.setOnClickListener(v -> showDatePicker());
        editDate.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) showDatePicker();
        });
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePicker = new DatePickerDialog(this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String date = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                    editDate.setText(date);
                }, year, month, day);

        // Set minimum date to today
        datePicker.getDatePicker().setMinDate(System.currentTimeMillis());
        datePicker.show();
    }

    private void setupTimePicker() {
        editTime.setOnClickListener(v -> showTimePicker());
        editTime.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) showTimePicker();
        });
    }

    private void showTimePicker() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePicker = new TimePickerDialog(this,
                (view, selectedHour, selectedMinute) -> {
                    String time = String.format("%02d:%02d", selectedHour, selectedMinute);
                    editTime.setText(time);
                }, hour, minute, true);

        timePicker.show();
    }

    private void setupImagePicker() {
        buttonPickImage.setOnClickListener(v -> {
            Intent intent = new Intent();
            intent.setType("image/*");
            intent.setAction(Intent.ACTION_GET_CONTENT);
            startActivityForResult(Intent.createChooser(intent, "Select Event Image"),
                    PICK_IMAGE_REQUEST);
        });
    }

    private void setupSubmitButton() {
        buttonSubmit.setOnClickListener(v -> {
            if (validateForm()) {
                showLoading(true);
                String eventId = firebaseHelper.getEventsCollection().document().getId();
                Event event = new Event();
                event.setId(eventId);
                event.setTitle(editTitle.getText().toString());
                event.setDescription(editDescription.getText().toString());
                event.setLocation(editLocation.getText().toString());
                event.setPrice(editPrice.getText().toString());
                event.setDate(editDate.getText().toString());
                event.setTime(editTime.getText().toString());
                event.setOrganizerId(firebaseHelper.getCurrentUserId());

                Chip districtChip = findViewById(chipGroupDistrict.getCheckedChipId());
                if(districtChip != null) {
                    event.setDistrict(districtChip.getText().toString());
                }

                if (imageUri != null) {
                    firebaseHelper.uploadEventImage(imageUri, eventId, new FirebaseHelper.OnImageUploadListener() {
                        @Override
                        public void onSuccess(String imageUrl) {
                            event.setImageUrl(imageUrl);
                            createEvent(event);
                        }

                        @Override
                        public void onError(String error) {
                            showLoading(false);
                            Toast.makeText(CreateEventActivity.this, error, Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    createEvent(event);
                }

            }
        });
    }

    private void createEvent(Event event) {
        firebaseHelper.createEvent(event, new FirebaseHelper.OnEventCompleteListener() {
            @Override
            public void onSuccess(Event event) {
                showLoading(false);
                showSuccessAnimation();
                Toast.makeText(CreateEventActivity.this, "Event created successfully!", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onError(String error) {
                showLoading(false);
                Toast.makeText(CreateEventActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private boolean validateForm() {
        boolean isValid = true;

        // Validate title
        if (TextUtils.isEmpty(editTitle.getText())) {
            layoutTitle.setError("Title is required");
            isValid = false;
        } else {
            layoutTitle.setError(null);
        }

        // Validate description
        if (TextUtils.isEmpty(editDescription.getText())) {
            layoutDescription.setError("Description is required");
            isValid = false;
        } else {
            layoutDescription.setError(null);
        }

        // Validate location
        if (TextUtils.isEmpty(editLocation.getText())) {
            layoutLocation.setError("Location is required");
            isValid = false;
        } else {
            layoutLocation.setError(null);
        }

        // Validate district selection
        if (chipGroupDistrict.getCheckedChipId() == View.NO_ID) {
            Toast.makeText(this, "Please select a district", Toast.LENGTH_SHORT).show();
            isValid = false;
        }

        // Validate category selection
        if (chipGroupCategory.getCheckedChipId() == View.NO_ID) {
            Toast.makeText(this, "Please select a category", Toast.LENGTH_SHORT).show();
            isValid = false;
        }

        return isValid;
    }

    private void showLoading(boolean show) {
        if (show) {
            loadingAnimation.setVisibility(View.VISIBLE);
            loadingAnimation.playAnimation();
            buttonSubmit.setEnabled(false);
            buttonSubmit.setAlpha(0.5f);
        } else {
            loadingAnimation.setVisibility(View.GONE);
            loadingAnimation.cancelAnimation();
            buttonSubmit.setEnabled(true);
            buttonSubmit.setAlpha(1f);
        }
    }

    private void showSuccessAnimation() {
        LottieAnimationView successAnim = new LottieAnimationView(this);
        successAnim.setAnimation(R.raw.success_check);
        successAnim.setLayoutParams(new android.widget.FrameLayout.LayoutParams(
                android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                android.widget.FrameLayout.LayoutParams.MATCH_PARENT));

        // Add to root view
        ViewGroup rootView = (ViewGroup) findViewById(android.R.id.content);
        rootView.addView(successAnim);

        successAnim.playAnimation();

        // Remove after animation completes
        successAnim.addAnimatorListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                rootView.removeView(successAnim);
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            imageUri = data.getData();
            Glide.with(this)
                    .load(imageUri)
                    .placeholder(R.drawable.event_placeholder)
                    .into(imageEvent);

            // Show remove image button
            imageEvent.setOnClickListener(v -> {
                imageUri = null;
                imageEvent.setImageResource(R.drawable.event_placeholder);
            });
        }
    }
}
