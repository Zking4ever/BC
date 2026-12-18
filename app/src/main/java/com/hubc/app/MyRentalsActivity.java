package com.hubc.app;

import android.graphics.Color;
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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

public class MyRentalsActivity extends AppCompatActivity {

    private final List<Rental> allRentals = new ArrayList<>();
    private final RentalAdapter adapter = new RentalAdapter();
    private boolean showActive = true;

    private RecyclerView rvRentals;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_my_rentals);

        // Header goes under the status bar; bottom keeps clear of the navigation bar
        View header = findViewById(R.id.header);
        float d = getResources().getDisplayMetrics().density;
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, 0, bars.right, bars.bottom);
            header.setPadding((int) (20 * d), bars.top + (int) (24 * d),
                    (int) (20 * d), (int) (24 * d));
            return insets;
        });

        rvRentals = findViewById(R.id.rvRentals);
        tvEmpty = findViewById(R.id.tvEmpty);
        rvRentals.setLayoutManager(new LinearLayoutManager(this));
        rvRentals.setAdapter(adapter);

        loadMockRentals();
        refresh();

        // Active / History tabs
        ChipGroup chipGroup = findViewById(R.id.chipGroupTabs);
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            showActive = checkedIds.get(0) == R.id.chipActive;
            refresh();
        });

        // Bottom navigation
        BottomNavigationView nav = findViewById(R.id.bottomNav);
        nav.setSelectedItemId(R.id.nav_rentals);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_rentals) return true;
            if (id == R.id.nav_home) {
                finish(); // back to the Home screen
                return true;
            }
            Toast.makeText(this, item.getTitle() + ": coming soon",
                    Toast.LENGTH_SHORT).show();
            return false;
        });
    }

    private void refresh() {
        List<Rental> list = new ArrayList<>();
        for (Rental r : allRentals) {
            if (r.isActive() == showActive) list.add(r);
        }
        adapter.setRentals(list);

        boolean empty = list.isEmpty();
        tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        rvRentals.setVisibility(empty ? View.GONE : View.VISIBLE);
        tvEmpty.setText(showActive
                ? "No active rentals yet 📚\nRent a book from the Home screen"
                : "No past rentals yet");
    }

    // Temporary data. Later this comes from GET /api/v1/rentals (Retrofit).
    // The backend decides the status; the app only displays it.
    private void loadMockRentals() {
        allRentals.add(new Rental("Atomic Habits", "James Clear", "Self-help",
                2, 60, Rental.ACTIVE, "Due in 9 days"));
        allRentals.add(new Rental("The Alchemist", "Paulo Coelho", "Fiction",
                1, 20, Rental.DUE_SOON, "Due tomorrow"));
        allRentals.add(new Rental("Sapiens", "Yuval Noah Harari", "History",
                4, 140, Rental.ACTIVE, "Due in 21 days"));
        allRentals.add(new Rental("Deep Work", "Cal Newport", "Self-help",
                2, 56, Rental.RETURNED, "Returned on 20 Nov"));
        allRentals.add(new Rental("Things Fall Apart", "Chinua Achebe", "Fiction",
                1, 20, Rental.RETURNED, "Returned on 3 Nov"));
    }
}