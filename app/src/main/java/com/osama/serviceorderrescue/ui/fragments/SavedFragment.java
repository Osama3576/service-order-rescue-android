package com.osama.serviceorderrescue.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.osama.serviceorderrescue.adapter.WorkOrdersAdapter;
import com.osama.serviceorderrescue.data.WorkOrderRepository;
import com.osama.serviceorderrescue.databinding.FragmentSavedBinding;
import com.osama.serviceorderrescue.model.WorkOrder;
import com.osama.serviceorderrescue.ui.JobDetailActivity;

import java.util.ArrayList;
import java.util.List;

public class SavedFragment extends Fragment implements WorkOrdersAdapter.Listener {
    private FragmentSavedBinding binding;
    private WorkOrderRepository repository;
    private WorkOrdersAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSavedBinding.inflate(inflater, container, false);
        repository = new WorkOrderRepository(requireContext());
        adapter = new WorkOrdersAdapter(this);
        binding.rvSaved.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvSaved.setAdapter(adapter);
        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadSavedOrders();
    }

    private void loadSavedOrders() {
        repository.loadOrders(new WorkOrderRepository.Callback() {
            @Override
            public void onSuccess(List<WorkOrder> orders) {
                List<WorkOrder> saved = new ArrayList<>();
                for (WorkOrder order : orders) {
                    if (repository.isSaved(order.getId())) {
                        saved.add(order);
                    }
                }
                if (!isAdded()) {
                    return;
                }
                adapter.submitList(saved);
                binding.tvEmpty.setVisibility(saved.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) {
                    return;
                }
                binding.tvEmpty.setVisibility(View.VISIBLE);
                binding.tvEmpty.setText(message);
            }
        });
    }

    @Override
    public void onOrderClick(WorkOrder workOrder) {
        Intent intent = new Intent(requireContext(), JobDetailActivity.class);
        intent.putExtra(JobDetailActivity.EXTRA_ORDER_ID, workOrder.getId());
        startActivity(intent);
    }

    @Override
    public void onSaveToggle(WorkOrder workOrder) {
        repository.toggleSaved(workOrder.getId());
        loadSavedOrders();
    }

    @Override
    public boolean isSaved(String orderId) {
        return repository.isSaved(orderId);
    }
}
