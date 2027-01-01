package com.hubc.app;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class BookAdapter extends RecyclerView.Adapter<BookAdapter.BookViewHolder> {

    static final String[][] COVER_COLORS = {
            {"#0F766E", "#14B8A6"},
            {"#6D28D9", "#A78BFA"},
            {"#B45309", "#F59E0B"},
            {"#1D4ED8", "#60A5FA"},
            {"#BE185D", "#F472B6"},
            {"#4D7C0F", "#65A30D"}
    };

    private final List<Book> books = new ArrayList<>();

    public void setBooks(List<Book> newBooks) {
        books.clear();
        books.addAll(newBooks);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_book, parent, false);
        return new BookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        Book book = books.get(position);
        float d = holder.itemView.getResources().getDisplayMetrics().density;

        if (book.getImageResId() != 0) {
            holder.cover.setBackgroundResource(book.getImageResId());
            holder.tvInitial.setVisibility(View.GONE);
        } else {
            String[] pair = COVER_COLORS[Math.abs(book.getTitle().hashCode()) % COVER_COLORS.length];
            GradientDrawable cover = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    new int[]{Color.parseColor(pair[0]), Color.parseColor(pair[1])});
            holder.cover.setBackground(cover);
            holder.tvInitial.setVisibility(View.VISIBLE);
            holder.tvInitial.setText(book.getTitle().substring(0, 1).toUpperCase());
        }

        GradientDrawable tag = new GradientDrawable();
        tag.setColor(Color.parseColor("#55000000"));
        tag.setCornerRadius(12 * d);
        holder.tvCategory.setBackground(tag);
        holder.tvCategory.setText(book.getCategory());

        holder.tvTitle.setText(book.getTitle());
        holder.tvAuthor.setText(book.getAuthor());
        holder.tvPrice.setText("ETB " + book.getPricePerWeek() + "/wk");

        GradientDrawable pill = new GradientDrawable();
        pill.setCornerRadius(12 * d);
        if (book.isAvailable()) {
            pill.setColor(Color.parseColor("#E8F5E9"));
            holder.tvStatus.setTextColor(Color.parseColor("#2E7D32"));
            holder.tvStatus.setText("Available");
        } else {
            pill.setColor(Color.parseColor("#FFEBEE"));
            holder.tvStatus.setTextColor(Color.parseColor("#C62828"));
            holder.tvStatus.setText("Rented");
        }
        holder.tvStatus.setBackground(pill);

        holder.itemView.animate().cancel();
        holder.itemView.setAlpha(0f);
        holder.itemView.setTranslationY(40f);
        holder.itemView.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(350)
                .setStartDelay(Math.min(position, 6) * 60L)
                .start();

        // Open the Book Details screen
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), BookDetailsActivity.class);
            intent.putExtra(BookDetailsActivity.EXTRA_TITLE, book.getTitle());
            intent.putExtra(BookDetailsActivity.EXTRA_AUTHOR, book.getAuthor());
            intent.putExtra(BookDetailsActivity.EXTRA_CATEGORY, book.getCategory());
            intent.putExtra(BookDetailsActivity.EXTRA_PRICE, book.getPricePerWeek());
            intent.putExtra(BookDetailsActivity.EXTRA_AVAILABLE, book.isAvailable());
            intent.putExtra(BookDetailsActivity.EXTRA_IMAGE, book.getImageResId());
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return books.size();
    }

    static class BookViewHolder extends RecyclerView.ViewHolder {
        final View cover;
        final TextView tvInitial, tvCategory, tvTitle, tvAuthor, tvPrice, tvStatus;

        BookViewHolder(@NonNull View itemView) {
            super(itemView);
            cover = itemView.findViewById(R.id.cover);
            tvInitial = itemView.findViewById(R.id.tvInitial);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvAuthor = itemView.findViewById(R.id.tvAuthor);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
    }
}