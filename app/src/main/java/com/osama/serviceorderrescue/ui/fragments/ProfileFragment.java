package com.osama.serviceorderrescue.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.osama.serviceorderrescue.data.DemoPreferences;
import com.osama.serviceorderrescue.data.SessionManager;
import com.osama.serviceorderrescue.data.WorkOrderRepository;
import com.osama.serviceorderrescue.databinding.FragmentProfileBinding;
import com.osama.serviceorderrescue.model.WorkOrder;
import com.osama.serviceorderrescue.ui.LoginActivity;

import java.util.List;

public class ProfileFragment extends Fragment {
    private FragmentProfileBinding binding;
    private SessionManager sessionManager;
    private DemoPreferences demoPreferences;
    private WorkOrderRepository repository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        sessionManager = new SessionManager(requireContext());
        demoPreferences = new DemoPreferences(requireContext());
        repository = new WorkOrderRepository(requireContext());

        binding.tvUserEmail.setText(sessionManager.getEmail());
        binding.switchDarkMode.setChecked(demoPreferences.isDarkModeEnabled());
        binding.switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> demoPreferences.setDarkMode(isChecked));

        binding.btnSimulateError.setOnClickListener(v -> {
            demoPreferences.setSimulateErrorNextRefresh(true);
            Toast.makeText(requireContext(), "The next refresh will show an error state.", Toast.LENGTH_SHORT).show();
        });

        binding.btnLogout.setOnClickListener(v -> {
            sessionManager.logout();
            Intent intent = new Intent(requireContext(), LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        loadStats();
        return binding.getRoot();
    }

    private void loadStats() {
        repository.loadOrders(new WorkOrderRepository.Callback() {
            @Override
            public void onSuccess(List<WorkOrder> orders) {
                int active = 0;
                int completed = 0;
                for (WorkOrder order : orders) {
                    if ("Completed".equalsIgnoreCase(order.getStatus())) {
                        completed++;
                    } else {
                        active++;
                    }
                }
                if (!isAdded()) {
                    return;
                }
                binding.tvActiveCount.setText(String.format("%02d", active));
                binding.tvCompletedCount.setText(String.format("%02d", completed));
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) {
                    return;
                }
                binding.tvActiveCount.setText("--");
                binding.tvCompletedCount.setText("--");
            }
        });
    }
}
