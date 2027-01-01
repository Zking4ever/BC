package com.hubc.app;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class RentalAdapter extends RecyclerView.Adapter<RentalAdapter.RentalViewHolder> {

    private final List<Rental> rentals = new ArrayList<>();

    public void setRentals(List<Rental> newList) {
        rentals.clear();
        rentals.addAll(newList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RentalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_rental, parent, false);
        return new RentalViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RentalViewHolder holder, int position) {
        Rental r = rentals.get(position);
        float d = holder.itemView.getResources().getDisplayMetrics().density;

        if (r.getImageResId() != 0) {
            holder.ivCover.setVisibility(View.VISIBLE);
            holder.ivCover.setImageResource(r.getImageResId());
            holder.tvInitial.setVisibility(View.GONE);
            GradientDrawable mask = new GradientDrawable();
            mask.setCornerRadius(14 * d);
            holder.cover.setBackground(mask);
        } else {
            holder.ivCover.setVisibility(View.GONE);
            holder.tvInitial.setVisibility(View.VISIBLE);
            String[] pair = BookAdapter.COVER_COLORS[
                    Math.abs(r.getTitle().hashCode()) % BookAdapter.COVER_COLORS.length];
            GradientDrawable cover = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    new int[]{Color.parseColor(pair[0]), Color.parseColor(pair[1])});
            cover.setCornerRadius(14 * d);
            holder.cover.setBackground(cover);
            holder.tvInitial.setText(r.getTitle().substring(0, 1).toUpperCase());
        }

        holder.tvTitle.setText(r.getTitle());
        holder.tvAuthor.setText(r.getAuthor());
        holder.tvPeriod.setText(r.getWeeks() + (r.getWeeks() == 1 ? " week" : " weeks")
                + "  •  ETB " + r.getTotalPrice());
        holder.tvDue.setText(r.getDueText());

        // Status pill and due text color
        GradientDrawable pill = new GradientDrawable();
        pill.setCornerRadius(12 * d);
        if (r.getStatus() == Rental.ACTIVE) {
            pill.setColor(Color.parseColor("#E0F2F1"));
            holder.tvStatus.setTextColor(Color.parseColor("#0F766E"));
            holder.tvStatus.setText("Active");
            holder.tvDue.setTextColor(Color.parseColor("#0F766E"));
        } else if (r.getStatus() == Rental.DUE_SOON) {
            pill.setColor(Color.parseColor("#FFF3E0"));
            holder.tvStatus.setTextColor(Color.parseColor("#E65100"));
            holder.tvStatus.setText("Due soon");
            holder.tvDue.setTextColor(Color.parseColor("#E65100"));
        } else {
            pill.setColor(Color.parseColor("#ECEFF1"));
            holder.tvStatus.setTextColor(Color.parseColor("#546E7A"));
            holder.tvStatus.setText("Returned");
            holder.tvDue.setTextColor(Color.parseColor("#78909C"));
        }
        holder.tvStatus.setBackground(pill);

        // Fade and slide-in animation
        holder.itemView.animate().cancel();
        holder.itemView.setAlpha(0f);
        holder.itemView.setTranslationY(40f);
        holder.itemView.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(350)
                .setStartDelay(Math.min(position, 6) * 60L)
                .start();

        // TODO: open a rental details screen (extend / request return)
        holder.itemView.setOnClickListener(v ->
                Toast.makeText(v.getContext(), "Rental details: coming soon",
                        Toast.LENGTH_SHORT).show());
    }

    @Override
    public int getItemCount() {
        return rentals.size();
    }

    static class RentalViewHolder extends RecyclerView.ViewHolder {
        final View cover;
        final ImageView ivCover;
        final TextView tvInitial, tvTitle, tvAuthor, tvPeriod, tvDue, tvStatus;

        RentalViewHolder(@NonNull View itemView) {
            super(itemView);
            cover = itemView.findViewById(R.id.cover);
            ivCover = itemView.findViewById(R.id.ivCover);
            tvInitial = itemView.findViewById(R.id.tvInitial);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvAuthor = itemView.findViewById(R.id.tvAuthor);
            tvPeriod = itemView.findViewById(R.id.tvPeriod);
            tvDue = itemView.findViewById(R.id.tvDue);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
    }
}