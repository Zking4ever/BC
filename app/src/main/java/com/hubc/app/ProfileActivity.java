package com.hubc.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;

public class ProfileActivity extends AppCompatActivity {

    private ActivityResultLauncher<String> pickImageLauncher;
    private ImageView ivAvatar;
    private TextView tvAvatar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_profile);

        View header = findViewById(R.id.header);
        float d = getResources().getDisplayMetrics().density;
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, 0, bars.right, bars.bottom);
            return insets;
        });

        // Translucent pill behind the role text
        GradientDrawable pill = new GradientDrawable();
        pill.setColor(Color.parseColor("#33FFFFFF"));
        pill.setCornerRadius(20 * d);
        findViewById(R.id.tvRole).setBackground(pill);

        ivAvatar = findViewById(R.id.ivAvatar);
        tvAvatar = findViewById(R.id.tvAvatar);
        View avatarContainer = findViewById(R.id.avatarContainer);

        // Image picker for custom profile picture
        pickImageLauncher = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) {
                try {
                    getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                } catch (Exception e) {
                    // Ignored if persistent permission is not required
                }
                UserPrefs.saveAvatarUri(this, uri.toString());
                loadUserData();
                Toast.makeText(this, "Profile picture updated successfully", Toast.LENGTH_SHORT).show();
            }
        });

        avatarContainer.setOnClickListener(v -> pickImageLauncher.launch("image/*"));

        // Action rows (opens their respective dialogs)
        findViewById(R.id.rowEdit).setOnClickListener(v -> showEditProfileDialog());
        findViewById(R.id.rowAddresses).setOnClickListener(v -> showAddressDialog());
        findViewById(R.id.rowPayments).setOnClickListener(v -> showPaymentDialog());
        findViewById(R.id.rowNotifications).setOnClickListener(v -> showNotificationSettingsDialog());
        findViewById(R.id.rowHelp).setOnClickListener(v -> showHelpDialog());

        // Stat shortcuts
        findViewById(R.id.statRead).setOnClickListener(v ->
                new MaterialAlertDialogBuilder(this)
                        .setTitle("Reading History")
                        .setMessage("You have completed 12 books this year!\n\n• Fiction: 5 books\n• Self-help: 4 books\n• History & Business: 3 books")
                        .setPositiveButton("Close", null)
                        .show());

        findViewById(R.id.statRentals).setOnClickListener(v -> {
            Intent intent = new Intent(this, MyRentalsActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });

        findViewById(R.id.statSaved).setOnClickListener(v -> {
            Intent intent = new Intent(this, MyBooksActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });

        // Log out with confirmation popup
        findViewById(R.id.btnLogout).setOnClickListener(v ->
                new MaterialAlertDialogBuilder(this)
                        .setTitle("Log out?")
                        .setMessage("You will need to log in again.")
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Log out", (dialog, which) -> {
                            UserPrefs.logout(this);
                            Intent intent = new Intent(this, MainActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                                    | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                        })
                        .show());

        NavHelper.setup(this, (BottomNavigationView) findViewById(R.id.bottomNav),
                R.id.nav_profile);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserData();
    }

    private void showNotificationSettingsDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_notifications, null);
        MaterialSwitch switchPush = dialogView.findViewById(R.id.switchPush);
        MaterialSwitch switchDue = dialogView.findViewById(R.id.switchDue);
        MaterialSwitch switchRecs = dialogView.findViewById(R.id.switchRecs);

        SharedPreferences prefs = UserPrefs.getPrefs(this);
        switchPush.setChecked(prefs.getBoolean("notif_push", true));
        switchDue.setChecked(prefs.getBoolean("notif_due", true));
        switchRecs.setChecked(prefs.getBoolean("notif_recs", false));

        new MaterialAlertDialogBuilder(this)
                .setView(dialogView)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {
                    prefs.edit()
                            .putBoolean("notif_push", switchPush.isChecked())
                            .putBoolean("notif_due", switchDue.isChecked())
                            .putBoolean("notif_recs", switchRecs.isChecked())
                            .apply();
                    Toast.makeText(this, "Notification preferences saved!", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void showAddressDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_address, null);
        TextInputEditText etStreet = dialogView.findViewById(R.id.etStreet);
        TextInputEditText etCity = dialogView.findViewById(R.id.etCity);

        SharedPreferences prefs = UserPrefs.getPrefs(this);
        String street = prefs.getString("saved_street", "");
        String city = prefs.getString("saved_city", "");
        if (!street.isEmpty()) etStreet.setText(street);
        if (!city.isEmpty()) etCity.setText(city);

        new MaterialAlertDialogBuilder(this)
                .setView(dialogView)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save Address", (dialog, which) -> {
                    String s = etStreet.getText() != null ? etStreet.getText().toString().trim() : "";
                    String c = etCity.getText() != null ? etCity.getText().toString().trim() : "";
                    prefs.edit()
                            .putString("saved_street", s)
                            .putString("saved_city", c)
                            .apply();
                    Toast.makeText(this, "Delivery address saved!", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void showPaymentDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_payment, null);
        TextInputEditText etAccount = dialogView.findViewById(R.id.etAccount);

        SharedPreferences prefs = UserPrefs.getPrefs(this);
        String account = prefs.getString("saved_account", "");
        if (!account.isEmpty()) etAccount.setText(account);

        new MaterialAlertDialogBuilder(this)
                .setView(dialogView)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save Payment", (dialog, which) -> {
                    String acc = etAccount.getText() != null ? etAccount.getText().toString().trim() : "";
                    prefs.edit()
                            .putString("saved_account", acc)
                            .apply();
                    Toast.makeText(this, "Payment method saved!", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void showEditProfileDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_profile, null);
        TextInputEditText etEditName = dialogView.findViewById(R.id.etEditName);
        TextInputEditText etEditPhone = dialogView.findViewById(R.id.etEditPhone);

        etEditName.setText(UserPrefs.getCurrentName(this));
        etEditPhone.setText(UserPrefs.getCurrentPhone(this));

        new MaterialAlertDialogBuilder(this)
                .setView(dialogView)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save Changes", (dialog, which) -> {
                    String newName = etEditName.getText() != null ? etEditName.getText().toString().trim() : "";
                    String newPhone = etEditPhone.getText() != null ? etEditPhone.getText().toString().trim() : "";

                    if (!newName.isEmpty()) {
                        SharedPreferences prefs = UserPrefs.getPrefs(this);
                        prefs.edit()
                                .putString("current_name", newName)
                                .putString("current_phone", newPhone)
                                .apply();
                        loadUserData();
                        Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void showHelpDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_help, null);
        new MaterialAlertDialogBuilder(this)
                .setView(dialogView)
                .setPositiveButton("Close", null)
                .show();
    }

    private void loadUserData() {
        String name = UserPrefs.getCurrentName(this);
        String phone = UserPrefs.getCurrentPhone(this);
        ((TextView) findViewById(R.id.tvName)).setText(name);
        ((TextView) findViewById(R.id.tvPhone)).setText(phone);

        String avatarUriStr = UserPrefs.getAvatarUri(this);
        if (avatarUriStr != null && !avatarUriStr.isEmpty()) {
            tvAvatar.setVisibility(View.GONE);
            ivAvatar.setVisibility(View.VISIBLE);
            Glide.with(this)
                    .load(Uri.parse(avatarUriStr))
                    .circleCrop()
                    .into(ivAvatar);
        } else {
            ivAvatar.setVisibility(View.GONE);
            tvAvatar.setVisibility(View.VISIBLE);
            String avatarLetter = (name != null && !name.isEmpty()) ? name.substring(0, 1).toUpperCase() : "A";
            tvAvatar.setText(avatarLetter);
        }
    }
}