package com.osama.serviceorderrescue.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.osama.serviceorderrescue.databinding.ItemPriorityJobBinding;
import com.osama.serviceorderrescue.model.WorkOrder;
import com.osama.serviceorderrescue.util.OrderUtils;

import java.util.ArrayList;
import java.util.List;

public class PriorityJobsAdapter extends RecyclerView.Adapter<PriorityJobsAdapter.PriorityViewHolder> {
    public interface OnOrderClickListener {
        void onOrderClick(WorkOrder workOrder);
    }

    private final List<WorkOrder> items = new ArrayList<>();
    private final OnOrderClickListener listener;

    public PriorityJobsAdapter(OnOrderClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<WorkOrder> orders) {
        items.clear();
        items.addAll(orders);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PriorityViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPriorityJobBinding binding = ItemPriorityJobBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new PriorityViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PriorityViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class PriorityViewHolder extends RecyclerView.ViewHolder {
        private final ItemPriorityJobBinding binding;

        PriorityViewHolder(ItemPriorityJobBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(final WorkOrder workOrder) {
            binding.headerContainer.setBackgroundResource(OrderUtils.backgroundForAccent(workOrder.getAccent()));
            binding.tvPriorityBadge.setBackgroundResource(OrderUtils.priorityBadgeBackground(workOrder.getPriority()));
            binding.tvPriorityBadge.setTextColor(OrderUtils.priorityTextColor(workOrder.getPriority()));
            binding.tvPriorityBadge.setText(workOrder.getPriority());
            binding.tvServiceType.setText(workOrder.getServiceType());
            binding.tvTitle.setText(workOrder.getTitle());
            binding.tvMeta.setText(workOrder.getScheduledTime() + " • " + workOrder.getDuration());
            binding.getRoot().setOnClickListener(v -> listener.onOrderClick(workOrder));
        }
    }
}
