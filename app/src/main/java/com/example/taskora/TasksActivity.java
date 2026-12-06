
package com.example.taskora;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class TasksActivity extends AppCompatActivity {

    private LinearLayout taskContainer;
    private TextView tvTotalTasks;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tasks);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        taskContainer = findViewById(R.id.taskContainer);
        tvTotalTasks = findViewById(R.id.tvTotalTasks);

        Button btnAddTask = findViewById(R.id.btnAddTask);

        btnAddTask.setOnClickListener(v -> {
            Intent intent = new Intent(
                    TasksActivity.this,
                    AddTaskActivity.class
            );
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTasks();
    }

    private void loadTasks() {

        if (mAuth.getCurrentUser() == null) {
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();

        db.collection("tasks")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    taskContainer.removeAllViews();

                    int totalTasks = querySnapshot.size();
                    tvTotalTasks.setText(String.valueOf(totalTasks));

                    if (totalTasks == 0) {
                        showEmptyMessage();
                        return;
                    }

                    querySnapshot.getDocuments().forEach(document -> {

                        String title = document.getString("title");
                        String description = document.getString("description");
                        String dueDate = document.getString("dueDate");
                        String priority = document.getString("priority");
                        String status = document.getString("status");
                        String category = document.getString("category");

                        Long timestamp = document.getLong("dueDateTimestamp");
                        long dueDateTimestamp =
                                timestamp == null ? 0 : timestamp;

                        addTaskCard(
                                document.getId(),
                                title,
                                description,
                                dueDate,
                                priority,
                                status,
                                category,
                                dueDateTimestamp
                        );
                    });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(
                            TasksActivity.this,
                            "Failed to load tasks: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private void showEmptyMessage() {

        TextView emptyMessage = new TextView(this);
        emptyMessage.setText(
                "No tasks yet. Start by adding your first task!"
        );
        emptyMessage.setTextColor(Color.GRAY);
        emptyMessage.setTextSize(14);
        emptyMessage.setGravity(Gravity.CENTER);
        emptyMessage.setPadding(20, 40, 20, 40);

        taskContainer.addView(emptyMessage);
    }

    private void addTaskCard(
            String documentId,
            String title,
            String description,
            String dueDate,
            String priority,
            String status,
            String category,
            long dueDateTimestamp
    ) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(20, 20, 20, 20);
        card.setBackgroundColor(Color.WHITE);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, 16);
        card.setLayoutParams(cardParams);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(title == null ? "Untitled Task" : title);
        tvTitle.setTextColor(Color.rgb(32, 33, 58));
        tvTitle.setTextSize(17);
        tvTitle.setTypeface(null, Typeface.BOLD);

        TextView tvDescription = new TextView(this);
        tvDescription.setText(
                description == null || description.isEmpty()
                        ? "No description"
                        : description
        );
        tvDescription.setTextColor(Color.GRAY);
        tvDescription.setTextSize(13);
        tvDescription.setPadding(0, 8, 0, 8);

        TextView tvDetails = new TextView(this);
        tvDetails.setText(
                "Due: " + (dueDate == null ? "-" : dueDate)
                        + "\nPriority: " + (priority == null ? "-" : priority)
                        + "\nStatus: " + (status == null ? "Pending" : status)
        );
        tvDetails.setTextColor(Color.rgb(102, 88, 211));
        tvDetails.setTextSize(13);

        Button btnEdit = new Button(this);
        btnEdit.setText("Edit");
        btnEdit.setTextColor(Color.WHITE);
        btnEdit.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(130, 110, 220)
                )
        );

        btnEdit.setOnClickListener(v -> {

            Intent intent = new Intent(
                    TasksActivity.this,
                    AddTaskActivity.class
            );

            intent.putExtra("taskId", documentId);
            intent.putExtra("taskTitle", title);
            intent.putExtra("taskDescription", description);
            intent.putExtra("taskDueDate", dueDate);
            intent.putExtra("taskPriority", priority);
            intent.putExtra("taskCategory", category);
            intent.putExtra("taskDueDateTimestamp", dueDateTimestamp);

            startActivity(intent);
        });

        card.addView(tvTitle);
        card.addView(tvDescription);
        card.addView(tvDetails);
        card.addView(btnEdit);

        taskContainer.addView(card);
    }
}
