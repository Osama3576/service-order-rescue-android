package com.osama.serviceorderrescue.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.osama.serviceorderrescue.databinding.ItemWorkOrderBinding;
import com.osama.serviceorderrescue.model.WorkOrder;
import com.osama.serviceorderrescue.util.OrderUtils;

import java.util.ArrayList;
import java.util.List;

public class WorkOrdersAdapter extends RecyclerView.Adapter<WorkOrdersAdapter.OrderViewHolder> {
    public interface Listener {
        void onOrderClick(WorkOrder workOrder);
        void onSaveToggle(WorkOrder workOrder);
        boolean isSaved(String orderId);
    }

    private final List<WorkOrder> items = new ArrayList<>();
    private final Listener listener;

    public WorkOrdersAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submitList(List<WorkOrder> orders) {
        items.clear();
        items.addAll(orders);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemWorkOrderBinding binding = ItemWorkOrderBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new OrderViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class OrderViewHolder extends RecyclerView.ViewHolder {
        private final ItemWorkOrderBinding binding;

        OrderViewHolder(ItemWorkOrderBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(final WorkOrder workOrder) {
            binding.tvStatus.setText(workOrder.getStatus());
            binding.tvStatus.setBackgroundResource(OrderUtils.statusBackground(workOrder.getStatus()));
            binding.tvStatus.setTextColor(OrderUtils.statusTextColor(workOrder.getStatus()));
            binding.tvPriority.setText(workOrder.getPriority() + " priority");
            binding.tvTitle.setText(workOrder.getTitle());
            binding.tvClient.setText(workOrder.getClient() + " • " + workOrder.getServiceType());
            binding.tvTime.setText(workOrder.getScheduledTime() + " • " + workOrder.getDuration());
            binding.tvLocation.setText(workOrder.getLocation());
            binding.tvPrice.setText(OrderUtils.formatPrice(workOrder.getPrice()));
            binding.btnSave.setImageResource(listener.isSaved(workOrder.getId())
                    ? android.R.drawable.btn_star_big_on
                    : android.R.drawable.btn_star_big_off);
            binding.btnSave.setOnClickListener(v -> listener.onSaveToggle(workOrder));
            binding.getRoot().setOnClickListener(v -> listener.onOrderClick(workOrder));
        }
    }
}
