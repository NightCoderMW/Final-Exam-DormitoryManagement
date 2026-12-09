package com.example.dormitory;

import android.app.DatePickerDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.text.InputType;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/** Small helper methods shared by all activities. */
public final class Utils {
    private Utils() {}

    public static void toast(Context c, String message) {
        Toast.makeText(c, message, Toast.LENGTH_SHORT).show();
    }

    /** Fills a Spinner with a String array using the app's custom item layouts. */
    public static void setupSpinner(Context c, Spinner spinner, String[] items) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(c, R.layout.item_spinner, items);
        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        spinner.setAdapter(adapter);
    }

    public static void setSpinnerSelection(Spinner spinner, String value) {
        for (int i = 0; i < spinner.getCount(); i++) {
            if (spinner.getItemAtPosition(i).toString().equals(value)) {
                spinner.setSelection(i);
                return;
            }
        }
    }

    /** Colors a TextView as a status badge: green = good, red = bad, amber = pending/neutral. */
    public static void applyBadge(TextView tv, String status) {
        tv.setText(status);
        int bg;
        int text;
        switch (status == null ? "" : status) {
            case "Available":
            case "Good":
            case "Handed Over":
            case "Collected":
            case "Completed":
            case "Paired":
                bg = R.drawable.bg_badge_green;
                text = R.color.badge_green_text;
                break;
            case "Occupied":
            case "Damaged":
                bg = R.drawable.bg_badge_red;
                text = R.color.badge_red_text;
                break;
            default:
                bg = R.drawable.bg_badge_amber;
                text = R.color.badge_amber_text;
        }
        tv.setBackgroundResource(bg);
        tv.setTextColor(ContextCompat.getColor(tv.getContext(), text));
    }

    /** Reads the uid from the Intent extra; falls back to the signed-in Firebase user. */
    public static String resolveUid(Intent intent) {
        String uid = intent == null ? null : intent.getStringExtra(Constants.EXTRA_UID);
        if (uid != null && !uid.isEmpty()) return uid;
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        return user == null ? "" : user.getUid();
    }

    /** Converts "0812-3456" or "+62 812..." into international digits "62812...". */
    public static String normalizePhone(String raw) {
        String digits = raw == null ? "" : raw.replaceAll("[^0-9]", "");
        if (digits.startsWith("0")) digits = "62" + digits.substring(1);
        return digits;
    }

    /** Eye icon: toggles a password EditText between hidden and visible text. */
    public static void setupPasswordToggle(final EditText field, final ImageView eye) {
        final Typeface font = ResourcesCompat.getFont(field.getContext(), R.font.plus_jakarta_sans_regular);
        final boolean[] visible = {false};
        field.setTypeface(font);
        eye.setImageResource(R.drawable.ic_eye_off);
        eye.setOnClickListener(v -> {
            visible[0] = !visible[0];
            int variation = visible[0] ? InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                    : InputType.TYPE_TEXT_VARIATION_PASSWORD;
            field.setInputType(InputType.TYPE_CLASS_TEXT | variation);
            field.setTypeface(font); // setInputType resets the font, so set it again
            field.setSelection(field.getText().length());
            eye.setImageResource(visible[0] ? R.drawable.ic_eye : R.drawable.ic_eye_off);
        });
    }

    /** Medium-strength password: at least 6 characters, with at least one letter and one number. */
    public static boolean isPasswordStrong(String password) {
        return password.length() >= 6 && password.matches(".*[A-Za-z].*") && password.matches(".*[0-9].*");
    }

    public static String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    /** Implicit Intent: opens WhatsApp (or browser) chat with a prefilled message. */
    public static void openWhatsApp(Context c, String phone, String message) {
        try {
            Uri uri = Uri.parse("https://wa.me/" + phone + "?text=" + Uri.encode(message));
            c.startActivity(new Intent(Intent.ACTION_VIEW, uri));
        } catch (ActivityNotFoundException e) {
            toast(c, "WhatsApp or a browser is not available");
        }
    }

    /** Implicit Intent: opens an email app with a prefilled message. */
    public static void sendEmail(Context c, String to, String subject, String body) {
        Intent i = new Intent(Intent.ACTION_SENDTO);
        i.setData(Uri.parse("mailto:"));
        i.putExtra(Intent.EXTRA_EMAIL, new String[]{to});
        i.putExtra(Intent.EXTRA_SUBJECT, subject);
        i.putExtra(Intent.EXTRA_TEXT, body);
        try {
            c.startActivity(i);
        } catch (ActivityNotFoundException e) {
            toast(c, "No email app installed");
        }
    }

    /** Shows a DatePicker (today or later) and writes yyyy-MM-dd into the EditText. */
    public static void showDatePicker(Context c, final EditText target) {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(c, (view, year, month, day) ->
                target.setText(String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day)),
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dialog.show();
    }
}
