package com.osama.serviceorderrescue.data;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.osama.serviceorderrescue.model.WorkOrder;

import java.util.List;

public class WorkOrderRepository {
    public interface Callback {
        void onSuccess(List<WorkOrder> orders);
        void onError(String message);
    }

    private final LocalOrderStore localOrderStore;
    private final DemoPreferences demoPreferences;
    private final Handler handler = new Handler(Looper.getMainLooper());

    public WorkOrderRepository(Context context) {
        localOrderStore = new LocalOrderStore(context);
        demoPreferences = new DemoPreferences(context);
    }

    public void loadOrders(final Callback callback) {
        handler.postDelayed(() -> {
            if (demoPreferences.consumeSimulatedError()) {
                callback.onError("Could not refresh work orders. Try again.");
                return;
            }
            callback.onSuccess(localOrderStore.getOrders());
        }, 850);
    }

    public WorkOrder getById(String orderId) {
        return localOrderStore.findById(orderId);
    }

    public void saveOrder(WorkOrder workOrder) {
        localOrderStore.saveOrder(workOrder);
    }

    public boolean isSaved(String orderId) {
        return localOrderStore.isSaved(orderId);
    }

    public void toggleSaved(String orderId) {
        localOrderStore.toggleSaved(orderId);
    }

    public List<String> getSavedIds() {
        return localOrderStore.getSavedIds();
    }
}
