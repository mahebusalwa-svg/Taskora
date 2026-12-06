
package com.example.taskora;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AddTaskActivity extends AppCompatActivity {

    private EditText etTaskTitle, etTaskDescription, etDueDate;
    private Spinner spinnerPriority, spinnerCategory;
    private Button btnSaveTask;
    private TextView tvCancelTask;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private long dueDateTimestamp = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etTaskTitle = findViewById(R.id.etTaskTitle);
        etTaskDescription = findViewById(R.id.etTaskDescription);
        etDueDate = findViewById(R.id.etDueDate);
        spinnerPriority = findViewById(R.id.spinnerPriority);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnSaveTask = findViewById(R.id.btnSaveTask);
        tvCancelTask = findViewById(R.id.tvCancelTask);

        etDueDate.setOnClickListener(v -> showDatePicker());

        btnSaveTask.setOnClickListener(v -> saveTask());

        tvCancelTask.setOnClickListener(v -> finish());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {

                    String selectedDate = String.format(
                            Locale.getDefault(),
                            "%02d/%02d/%04d",
                            dayOfMonth,
                            month + 1,
                            year
                    );

                    etDueDate.setText(selectedDate);

                    Calendar selectedCalendar = Calendar.getInstance();
                    selectedCalendar.set(
                            year,
                            month,
                            dayOfMonth,
                            0,
                            0,
                            0
                    );
                    selectedCalendar.set(Calendar.MILLISECOND, 0);

                    dueDateTimestamp =
                            selectedCalendar.getTimeInMillis();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        datePickerDialog.getDatePicker().setMinDate(
                System.currentTimeMillis() - 1000
        );

        datePickerDialog.show();
    }

    private void saveTask() {

        String title = etTaskTitle.getText().toString().trim();
        String description = etTaskDescription.getText().toString().trim();
        String dueDate = etDueDate.getText().toString().trim();

        String priority =
                spinnerPriority.getSelectedItem().toString();

        String category =
                spinnerCategory.getSelectedItem().toString();

        if (TextUtils.isEmpty(title)) {
            etTaskTitle.setError("Task title is required");
            etTaskTitle.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(dueDate)) {
            etDueDate.setError("Please select a due date");
            Toast.makeText(
                    this,
                    "Please select a due date",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(
                    this,
                    "Please log in again",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();

        Map<String, Object> task = new HashMap<>();
        task.put("userId", userId);
        task.put("title", title);
        task.put("description", description);
        task.put("dueDate", dueDate);
        task.put("dueDateTimestamp", dueDateTimestamp);
        task.put("priority", priority);
        task.put("category", category);
        task.put("status", "Pending");
        task.put("createdAt", System.currentTimeMillis());

        btnSaveTask.setEnabled(false);
        btnSaveTask.setText("Saving...");

        db.collection("tasks")
                .add(task)
                .addOnSuccessListener(documentReference -> {

                    Toast.makeText(
                            AddTaskActivity.this,
                            "Task saved successfully!",
                            Toast.LENGTH_LONG
                    ).show();

                    finish();
                })
                .addOnFailureListener(e -> {

                    btnSaveTask.setEnabled(true);
                    btnSaveTask.setText("Save Task");

                    Toast.makeText(
                            AddTaskActivity.this,
                            "Failed to save task: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }
}
