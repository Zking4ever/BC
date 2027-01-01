package com.hubc.app;

import android.app.Activity;
import android.content.Intent;
import android.widget.Toast;

import com.google.android.material.bottomnavigation.BottomNavigationView;

// One place that decides what every bottom-bar button does.
public final class NavHelper {

    private NavHelper() { }

    public static void setup(Activity activity, BottomNavigationView nav, int selectedId) {
        nav.setSelectedItemId(selectedId);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == selectedId) return true;

            Class<?> target = null;
            if (id == R.id.nav_home) target = HomeActivity.class;
            else if (id == R.id.nav_explore) target = ExploreActivity.class;
            else if (id == R.id.nav_rentals) target = MyRentalsActivity.class;
            else if (id == R.id.nav_books) target = MyBooksActivity.class;
            else if (id == R.id.nav_profile) target = ProfileActivity.class;
            // TODO: nav_explore -> ExploreActivity, nav_books -> MyBooksActivity

            if (target == null) {
                Toast.makeText(activity, item.getTitle() + ": coming soon",
                        Toast.LENGTH_SHORT).show();
                return false;
            }

            Intent intent = new Intent(activity, target);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            activity.startActivity(intent);
            return false; // this screen keeps its own highlight
        });
    }
}