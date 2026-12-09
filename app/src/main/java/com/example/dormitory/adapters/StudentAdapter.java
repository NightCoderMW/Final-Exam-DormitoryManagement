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
import com.example.dormitory.models.StudentModel;

import java.util.List;

/** Shows students in the Admin "Manage Students" list. */
public class StudentAdapter extends ArrayAdapter<StudentModel> {

    public StudentAdapter(@NonNull Context context, @NonNull List<StudentModel> students) {
        super(context, 0, students);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_student, parent, false);
        }
        StudentModel s = getItem(position);
        if (s != null) {
            ((TextView) convertView.findViewById(R.id.tvStudentName)).setText(s.getName());
            ((TextView) convertView.findViewById(R.id.tvStudentInfo)).setText(
                    s.getStudentId() + "  |  " + s.getMajor() + "  |  " + s.getGender());
            ((TextView) convertView.findViewById(R.id.tvStudentEmail)).setText(
                    s.getEmail() + (s.getAssignedRoomId().isEmpty() ? "" : "  |  " + s.getAssignedRoomId()));
            Utils.applyBadge(convertView.findViewById(R.id.tvStudentBadge), s.getRole());
        }
        return convertView;
    }
}
