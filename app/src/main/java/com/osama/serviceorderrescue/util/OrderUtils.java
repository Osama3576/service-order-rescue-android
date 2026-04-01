package com.osama.serviceorderrescue.util;

import android.graphics.Color;

import com.osama.serviceorderrescue.R;
import com.osama.serviceorderrescue.model.WorkOrder;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class OrderUtils {
    private OrderUtils() {
    }

    public static List<WorkOrder> filter(List<WorkOrder> source, String query, String status) {
        List<WorkOrder> filtered = new ArrayList<>();
        String safeQuery = query == null ? "" : query.trim().toLowerCase(Locale.US);
        String safeStatus = status == null ? "All" : status;
        for (WorkOrder order : source) {
            boolean matchesQuery = safeQuery.isEmpty()
                    || order.getTitle().toLowerCase(Locale.US).contains(safeQuery)
                    || order.getClient().toLowerCase(Locale.US).contains(safeQuery)
                    || order.getLocation().toLowerCase(Locale.US).contains(safeQuery)
                    || order.getServiceType().toLowerCase(Locale.US).contains(safeQuery);
            boolean matchesStatus = "All".equalsIgnoreCase(safeStatus)
                    || order.getStatus().equalsIgnoreCase(safeStatus);
            if (matchesQuery && matchesStatus) {
                filtered.add(order);
            }
        }
        Collections.sort(filtered, Comparator.comparingInt(OrderUtils::priorityScore).reversed());
        return filtered;
    }

    public static List<WorkOrder> topPriority(List<WorkOrder> source, int limit) {
        List<WorkOrder> copy = new ArrayList<>(source);
        Collections.sort(copy, Comparator.comparingInt(OrderUtils::priorityScore).reversed());
        if (copy.size() > limit) {
            return new ArrayList<>(copy.subList(0, limit));
        }
        return copy;
    }

    public static int priorityScore(WorkOrder order) {
        String priority = order.getPriority();
        if ("Critical".equalsIgnoreCase(priority)) return 3;
        if ("High".equalsIgnoreCase(priority)) return 2;
        if ("Medium".equalsIgnoreCase(priority)) return 1;
        return 0;
    }

    public static String formatPrice(double price) {
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.US);
        format.setMaximumFractionDigits(0);
        return format.format(price);
    }

    public static int backgroundForAccent(String accent) {
        if ("mint".equalsIgnoreCase(accent)) {
            return R.drawable.bg_gradient_mint;
        } else if ("purple".equalsIgnoreCase(accent)) {
            return R.drawable.bg_gradient_purple;
        }
        return R.drawable.bg_gradient_blue;
    }

    public static int statusBackground(String status) {
        if ("Completed".equalsIgnoreCase(status)) {
            return R.drawable.bg_chip_completed;
        } else if ("In Progress".equalsIgnoreCase(status)) {
            return R.drawable.bg_chip_progress;
        }
        return R.drawable.bg_chip_pending;
    }

    public static int statusTextColor(String status) {
        if ("Completed".equalsIgnoreCase(status)) {
            return Color.parseColor("#2B8A3E");
        } else if ("In Progress".equalsIgnoreCase(status)) {
            return Color.parseColor("#4263EB");
        }
        return Color.parseColor("#E67700");
    }

    public static int priorityBadgeBackground(String priority) {
        if ("Critical".equalsIgnoreCase(priority)) {
            return R.drawable.bg_chip_danger;
        }
        if ("High".equalsIgnoreCase(priority)) {
            return R.drawable.bg_chip_pending;
        }
        return R.drawable.bg_chip_progress;
    }

    public static int priorityTextColor(String priority) {
        if ("Critical".equalsIgnoreCase(priority)) {
            return Color.parseColor("#D9485F");
        }
        if ("High".equalsIgnoreCase(priority)) {
            return Color.parseColor("#E67700");
        }
        return Color.parseColor("#4263EB");
    }
}
