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

import com.osama.serviceorderrescue.adapter.PriorityJobsAdapter;
import com.osama.serviceorderrescue.adapter.WorkOrdersAdapter;
import com.osama.serviceorderrescue.data.WorkOrderRepository;
import com.osama.serviceorderrescue.databinding.FragmentDashboardBinding;
import com.osama.serviceorderrescue.model.WorkOrder;
import com.osama.serviceorderrescue.ui.JobDetailActivity;
import com.osama.serviceorderrescue.util.OrderUtils;

import java.util.ArrayList;
import java.util.List;

public class DashboardFragment extends Fragment implements PriorityJobsAdapter.OnOrderClickListener, WorkOrdersAdapter.Listener {
    private FragmentDashboardBinding binding;
    private WorkOrderRepository repository;
    private PriorityJobsAdapter priorityAdapter;
    private WorkOrdersAdapter workOrdersAdapter;
    private List<WorkOrder> allOrders = new ArrayList<>();
    private String currentQuery = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        repository = new WorkOrderRepository(requireContext());
        priorityAdapter = new PriorityJobsAdapter(this);
        workOrdersAdapter = new WorkOrdersAdapter(this);

        binding.rvPriority.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvPriority.setAdapter(priorityAdapter);

        binding.rvToday.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvToday.setAdapter(workOrdersAdapter);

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

        binding.swipeRefresh.setOnRefreshListener(this::loadData);
        loadData();
        return binding.getRoot();
    }

    private void loadData() {
        showLoading(true, null);
        repository.loadOrders(new WorkOrderRepository.Callback() {
            @Override
            public void onSuccess(List<WorkOrder> orders) {
                if (!isAdded()) {
                    return;
                }
                binding.swipeRefresh.setRefreshing(false);
                allOrders = orders;
                showLoading(false, null);
                applyFilters();
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) {
                    return;
                }
                binding.swipeRefresh.setRefreshing(false);
                showLoading(false, message);
            }
        });
    }

    private void showLoading(boolean loading, String message) {
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.tvMessage.setVisibility(message != null ? View.VISIBLE : View.GONE);
        if (message != null) {
            binding.tvMessage.setText(message);
        }
    }

    private void applyFilters() {
        List<WorkOrder> filtered = OrderUtils.filter(allOrders, currentQuery, "All");
        priorityAdapter.submitList(OrderUtils.topPriority(filtered, 4));
        workOrdersAdapter.submitList(filtered.size() > 6 ? filtered.subList(0, 6) : filtered);
        binding.tvOrderCount.setText(filtered.size() + " jobs");
    }

    @Override
    public void onOrderClick(WorkOrder workOrder) {
        openDetail(workOrder);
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

    private void openDetail(WorkOrder workOrder) {
        Intent intent = new Intent(requireContext(), JobDetailActivity.class);
        intent.putExtra(JobDetailActivity.EXTRA_ORDER_ID, workOrder.getId());
        startActivity(intent);
    }
}
