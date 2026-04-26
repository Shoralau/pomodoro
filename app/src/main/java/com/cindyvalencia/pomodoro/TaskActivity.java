package com.cindyvalencia.pomodoro;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class TaskActivity extends AppCompatActivity {

    private ArrayList<Task> taskList;
    private TaskAdapter adapter;
    private ListView listView;
    private Button btnAddTask;
    private static final String PREFS_NAME = "PomodoroPrefs";
    private static final String KEY_TASKS = "tasks";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_task);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        listView = findViewById(R.id.listView);
        btnAddTask = findViewById(R.id.btn_add_task);

        loadTasks();

        adapter = new TaskAdapter(this, taskList, this::saveTasks);
        listView.setAdapter(adapter);

        btnAddTask.setOnClickListener(v -> showAddTaskDialog());
    }

    private void showAddTaskDialog() {
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_add_task, null);
        EditText taskInput = dialogView.findViewById(R.id.et_task_input);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setPositiveButton("Add", (d, which) -> {
                    String taskName = taskInput.getText().toString();
                    if (!taskName.isEmpty()) {
                        taskList.add(new Task(taskName));
                        adapter.notifyDataSetChanged();
                        saveTasks(); // Simpan setiap ada penambahan
                    }
                })
                .setNegativeButton("Cancel", null)
                .create();

        dialog.show();

        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawableResource(android.R.color.white);
        }

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(ContextCompat.getColor(this, R.color.blue));
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(ContextCompat.getColor(this, R.color.blue));
    }

    private void saveTasks() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        
        Set<String> set = new HashSet<>();
        for (Task task : taskList) {
            set.add(task.getName() + "|" + task.isDone());
        }
        
        editor.putStringSet(KEY_TASKS, set);
        editor.apply();
    }

    private void loadTasks() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        Set<String> set = prefs.getStringSet(KEY_TASKS, null);
        
        taskList = new ArrayList<>();
        if (set != null) {
            for (String s : set) {
                String[] parts = s.split("\\|");
                if (parts.length == 2) {
                    Task task = new Task(parts[0]);
                    task.setDone(Boolean.parseBoolean(parts[1]));
                    taskList.add(task);
                }
            }
        }
    }
}