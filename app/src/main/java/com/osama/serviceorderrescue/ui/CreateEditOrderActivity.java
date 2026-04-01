package com.osama.serviceorderrescue.ui;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.osama.serviceorderrescue.R;
import com.osama.serviceorderrescue.data.WorkOrderRepository;
import com.osama.serviceorderrescue.databinding.ActivityCreateEditOrderBinding;
import com.osama.serviceorderrescue.model.WorkOrder;

import java.util.Calendar;
import java.util.Locale;
import java.util.UUID;

public class CreateEditOrderActivity extends AppCompatActivity {
    public static final String EXTRA_ORDER_ID = "extra_order_id";

    private ActivityCreateEditOrderBinding binding;
    private WorkOrderRepository repository;
    private WorkOrder workOrder;
    private boolean isEditing;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCreateEditOrderBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new WorkOrderRepository(this);
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        ArrayAdapter<String> serviceAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                getResources().getStringArray(R.array.service_types)
        );
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                getResources().getStringArray(R.array.status_options)
        );
        binding.actServiceType.setAdapter(serviceAdapter);
        binding.actStatus.setAdapter(statusAdapter);

        String orderId = getIntent().getStringExtra(EXTRA_ORDER_ID);
        if (orderId != null) {
            workOrder = repository.getById(orderId);
            isEditing = workOrder != null;
        }

        if (isEditing) {
            bindExistingOrder();
        } else {
            workOrder = new WorkOrder();
            binding.tvScreenTitle.setText(R.string.create_order);
            binding.actStatus.setText("Pending", false);
            binding.actServiceType.setText("Maintenance", false);
        }

        binding.etDate.setOnClickListener(v -> showDatePicker());
        binding.etTime.setOnClickListener(v -> showTimePicker());
        binding.btnSave.setOnClickListener(v -> saveOrder());
    }

    private void bindExistingOrder() {
        binding.tvScreenTitle.setText(R.string.update_order);
        binding.etTitle.setText(workOrder.getTitle());
        binding.etClient.setText(workOrder.getClient());
        binding.etLocation.setText(workOrder.getLocation());
        binding.actServiceType.setText(workOrder.getServiceType(), false);
        binding.actStatus.setText(workOrder.getStatus(), false);
        binding.etDate.setText(workOrder.getScheduledDate());
        binding.etTime.setText(workOrder.getScheduledTime());
        binding.etPrice.setText(String.valueOf((int) workOrder.getPrice()));
        binding.etNotes.setText(workOrder.getNotes());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) ->
                binding.etDate.setText(String.format(Locale.US, "%02d/%02d/%04d", dayOfMonth, month + 1, year)),
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void showTimePicker() {
        Calendar calendar = Calendar.getInstance();
        new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            int displayHour = hourOfDay % 12 == 0 ? 12 : hourOfDay % 12;
            String amPm = hourOfDay >= 12 ? "PM" : "AM";
            binding.etTime.setText(String.format(Locale.US, "%02d:%02d %s", displayHour, minute, amPm));
        }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), false).show();
    }

    private void saveOrder() {
        String title = getText(binding.etTitle.getText());
        String client = getText(binding.etClient.getText());
        String location = getText(binding.etLocation.getText());
        String serviceType = getText(binding.actServiceType.getText());
        String status = getText(binding.actStatus.getText());
        String date = getText(binding.etDate.getText());
        String time = getText(binding.etTime.getText());
        String priceText = getText(binding.etPrice.getText());
        String notes = getText(binding.etNotes.getText());

        if (title.isEmpty() || client.isEmpty() || location.isEmpty() || serviceType.isEmpty()
                || status.isEmpty() || date.isEmpty() || time.isEmpty() || priceText.isEmpty()) {
            Toast.makeText(this, "Please complete all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        workOrder.setId(isEditing ? workOrder.getId() : UUID.randomUUID().toString());
        workOrder.setTitle(title);
        workOrder.setClient(client);
        workOrder.setLocation(location);
        workOrder.setServiceType(serviceType);
        workOrder.setStatus(status);
        workOrder.setScheduledDate(date);
        workOrder.setScheduledTime(time);
        workOrder.setDuration("90 min");
        workOrder.setPriority(isEditing ? workOrder.getPriority() : "Medium");
        workOrder.setAssignedTo("Osama");
        workOrder.setPrice(Double.parseDouble(priceText));
        workOrder.setNotes(notes);
        workOrder.setAccent(isEditing ? workOrder.getAccent() : "mint");

        repository.saveOrder(workOrder);
        Toast.makeText(this, isEditing ? getString(R.string.order_updated) : getString(R.string.order_created), Toast.LENGTH_SHORT).show();
        finish();
    }

    private String getText(android.text.Editable editable) {
        return editable == null ? "" : editable.toString().trim();
    }
}
