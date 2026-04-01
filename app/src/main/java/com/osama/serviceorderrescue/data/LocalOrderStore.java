package com.osama.serviceorderrescue.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.osama.serviceorderrescue.model.WorkOrder;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class LocalOrderStore {
    private static final String PREFS = "orders_store";
    private static final String KEY_ORDERS = "orders_json";
    private static final String KEY_SAVED_IDS = "saved_ids";

    private final SharedPreferences preferences;
    private final Gson gson;
    private final Context context;

    public LocalOrderStore(Context context) {
        this.context = context.getApplicationContext();
        this.preferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        this.gson = new Gson();
    }

    public List<WorkOrder> getOrders() {
        String json = preferences.getString(KEY_ORDERS, null);
        if (json == null || json.trim().isEmpty()) {
            json = readSeedOrders();
            if (json != null) {
                preferences.edit().putString(KEY_ORDERS, json).apply();
            }
        }
        Type listType = new TypeToken<List<WorkOrder>>() {}.getType();
        List<WorkOrder> orders = gson.fromJson(json, listType);
        return orders == null ? new ArrayList<>() : new ArrayList<>(orders);
    }

    public void saveOrders(List<WorkOrder> orders) {
        preferences.edit().putString(KEY_ORDERS, gson.toJson(orders)).apply();
    }

    public WorkOrder findById(String id) {
        for (WorkOrder order : getOrders()) {
            if (order.getId().equals(id)) {
                return order;
            }
        }
        return null;
    }

    public void saveOrder(WorkOrder workOrder) {
        List<WorkOrder> orders = getOrders();
        boolean updated = false;
        for (int i = 0; i < orders.size(); i++) {
            if (orders.get(i).getId().equals(workOrder.getId())) {
                orders.set(i, workOrder);
                updated = true;
                break;
            }
        }
        if (!updated) {
            orders.add(0, workOrder);
        }
        saveOrders(orders);
    }

    public boolean isSaved(String orderId) {
        return getSavedIds().contains(orderId);
    }

    public void toggleSaved(String orderId) {
        List<String> savedIds = getSavedIds();
        if (savedIds.contains(orderId)) {
            savedIds.remove(orderId);
        } else {
            savedIds.add(orderId);
        }
        preferences.edit().putString(KEY_SAVED_IDS, gson.toJson(savedIds)).apply();
    }

    public List<String> getSavedIds() {
        String json = preferences.getString(KEY_SAVED_IDS, "[]");
        Type listType = new TypeToken<List<String>>() {}.getType();
        List<String> ids = gson.fromJson(json, listType);
        return ids == null ? new ArrayList<>() : new ArrayList<>(ids);
    }

    private String readSeedOrders() {
        try (InputStream inputStream = context.getAssets().open("work_orders.json");
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[1024];
            int count;
            while ((count = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, count);
            }
            return outputStream.toString(StandardCharsets.UTF_8.name());
        } catch (IOException exception) {
            return "[]";
        }
    }
}
