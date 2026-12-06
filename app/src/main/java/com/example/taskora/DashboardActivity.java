
package com.example.taskora;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private LinearLayout upcomingAssignmentsContainer;
    private TextView tvEmptyAssignments;
    private TextView tvEmptyAssignmentsDescription;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        upcomingAssignmentsContainer =
                findViewById(R.id.upcomingAssignmentsContainer);

        tvEmptyAssignments =
                findViewById(R.id.tvEmptyAssignments);

        tvEmptyAssignmentsDescription =
                findViewById(R.id.tvEmptyAssignmentsDescription);

        TextView navTasks = findViewById(R.id.navTasks);
        TextView tvSeeAllTasks = findViewById(R.id.tvSeeAllTasks);

        navTasks.setOnClickListener(v -> openTasksPage());
        tvSeeAllTasks.setOnClickListener(v -> openTasksPage());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUpcomingAssignments();
    }

    private void openTasksPage() {
        Intent intent = new Intent(
                DashboardActivity.this,
                TasksActivity.class
        );
        startActivity(intent);
    }

    private void loadUpcomingAssignments() {

        if (mAuth.getCurrentUser() == null) {
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();

        db.collection("tasks")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    List<QueryDocumentSnapshot> assignments =
                            new ArrayList<>();

                    for (QueryDocumentSnapshot document :
                            querySnapshot) {

                        String category =
                                document.getString("category");

                        String status =
                                document.getString("status");

                        if ((category == null
                                || "Academic Assignment".equals(category))
                                && "Pending".equalsIgnoreCase(status)) {

                            assignments.add(document);
                        }
                    }

                    Collections.sort(
                            assignments,
                            Comparator.comparingLong(document -> {

                                Object timestamp =
                                        document.get("dueDateTimestamp");

                                if (timestamp instanceof Number) {
                                    return ((Number) timestamp).longValue();
                                }

                                return Long.MAX_VALUE;
                            })
                    );

                    showUpcomingAssignments(assignments);
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            DashboardActivity.this,
                            "Failed to load assignments: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private void showUpcomingAssignments(
            List<QueryDocumentSnapshot> assignments) {

        upcomingAssignmentsContainer.removeAllViews();

        if (assignments.isEmpty()) {

            upcomingAssignmentsContainer.addView(
                    tvEmptyAssignments
            );

            upcomingAssignmentsContainer.addView(
                    tvEmptyAssignmentsDescription
            );

            return;
        }

        int limit = Math.min(assignments.size(), 3);

        for (int i = 0; i < limit; i++) {

            QueryDocumentSnapshot document =
                    assignments.get(i);

            String title = document.getString("title");
            String dueDate = document.getString("dueDate");
            String priority = document.getString("priority");

            addAssignmentCard(
                    title,
                    dueDate,
                    priority
            );
        }
    }

    private void addAssignmentCard(
            String title,
            String dueDate,
            String priority) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(16, 16, 16, 16);
        card.setBackgroundColor(Color.rgb(248, 247, 255));

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, 12);
        card.setLayoutParams(cardParams);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(
                title == null ? "Untitled Assignment" : title
        );
        tvTitle.setTextColor(Color.rgb(32, 33, 58));
        tvTitle.setTextSize(15);
        tvTitle.setTypeface(null, Typeface.BOLD);

        TextView tvDetails = new TextView(this);
        tvDetails.setText(
                "Due: " + (dueDate == null ? "-" : dueDate)
                        + "   |   Priority: "
                        + (priority == null ? "-" : priority)
        );
        tvDetails.setTextColor(Color.rgb(102, 88, 211));
        tvDetails.setTextSize(12);
        tvDetails.setPadding(0, 8, 0, 0);

        card.addView(tvTitle);
        card.addView(tvDetails);

        upcomingAssignmentsContainer.addView(card);
    }
}
