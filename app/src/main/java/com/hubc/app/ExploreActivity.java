package com.hubc.app;

import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;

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
import java.util.List;
import java.util.Locale;

public class ExploreActivity extends AppCompatActivity {

    private final List<Book> allBooks = new ArrayList<>();
    private final BookAdapter exploreAdapter = new BookAdapter();

    private String currentCategory = "All";
    private String currentQuery = "";

    private TextView tvSectionTitle, tvEmpty;
    private RecyclerView rvExplore;
    private EditText etSearch;
    private View btnClear;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_explore);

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

        tvSectionTitle = findViewById(R.id.tvSectionTitle);
        tvEmpty = findViewById(R.id.tvEmpty);
        rvExplore = findViewById(R.id.rvExplore);
        etSearch = findViewById(R.id.etSearch);
        btnClear = findViewById(R.id.btnClear);

        rvExplore.setLayoutManager(new GridLayoutManager(this, 2));
        rvExplore.setNestedScrollingEnabled(false);
        rvExplore.setAdapter(exploreAdapter);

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

        // Bottom navigation (shared helper)
        NavHelper.setup(this, (BottomNavigationView) findViewById(R.id.bottomNav),
                R.id.nav_explore);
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
        tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        rvExplore.setVisibility(empty ? View.VISIBLE : View.GONE);

        if (!currentQuery.isEmpty()) {
            tvSectionTitle.setText("Explore Results (" + filtered.size() + ")");
        } else {
            tvSectionTitle.setText("Explore Catalog (" + filtered.size() + ")");
        }
        exploreAdapter.setBooks(filtered);
    }

    private void loadMockBooks() {
        allBooks.add(new Book("Atomic Habits", "James Clear", "Self-help", 30, true, R.drawable.atomic_habits));
        allBooks.add(new Book("Things Fall Apart", "Chinua Achebe", "Fiction", 20, true, R.drawable.things_fall_apart));
        allBooks.add(new Book("Fiker Eske Mekabir", "Haddis Alemayehu", "Fiction", 25, false, R.drawable.fiker_eske_mekabir));
        allBooks.add(new Book("The Alchemist", "Paulo Coelho", "Fiction", 20, true, R.drawable.the_alchemist));
        allBooks.add(new Book("Deep Work", "Cal Newport", "Self-help", 28, true, R.drawable.sapiens));
        allBooks.add(new Book("Sapiens", "Yuval Noah Harari", "History", 35, true, R.drawable.deep_work));
        allBooks.add(new Book("Rich Dad Poor Dad", "Robert Kiyosaki", "Business", 25, false, R.drawable.rich_dad_poor_dad));
        allBooks.add(new Book("The Lean Startup", "Eric Ries", "Business", 30, true, R.drawable.the_lean_startup));
    }
}