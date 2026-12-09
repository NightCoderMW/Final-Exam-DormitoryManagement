package com.example.dormitory;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.example.dormitory.activities.auth.LoginActivity;
import com.example.dormitory.models.StudentModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

/** Round profile avatar for the dashboards: tap it to open "Profile" or "Log out". */
public final class ProfileHelper {
    private ProfileHelper() {}

    /** Call once from onCreate of a dashboard. [avatar] is the round TextView at the top right. */
    public static void attach(final Activity activity, final TextView avatar) {
        final StudentModel[] holder = new StudentModel[1];
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            FirebaseFirestore.getInstance().collection(Constants.COL_STUDENTS).document(user.getUid()).get()
                    .addOnSuccessListener(doc -> {
                        holder[0] = doc.toObject(StudentModel.class);
                        if (holder[0] != null && !holder[0].getName().isEmpty()) {
                            avatar.setText(holder[0].getName().substring(0, 1).toUpperCase());
                        }
                    });
        }
        avatar.setOnClickListener(v -> showMenu(activity, avatar, holder[0]));
    }

    private static void showMenu(final Activity activity, TextView anchor, final StudentModel student) {
        PopupMenu popup = new PopupMenu(activity, anchor, Gravity.END);
        popup.getMenu().add(0, 1, 0, "Profile");
        popup.getMenu().add(0, 2, 1, "Log out");
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == 1) showProfile(activity, student);
            else logout(activity);
            return true;
        });
        popup.show();
    }

    private static void logout(Activity activity) {
        FirebaseAuth.getInstance().signOut();
        Intent intent = new Intent(activity, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
    }

    /** Shows the data the user entered at registration. */
    private static void showProfile(Activity activity, StudentModel s) {
        if (s == null) {
            Utils.toast(activity, "Profile is still loading, please try again");
            return;
        }
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(activity, 24);
        box.setPadding(pad, dp(activity, 8), pad, 0);

        addRow(box, "Full name", s.getName());
        addRow(box, "Student ID", s.getStudentId());
        addRow(box, "Email", s.getEmail());
        addRow(box, "WhatsApp", s.getPhone());
        addRow(box, "Major", s.getMajor());
        addRow(box, "Batch", s.getBatch());
        addRow(box, "Gender", s.getGender());
        addRow(box, "Length of stay", s.getStayDuration() > 0 ? s.getStayDuration() + " months" : "-");
        addRow(box, "Role", s.getRole());

        new AlertDialog.Builder(activity)
                .setTitle("My Profile")
                .setView(box)
                .setPositiveButton("Close", null)
                .show();
    }

    private static void addRow(LinearLayout parent, String label, String value) {
        Context c = parent.getContext();
        TextView tvLabel = new TextView(c, null, 0, R.style.TextLabel);
        tvLabel.setText(label);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(c, 12);
        parent.addView(tvLabel, lp);

        TextView tvValue = new TextView(c, null, 0, R.style.TextBody);
        tvValue.setText(value == null || value.isEmpty() ? "-" : value);
        parent.addView(tvValue);
    }

    private static int dp(Context c, int value) {
        return (int) (value * c.getResources().getDisplayMetrics().density);
    }
}
