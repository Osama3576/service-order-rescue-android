package com.osama.serviceorderrescue.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.ViewGroup;

import androidx.appcompat.app.AppCompatActivity;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.osama.serviceorderrescue.R;
import com.osama.serviceorderrescue.databinding.ActivityMainBinding;
import com.osama.serviceorderrescue.ui.fragments.DashboardFragment;
import com.osama.serviceorderrescue.ui.fragments.OrdersFragment;
import com.osama.serviceorderrescue.ui.fragments.ProfileFragment;
import com.osama.serviceorderrescue.ui.fragments.SavedFragment;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupBottomAreaInsets();

        if (savedInstanceState == null) {
            showFragment(new DashboardFragment());
        }

        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_dashboard) {
                showFragment(new DashboardFragment());
            } else if (itemId == R.id.nav_orders) {
                showFragment(new OrdersFragment());
            } else if (itemId == R.id.nav_saved) {
                showFragment(new SavedFragment());
            } else if (itemId == R.id.nav_profile) {
                showFragment(new ProfileFragment());
            }
            return true;
        });

        binding.fabAdd.setOnClickListener(v ->
                startActivity(new Intent(this, CreateEditOrderActivity.class)));
    }

    /**
     * Keeps bottom navigation and FAB position stable across devices
     * by using real system insets and measured bottom navigation height.
     */
    private void setupBottomAreaInsets() {
        final int navPaddingLeft = binding.bottomNavigation.getPaddingLeft();
        final int navPaddingTop = binding.bottomNavigation.getPaddingTop();
        final int navPaddingRight = binding.bottomNavigation.getPaddingRight();

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());

            binding.bottomNavigation.setPadding(
                    navPaddingLeft,
                    navPaddingTop,
                    navPaddingRight,
                    systemBars.bottom
            );

            binding.bottomNavigation.post(() -> {
                int navHeight = binding.bottomNavigation.getMeasuredHeight();

                // Keep content above bottom navigation on every device
                ViewGroup.MarginLayoutParams contentParams =
                        (ViewGroup.MarginLayoutParams) binding.fragmentContainer.getLayoutParams();
                contentParams.bottomMargin = navHeight;
                binding.fragmentContainer.setLayoutParams(contentParams);

                // Place FAB relative to actual nav height instead of hardcoded dp
                CoordinatorLayout.LayoutParams fabParams =
                        (CoordinatorLayout.LayoutParams) binding.fabAdd.getLayoutParams();
                fabParams.bottomMargin = systemBars.bottom + (navHeight / 2);
                binding.fabAdd.setLayoutParams(fabParams);
            });

            return insets;
        });
    }

    private void showFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}