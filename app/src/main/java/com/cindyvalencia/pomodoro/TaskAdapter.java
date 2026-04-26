package com.cindyvalencia.pomodoro;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;

public class TaskAdapter extends ArrayAdapter<Task> {

    private final Runnable onDataChanged;

    public TaskAdapter(Context context, ArrayList<Task> tasks, Runnable onDataChanged) {
        super(context, 0, tasks);
        this.onDataChanged = onDataChanged;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        Task task = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.list_item_task, parent, false);
        }

        TextView tvTaskName = convertView.findViewById(R.id.tv_task_name);
        CheckBox cbTask = convertView.findViewById(R.id.cb_task);

        tvTaskName.setText(task.getName());
        cbTask.setChecked(task.isDone());

        updateStrikeThrough(tvTaskName, task.isDone());

        cbTask.setOnClickListener(v -> {
            task.setDone(cbTask.isChecked());
            updateStrikeThrough(tvTaskName, task.isDone());
            if (onDataChanged != null) {
                onDataChanged.run();
            }
        });

        return convertView;
    }

    private void updateStrikeThrough(TextView tv, boolean isDone) {
        if (isDone) {
            tv.setPaintFlags(tv.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            tv.setPaintFlags(tv.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
        }
    }
}