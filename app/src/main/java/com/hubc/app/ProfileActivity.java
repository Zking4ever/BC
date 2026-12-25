package com.hubc.app;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_profile);

        // Header goes under the status bar; bottom keeps clear of the navigation bar
        View header = findViewById(R.id.header);
        float d = getResources().getDisplayMetrics().density;
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, 0, bars.right, bars.bottom);
            header.setPadding((int) (20 * d), bars.top + (int) (24 * d),
                    (int) (20 * d), (int) (56 * d));
            return insets;
        });

        // Translucent pill behind the role text
        GradientDrawable pill = new GradientDrawable();
        pill.setColor(Color.parseColor("#33FFFFFF"));
        pill.setCornerRadius(20 * d);
        findViewById(R.id.tvRole).setBackground(pill);

        // Menu rows (screens come later)
        int[] rowIds = {R.id.rowEdit, R.id.rowAddresses, R.id.rowPayments,
                R.id.rowNotifications, R.id.rowHelp};
        for (int id : rowIds) {
            TextView row = findViewById(id);
            row.setOnClickListener(v -> Toast.makeText(this,
                    row.getText().toString().substring(1).trim() + ": coming soon",
                    Toast.LENGTH_SHORT).show());
        }

        // Log out with a confirmation popup
        findViewById(R.id.btnLogout).setOnClickListener(v ->
                new MaterialAlertDialogBuilder(this)
                        .setTitle("Log out?")
                        .setMessage("You will need to log in again.")
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Log out", (dialog, which) -> {
                            UserPrefs.logout(this);
                            // TODO: also delete the saved token here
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

    private void loadUserData() {
        String name = UserPrefs.getCurrentName(this);
        String phone = UserPrefs.getCurrentPhone(this);
        ((TextView) findViewById(R.id.tvName)).setText(name);
        ((TextView) findViewById(R.id.tvPhone)).setText(phone);
        String avatarLetter = (name != null && !name.isEmpty()) ? name.substring(0, 1).toUpperCase() : "A";
        ((TextView) findViewById(R.id.tvAvatar)).setText(avatarLetter);
    }
}
