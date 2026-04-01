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
import com.osama.serviceorderrescue.databinding.FragmentOrdersBinding;
import com.osama.serviceorderrescue.model.WorkOrder;
import com.osama.serviceorderrescue.ui.JobDetailActivity;
import com.osama.serviceorderrescue.util.OrderUtils;

import java.util.ArrayList;
import java.util.List;

public class OrdersFragment extends Fragment implements WorkOrdersAdapter.Listener {
    private FragmentOrdersBinding binding;
    private WorkOrderRepository repository;
    private WorkOrdersAdapter adapter;
    private final List<WorkOrder> allOrders = new ArrayList<>();
    private String currentQuery = "";
    private String currentStatus = "All";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentOrdersBinding.inflate(inflater, container, false);
        repository = new WorkOrderRepository(requireContext());
        adapter = new WorkOrdersAdapter(this);
        binding.rvOrders.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvOrders.setAdapter(adapter);

        binding.searchView.setOnQueryTextListener(new androidx.appcompat.widget.SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                currentQuery = query == null ? "" : query;
                applyFilters();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                currentQuery = newText == null ? "" : newText;
                applyFilters();
                return true;
            }
        });

        binding.chipAll.setOnClickListener(v -> setStatusFilter("All"));
        binding.chipPending.setOnClickListener(v -> setStatusFilter("Pending"));
        binding.chipProgress.setOnClickListener(v -> setStatusFilter("In Progress"));
        binding.chipCompleted.setOnClickListener(v -> setStatusFilter("Completed"));
        binding.btnRetry.setOnClickListener(v -> loadData());
        binding.swipeRefresh.setOnRefreshListener(this::loadData);
        loadData();
        return binding.getRoot();
    }

    private void setStatusFilter(String status) {
        currentStatus = status;
        applyFilters();
    }

    private void loadData() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.emptyState.setVisibility(View.GONE);
        repository.loadOrders(new WorkOrderRepository.Callback() {
            @Override
            public void onSuccess(List<WorkOrder> orders) {
                if (!isAdded()) {
                    return;
                }
                binding.progressBar.setVisibility(View.GONE);
                binding.swipeRefresh.setRefreshing(false);
                allOrders.clear();
                allOrders.addAll(orders);
                applyFilters();
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) {
                    return;
                }
                binding.progressBar.setVisibility(View.GONE);
                binding.swipeRefresh.setRefreshing(false);
                binding.emptyState.setVisibility(View.VISIBLE);
                binding.tvEmpty.setText(message);
            }
        });
    }

    private void applyFilters() {
        List<WorkOrder> filtered = OrderUtils.filter(allOrders, currentQuery, currentStatus);
        adapter.submitList(filtered);
        binding.emptyState.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
        binding.tvEmpty.setText(filtered.isEmpty() ? getString(com.osama.serviceorderrescue.R.string.empty_orders) : "");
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
        applyFilters();
    }

    @Override
    public boolean isSaved(String orderId) {
        return repository.isSaved(orderId);
    }
}
