package com.example.dormitory.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.example.dormitory.R;
import com.example.dormitory.Utils;
import com.example.dormitory.models.ScheduleModel;

import java.util.List;

/** Shows Moving In schedules in the Admin "Manage Schedules" list. */
public class ScheduleAdapter extends ArrayAdapter<ScheduleModel> {

    public ScheduleAdapter(@NonNull Context context, @NonNull List<ScheduleModel> schedules) {
        super(context, 0, schedules);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_schedule, parent, false);
        }
        ScheduleModel s = getItem(position);
        if (s != null) {
            ((TextView) convertView.findViewById(R.id.tvScheduleStudent)).setText(s.getStudentName());
            ((TextView) convertView.findViewById(R.id.tvScheduleInfo)).setText(
                    "Room " + s.getRoomNumber() + "  |  " + s.getDate() + "  |  " + s.getTimeSlot());
            Utils.applyBadge(convertView.findViewById(R.id.tvScheduleStatus), s.getStatus());
        }
        return convertView;
    }
}
