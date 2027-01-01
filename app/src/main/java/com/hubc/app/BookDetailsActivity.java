package com.hubc.app;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;

import java.util.Locale;

public class BookDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_TITLE = "title";
    public static final String EXTRA_AUTHOR = "author";
    public static final String EXTRA_CATEGORY = "category";
    public static final String EXTRA_PRICE = "price";
    public static final String EXTRA_AVAILABLE = "available";
    public static final String EXTRA_IMAGE = "image";

    private int pricePerWeek;
    private int weeks = 1;
    private TextView tvTotal, tvTotalLabel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_book_details);

        String title = getIntent().getStringExtra(EXTRA_TITLE);
        String author = getIntent().getStringExtra(EXTRA_AUTHOR);
        String category = getIntent().getStringExtra(EXTRA_CATEGORY);
        pricePerWeek = getIntent().getIntExtra(EXTRA_PRICE, 0);
        boolean available = getIntent().getBooleanExtra(EXTRA_AVAILABLE, false);
        int imageResId = getIntent().getIntExtra(EXTRA_IMAGE, 0);

        if (title == null) title = "Book";
        if (author == null) author = "";
        if (category == null) category = "";

        float d = getResources().getDisplayMetrics().density;

        // Keep the back button below the status bar; keep the bottom bar above the nav bar
        View backButton = findViewById(R.id.btnBack);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, 0, bars.right, bars.bottom);
            ViewGroup.MarginLayoutParams lp =
                    (ViewGroup.MarginLayoutParams) backButton.getLayoutParams();
            lp.topMargin = bars.top + (int) (12 * d);
            backButton.setLayoutParams(lp);
            return insets;
        });

        View coverView = findViewById(R.id.cover);
        TextView tvInitial = findViewById(R.id.tvInitial);

        if (imageResId != 0) {
            coverView.setBackgroundResource(imageResId);
            tvInitial.setVisibility(View.GONE);
        } else {
            // Gradient cover (same colors as the card on the Home screen)
            String[] pair = BookAdapter.COVER_COLORS[
                    Math.abs(title.hashCode()) % BookAdapter.COVER_COLORS.length];
            GradientDrawable cover = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    new int[]{Color.parseColor(pair[0]), Color.parseColor(pair[1])});
            float r = 32 * d;
            cover.setCornerRadii(new float[]{0, 0, 0, 0, r, r, r, r});
            coverView.setBackground(cover);
            tvInitial.setText(title.substring(0, 1).toUpperCase());
            tvInitial.setVisibility(View.VISIBLE);
        }

        // Round semi-transparent back button
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(Color.parseColor("#55000000"));
        backButton.setBackground(circle);
        backButton.setOnClickListener(v -> finish());

        // Category tag
        TextView tvCategory = findViewById(R.id.tvCategory);
        GradientDrawable tag = new GradientDrawable();
        tag.setColor(Color.parseColor("#55000000"));
        tag.setCornerRadius(14 * d);
        tvCategory.setBackground(tag);
        tvCategory.setText(category);

        ((TextView) findViewById(R.id.tvTitle)).setText(title);
        ((TextView) findViewById(R.id.tvAuthor)).setText("by " + author);
        ((TextView) findViewById(R.id.tvPriceWeek)).setText("ETB " + pricePerWeek + " / week");

        // Availability pill
        TextView tvStatus = findViewById(R.id.tvStatus);
        GradientDrawable pill = new GradientDrawable();
        pill.setCornerRadius(16 * d);
        if (available) {
            pill.setColor(Color.parseColor("#E8F5E9"));
            tvStatus.setTextColor(Color.parseColor("#2E7D32"));
            tvStatus.setText("Available");
        } else {
            pill.setColor(Color.parseColor("#FFEBEE"));
            tvStatus.setTextColor(Color.parseColor("#C62828"));
            tvStatus.setText("Currently rented");
        }
        tvStatus.setBackground(pill);

        // TODO: the real description comes from the backend (GET /api/v1/books/{id})
        ((TextView) findViewById(R.id.tvDescription)).setText(
                "\"" + title + "\" by " + author + " is a " + category.toLowerCase(Locale.ROOT)
                        + " book shared by a HUBC reader. After you rent it, HUBC delivers it "
                        + "to you and collects it again when your rental period ends.");

        tvTotal = findViewById(R.id.tvTotal);
        tvTotalLabel = findViewById(R.id.tvTotalLabel);
        updateTotal();

        // Rental period chips
        ChipGroup chipGroup = findViewById(R.id.chipGroupDuration);
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chip1w) weeks = 1;
            else if (id == R.id.chip2w) weeks = 2;
            else weeks = 4;
            updateTotal();
        });

        // Rent button
        MaterialButton btnRent = findViewById(R.id.btnRent);
        if (!available) {
            btnRent.setEnabled(false);
            btnRent.setText("Currently rented");
        }
        final String bookTitle = title;
        btnRent.setOnClickListener(v -> {
            // TODO: POST /api/v1/rentals with the book id and the number of weeks
            Toast.makeText(this,
                    "Rental request for \"" + bookTitle + "\" (" + weeks + " wk) - demo",
                    Toast.LENGTH_LONG).show();
        });
    }

    private void updateTotal() {
        tvTotalLabel.setText("Total for " + weeks + (weeks == 1 ? " week" : " weeks"));
        tvTotal.setText("ETB " + (pricePerWeek * weeks));
    }
}