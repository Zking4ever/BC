package com.hubc.app;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    private final List<Book> allBooks = new ArrayList<>();
    private final BookAdapter popularAdapter = new BookAdapter();
    private final BookAdapter recentAdapter = new BookAdapter();

    private String currentCategory = "All";
    private String currentQuery = "";

    private TextView tvSectionOne, tvSectionTwo, tvEmpty;
    private RecyclerView rvPopular, rvRecent;
    private EditText etSearch;
    private View btnClear;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_home);

        View header = findViewById(R.id.header);
        float d = getResources().getDisplayMetrics().density;
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, 0, bars.right, Math.max(bars.bottom, ime.bottom));
            header.setPadding((int) (20 * d), bars.top + (int) (24 * d),
                    (int) (20 * d), (int) (48 * d));
            return insets;
        });

        tvSectionOne = findViewById(R.id.tvSectionOne);
        tvSectionTwo = findViewById(R.id.tvSectionTwo);
        tvEmpty = findViewById(R.id.tvEmpty);
        rvPopular = findViewById(R.id.rvPopular);
        rvRecent = findViewById(R.id.rvRecent);
        etSearch = findViewById(R.id.etSearch);
        btnClear = findViewById(R.id.btnClear);

        setupList(rvPopular, popularAdapter);
        setupList(rvRecent, recentAdapter);

        loadMockBooks();
        refresh();

        ChipGroup chipGroup = findViewById(R.id.chipGroup);
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            Chip chip = group.findViewById(checkedIds.get(0));
            currentCategory = chip.getText().toString();
            refresh();
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }

            @Override
            public void afterTextChanged(Editable s) {
                currentQuery = s.toString().trim().toLowerCase(Locale.ROOT);
                btnClear.setVisibility(currentQuery.isEmpty() ? View.GONE : View.VISIBLE);
                refresh();
            }
        });

        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                InputMethodManager imm =
                        (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                imm.hideSoftInputFromWindow(etSearch.getWindowToken(), 0);
                etSearch.clearFocus();
                return true;
            }
            return false;
        });

        btnClear.setOnClickListener(v -> etSearch.setText(""));

        // Bottom navigation
        BottomNavigationView nav = findViewById(R.id.bottomNav);
        nav.setSelectedItemId(R.id.nav_home);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) return true;
            if (id == R.id.nav_rentals) {
                startActivity(new Intent(this, MyRentalsActivity.class));
                return false; // Home stays highlighted
            }
            Toast.makeText(this, item.getTitle() + ": coming soon",
                    Toast.LENGTH_SHORT).show();
            return false;
        });
    }

    private void setupList(RecyclerView rv, BookAdapter adapter) {
        rv.setLayoutManager(new GridLayoutManager(this, 2));
        rv.setNestedScrollingEnabled(false);
        rv.setAdapter(adapter);
    }

    private void refresh() {
        List<Book> filtered = new ArrayList<>();
        for (Book b : allBooks) {
            boolean categoryOk = currentCategory.equals("All")
                    || b.getCategory().equals(currentCategory);
            boolean queryOk = currentQuery.isEmpty()
                    || b.getTitle().toLowerCase(Locale.ROOT).contains(currentQuery)
                    || b.getAuthor().toLowerCase(Locale.ROOT).contains(currentQuery);
            if (categoryOk && queryOk) filtered.add(b);
        }

        boolean empty = filtered.isEmpty();
        boolean searching = !currentQuery.isEmpty();

        tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        tvSectionOne.setVisibility(empty ? View.GONE : View.VISIBLE);
        rvPopular.setVisibility(empty ? View.GONE : View.VISIBLE);

        boolean showSecond = !empty && !searching;
        tvSectionTwo.setVisibility(showSecond ? View.VISIBLE : View.GONE);
        rvRecent.setVisibility(showSecond ? View.VISIBLE : View.GONE);

        if (searching) {
            tvSectionOne.setText("Results (" + filtered.size() + ")");
            popularAdapter.setBooks(filtered);
            recentAdapter.setBooks(new ArrayList<>());
        } else {
            tvSectionOne.setText("Popular near you");
            popularAdapter.setBooks(
                    new ArrayList<>(filtered.subList(0, Math.min(4, filtered.size()))));

            List<Book> recent = new ArrayList<>(filtered);
            Collections.reverse(recent);
            if (recent.size() > 4) recent = new ArrayList<>(recent.subList(0, 4));
            recentAdapter.setBooks(recent);
        }
    }

    // Temporary data. Later this comes from GET /api/v1/books (Retrofit).
    private void loadMockBooks() {
        allBooks.add(new Book("Atomic Habits", "James Clear", "Self-help", 30, true));
        allBooks.add(new Book("Things Fall Apart", "Chinua Achebe", "Fiction", 20, true));
        allBooks.add(new Book("Fiker Eske Mekabir", "Haddis Alemayehu", "Fiction", 25, false));
        allBooks.add(new Book("The Alchemist", "Paulo Coelho", "Fiction", 20, true));
        allBooks.add(new Book("Deep Work", "Cal Newport", "Self-help", 28, true));
        allBooks.add(new Book("Sapiens", "Yuval Noah Harari", "History", 35, true));
        allBooks.add(new Book("Rich Dad Poor Dad", "Robert Kiyosaki", "Business", 25, false));
        allBooks.add(new Book("The Lean Startup", "Eric Ries", "Business", 30, true));
    }
}