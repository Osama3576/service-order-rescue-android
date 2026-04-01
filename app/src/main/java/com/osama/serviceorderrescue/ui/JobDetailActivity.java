package com.osama.serviceorderrescue.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.osama.serviceorderrescue.R;
import com.osama.serviceorderrescue.data.WorkOrderRepository;
import com.osama.serviceorderrescue.databinding.ActivityJobDetailBinding;
import com.osama.serviceorderrescue.model.WorkOrder;
import com.osama.serviceorderrescue.util.OrderUtils;

public class JobDetailActivity extends AppCompatActivity {
    public static final String EXTRA_ORDER_ID = "extra_order_id";

    private ActivityJobDetailBinding binding;
    private WorkOrderRepository repository;
    private WorkOrder workOrder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityJobDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new WorkOrderRepository(this);
        setSupportActionBar(binding.toolbar);
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        String orderId = getIntent().getStringExtra(EXTRA_ORDER_ID);
        workOrder = repository.getById(orderId);
        if (workOrder == null) {
            finish();
            return;
        }

        render();

        binding.btnSave.setOnClickListener(v -> {
            repository.toggleSaved(workOrder.getId());
            updateSaveButton();
            Toast.makeText(this, getString(R.string.saved_state_updated), Toast.LENGTH_SHORT).show();
        });

        binding.btnStatusAction.setOnClickListener(v -> {
            if ("Pending".equalsIgnoreCase(workOrder.getStatus())) {
                workOrder.setStatus("In Progress");
            } else {
                workOrder.setStatus("Completed");
            }
            repository.saveOrder(workOrder);
            render();
            Toast.makeText(this, "Status updated", Toast.LENGTH_SHORT).show();
        });


    }

    private void render() {
        // Apply accent background to the MaterialCardView itself
        binding.headerCardContainer.setBackgroundResource(
                OrderUtils.backgroundForAccent(workOrder.getAccent())
        );

        // Clear child background so only the card shows the accent background
        binding.headerCard.setBackground(null);

        binding.tvStatus.setText(workOrder.getStatus());
        binding.tvStatus.setBackgroundResource(OrderUtils.statusBackground(workOrder.getStatus()));
        binding.tvStatus.setTextColor(OrderUtils.statusTextColor(workOrder.getStatus()));
        binding.tvTitle.setText(workOrder.getTitle());
        binding.tvSubtitle.setText(workOrder.getClient() + " • " + workOrder.getScheduledTime());
        binding.tvPrice.setText(OrderUtils.formatPrice(workOrder.getPrice()) + " / visit");

        binding.tvClient.setText(
                "Client: " + workOrder.getClient() + "\n" +
                        "Assigned to: " + workOrder.getAssignedTo()
        );

        binding.tvLocation.setText(
                "Location: " + workOrder.getLocation() + "\n" +
                        "Date: " + workOrder.getScheduledDate()
        );

        binding.tvServiceInfo.setText(
                "Service: " + workOrder.getServiceType() + "\n" +
                        "Duration: " + workOrder.getDuration() + "\n" +
                        "Priority: " + workOrder.getPriority()
        );

        binding.tvNotes.setText(workOrder.getNotes());
        binding.btnStatusAction.setText(
                "Pending".equalsIgnoreCase(workOrder.getStatus())
                        ? getString(R.string.start_job)
                        : getString(R.string.mark_complete)
        );
        updateSaveButton();
    }

    private void updateSaveButton() {
        boolean saved = repository.isSaved(workOrder.getId());
        binding.btnSave.setText(saved ? "Saved" : "Save");
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.detail_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_edit) {
            Intent intent = new Intent(this, CreateEditOrderActivity.class);
            intent.putExtra(CreateEditOrderActivity.EXTRA_ORDER_ID, workOrder.getId());
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}