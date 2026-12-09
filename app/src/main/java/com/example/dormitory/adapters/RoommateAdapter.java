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

/** Shows roommate candidates on the Find Roommate board, with WhatsApp and Pair buttons. */
public class RoommateAdapter extends ArrayAdapter<StudentModel> {

    public interface Listener {
        void onWhatsAppClick(StudentModel candidate);
        void onPairClick(StudentModel candidate);
    }

    private final Listener listener;

    public RoommateAdapter(@NonNull Context context, @NonNull List<StudentModel> candidates, Listener listener) {
        super(context, 0, candidates);
        this.listener = listener;
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_roommate, parent, false);
        }
        final StudentModel s = getItem(position);
        if (s != null) {
            ((TextView) convertView.findViewById(R.id.tvRoommateName)).setText(s.getName());
            ((TextView) convertView.findViewById(R.id.tvRoommateInfo)).setText(
                    s.getMajor() + "  |  Batch " + s.getBatch() + "  |  " + s.getStayDuration() + " months");
            String prefs = s.getRoommatePrefs().isEmpty() ? "No preferences set" : s.getRoommatePrefs();
            ((TextView) convertView.findViewById(R.id.tvRoommatePrefs)).setText(prefs);
            Utils.applyBadge(convertView.findViewById(R.id.tvRoommateBadge), s.getRoommateStatus());

            convertView.findViewById(R.id.btnWhatsApp).setOnClickListener(v -> listener.onWhatsAppClick(s));
            convertView.findViewById(R.id.btnPair).setOnClickListener(v -> listener.onPairClick(s));
        }
        return convertView;
    }
}
