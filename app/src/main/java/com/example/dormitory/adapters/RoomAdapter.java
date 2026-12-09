package com.example.dormitory.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.example.dormitory.R;
import com.example.dormitory.Utils;
import com.example.dormitory.models.RoomModel;

import java.util.List;

/** Shows rooms as cards. Used by SelectRoomActivity and ManageRoomActivity. */
public class RoomAdapter extends ArrayAdapter<RoomModel> {

    private int selectedPosition = -1;

    public RoomAdapter(@NonNull Context context, @NonNull List<RoomModel> rooms) {
        super(context, 0, rooms);
    }

    public void setSelectedPosition(int position) {
        this.selectedPosition = position;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_room, parent, false);
        }
        RoomModel room = getItem(position);
        LinearLayout card = convertView.findViewById(R.id.cardRoom);
        TextView tvNumber = convertView.findViewById(R.id.tvRoomNumber);
        TextView tvInfo = convertView.findViewById(R.id.tvRoomInfo);
        TextView tvStatus = convertView.findViewById(R.id.tvRoomStatus);

        if (room != null) {
            tvNumber.setText("Room " + room.getRoomNumber());
            String lock = "None".equals(room.getGenderLock()) ? "Open to all genders" : room.getGenderLock() + " only";
            tvInfo.setText(room.getType() + "  |  " + room.getCurrentOccupants() + "/" + room.getCapacity()
                    + " occupants  |  " + lock);
            Utils.applyBadge(tvStatus, room.getStatus());
        }
        card.setBackgroundResource(position == selectedPosition ? R.drawable.bg_card_selected : R.drawable.bg_card);
        return convertView;
    }
}
