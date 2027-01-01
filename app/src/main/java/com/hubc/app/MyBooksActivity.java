package com.hubc.app;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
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
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

public class MyBooksActivity extends AppCompatActivity {

    private final List<Book> listedBooks = new ArrayList<>();
    private final List<Book> wishlistBooks = new ArrayList<>();
    private final BookAdapter adapter = new BookAdapter();

    private boolean showListed = true;
    private RecyclerView rvMyBooks;
    private TextView tvEmpty, tvSectionTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_my_books);

        View header = findViewById(R.id.header);
        float d = getResources().getDisplayMetrics().density;
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, 0, bars.right, bars.bottom);
            header.setPadding((int) (20 * d), bars.top + (int) (24 * d),
                    (int) (20 * d), (int) (24 * d));
            return insets;
        });

        rvMyBooks = findViewById(R.id.rvMyBooks);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvSectionTitle = findViewById(R.id.tvSectionTitle);

        rvMyBooks.setLayoutManager(new GridLayoutManager(this, 2));
        rvMyBooks.setNestedScrollingEnabled(false);
        rvMyBooks.setAdapter(adapter);

        loadMockData();
        refresh();

        ChipGroup chipGroup = findViewById(R.id.chipGroupTabs);
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            showListed = checkedIds.get(0) == R.id.chipListed;
            refresh();
        });

        // Bottom navigation (shared helper)
        NavHelper.setup(this, (BottomNavigationView) findViewById(R.id.bottomNav),
                R.id.nav_books);
    }

    private void refresh() {
        List<Book> currentList = showListed ? listedBooks : wishlistBooks;
        adapter.setBooks(currentList);

        boolean empty = currentList.isEmpty();
        tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        rvMyBooks.setVisibility(empty ? View.GONE : View.VISIBLE);

        if (showListed) {
            tvSectionTitle.setText("Your Shared Books (" + listedBooks.size() + ")");
            tvEmpty.setText("No books listed yet 📖\nShare your bookshelf with readers nearby");
        } else {
            tvSectionTitle.setText("Saved Wishlist (" + wishlistBooks.size() + ")");
            tvEmpty.setText("Your wishlist is empty ⭐\nExplore and save books you want to read");
        }
    }

    private void loadMockData() {
        listedBooks.add(new Book("Atomic Habits", "James Clear", "Self-help", 30, true, R.drawable.atomic_habits));
        listedBooks.add(new Book("The Alchemist", "Paulo Coelho", "Fiction", 20, true, R.drawable.the_alchemist));
        listedBooks.add(new Book("Sapiens", "Yuval Noah Harari", "History", 35, true, R.drawable.sapiens));
        listedBooks.add(new Book("Deep Work", "Cal Newport", "Self-help", 28, false, R.drawable.deep_work));

        wishlistBooks.add(new Book("The Lean Startup", "Eric Ries", "Business", 30, true, R.drawable.the_lean_startup));
        wishlistBooks.add(new Book("Things Fall Apart", "Chinua Achebe", "Fiction", 20, true, R.drawable.things_fall_apart));
    }
}
