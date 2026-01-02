package com.example.localeventhubpro;

import android.animation.Animator;
import android.graphics.Canvas;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.airbnb.lottie.LottieAnimationView;
import com.example.localeventhubpro.utils.FirebaseHelper;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

it.xabaras.android.recyclerview.swipedecorator.RecyclerViewSwipeDecorator;

public class AdminPanelActivity extends AppCompatActivity {

    private RecyclerView recyclerViewPending;
    private AdminEventAdapter adapter;
    private List<Event> pendingEvents;
    private LottieAnimationView emptyAnimation;
    private FirebaseHelper firebaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_panel);

        firebaseHelper = FirebaseHelper.getInstance(this);

        initViews();
        setupRecyclerView();
        loadPendingEvents();
        setupSwipeActions();
    }

    private void initViews() {
        recyclerViewPending = findViewById(R.id.recycler_pending_events);
        emptyAnimation = findViewById(R.id.animation_empty);

        // Back button
        findViewById(R.id.button_back).setOnClickListener(v -> finish());

        // Stats overview
        updateStatsOverview();
    }

    private void setupRecyclerView() {
        pendingEvents = new ArrayList<>();
        adapter = new AdminEventAdapter(pendingEvents);

        recyclerViewPending.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewPending.setAdapter(adapter);
    }

    private void loadPendingEvents() {
        firebaseHelper.getPendingEvents().get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                pendingEvents.clear();
                for (DocumentSnapshot document : task.getResult()) {
                    Event event = document.toObject(Event.class);
                    event.setId(document.getId());
                    pendingEvents.add(event);
                }
                adapter.notifyDataSetChanged();
                checkEmptyState();
            }
        });
    }

    private void setupSwipeActions() {
        ItemTouchHelper.SimpleCallback swipeCallback = new ItemTouchHelper.SimpleCallback(
                0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {

            @Override
            public boolean onMove(RecyclerView recyclerView,
                                RecyclerView.ViewHolder viewHolder, RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                Event event = pendingEvents.get(position);

                if (direction == ItemTouchHelper.LEFT) {
                    // Swipe left = Reject
                    rejectEvent(position, event);
                } else if (direction == ItemTouchHelper.RIGHT) {
                    // Swipe right = Approve
                    approveEvent(position, event);
                }
            }

            @Override
            public void onChildDraw(Canvas c, RecyclerView recyclerView,
                                RecyclerView.ViewHolder viewHolder, float dX, float dY, int actionState, boolean isCurrentlyActive) {

                new RecyclerViewSwipeDecorator.Builder(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
                        .addSwipeLeftBackgroundColor(Color.parseColor("#FF4444"))
                        .addSwipeLeftActionIcon(R.drawable.ic_reject)
                        .addSwipeLeftLabel("Reject")
                        .setSwipeLeftLabelColor(Color.WHITE)
                        .addSwipeRightBackgroundColor(Color.parseColor("#4CAF50"))
                        .addSwipeRightActionIcon(R.drawable.ic_approve)
                        .addSwipeRightLabel("Approve")
                        .setSwipeRightLabelColor(Color.WHITE)
                        .create()
                        .decorate();

                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
            }
        };

        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(swipeCallback);
        itemTouchHelper.attachToRecyclerView(recyclerViewPending);
    }

    private void approveEvent(int position, Event event) {
        pendingEvents.remove(position);
        adapter.notifyItemRemoved(position);

        firebaseHelper.approveEvent(event.getId(), new FirebaseHelper.OnEventCompleteListener() {
            @Override
            public void onSuccess(Event event) {
                showApprovalAnimation(true);
                Snackbar.make(findViewById(android.R.id.content), "Event approved", Snackbar.LENGTH_LONG)
                        .setAction("UNDO", v -> {
                            pendingEvents.add(position, event);
                            adapter.notifyItemInserted(position);
                            firebaseHelper.rejectEvent(event.getId(), null); // Revert approval
                            Toast.makeText(AdminPanelActivity.this, "Approval undone", Toast.LENGTH_SHORT).show();
                        })
                        .show();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(AdminPanelActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });

        checkEmptyState();
        updateStatsOverview();
    }

    private void rejectEvent(int position, Event event) {
        pendingEvents.remove(position);
        adapter.notifyItemRemoved(position);

        firebaseHelper.rejectEvent(event.getId(), new FirebaseHelper.OnEventCompleteListener() {
            @Override
            public void onSuccess(Event event) {
                showApprovalAnimation(false);
                Snackbar.make(findViewById(android.R.id.content), "Event rejected", Snackbar.LENGTH_LONG)
                        .setAction("UNDO", v -> {
                            pendingEvents.add(position, event);
                            adapter.notifyItemInserted(position);
                            firebaseHelper.approveEvent(event.getId(), null); // Revert rejection
                            Toast.makeText(AdminPanelActivity.this, "Rejection undone", Toast.LENGTH_SHORT).show();
                        })
                        .show();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(AdminPanelActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });

        checkEmptyState();
        updateStatsOverview();
    }

    private void showApprovalAnimation(boolean isApproved) {
        LottieAnimationView animation = new LottieAnimationView(this);
        animation.setAnimation(isApproved ? R.raw.success_check : R.raw.error_cross);
        animation.setLayoutParams(new android.widget.FrameLayout.LayoutParams(
                200, 200, android.view.Gravity.CENTER));

        ViewGroup rootView = (ViewGroup) findViewById(android.R.id.content);
        rootView.addView(animation);

        animation.playAnimation();

        animation.addAnimatorListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                rootView.removeView((View) animation);
            }
        });
    }

    private void checkEmptyState() {
        if (pendingEvents.isEmpty()) {
            emptyAnimation.setVisibility(View.VISIBLE);
            emptyAnimation.playAnimation();
            recyclerViewPending.setVisibility(View.GONE);
        } else {
            emptyAnimation.setVisibility(View.GONE);
            recyclerViewPending.setVisibility(View.VISIBLE);
        }
    }

    private void updateStatsOverview() {
        TextView textPending = findViewById(R.id.text_pending_count);
        TextView textApproved = findViewById(R.id.text_approved_count);
        TextView textRejected = findViewById(R.id.text_rejected_count);

        firebaseHelper.getPendingEvents().get().addOnSuccessListener(queryDocumentSnapshots -> textPending.setText(String.valueOf(queryDocumentSnapshots.size())));
        firebaseHelper.getApprovedEvents().get().addOnSuccessListener(queryDocumentSnapshots -> textApproved.setText(String.valueOf(queryDocumentSnapshots.size())));
        firebaseHelper.getEventsCollection().whereEqualTo("rejected", true).get().addOnSuccessListener(queryDocumentSnapshots -> textRejected.setText(String.valueOf(queryDocumentSnapshots.size())));
    }
}
