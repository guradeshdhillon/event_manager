package com.svcet.campus.ui.fragments;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.svcet.campus.R;
import com.svcet.campus.model.Event;
import com.svcet.campus.utils.DateTimeUtils;

import java.util.List;

/**
 * RecyclerView Adapter for displaying Event objects in a list.
 *
 * POLYMORPHISM SHOWCASE:
 * This adapter handles HackathonEvent, WorkshopEvent, and GuestLectureEvent
 * all as Event references. At runtime, getEventType() and getTypeSpecificInfo()
 * dispatch to the correct subclass implementation — this IS runtime polymorphism.
 *
 * The visual appearance (badge color, strip color) changes per event type
 * without any if-else on the object type in the bind method — instead we
 * call the polymorphic getEventType() and let the object tell us what it is.
 *
 * OOP Concepts:
 * - Polymorphism: List<Event> holds all subtypes, bound uniformly
 * - Inner class: ViewHolder (standard RecyclerView pattern)
 * - Encapsulation: listener callback via interface
 * - Inheritance: RecyclerView.Adapter + RecyclerView.ViewHolder
 */
public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

    // ── Callback interface for item click ──────────────────────────────
    /**
     * Interface for handling item click events.
     * The Activity/Fragment implements this to receive clicks.
     *
     * OOP Concept: Interface, Callback pattern
     */
    public interface OnEventClickListener {
        void onEventClick(Event event);
    }

    // ── Fields ─────────────────────────────────────────────────────────
    private List<Event> eventList;
    private final OnEventClickListener listener;

    // ── Constructor ─────────────────────────────────────────────────────
    public EventAdapter(List<Event> eventList, OnEventClickListener listener) {
        this.eventList = eventList;
        this.listener  = listener;
    }

    // ── ViewHolder (inner class) ────────────────────────────────────────

    /**
     * ViewHolder caches references to all Views in one card item.
     * Avoids repeated findViewById calls during scroll.
     *
     * OOP Concept: Inner Class, Encapsulation
     */
    public static class EventViewHolder extends RecyclerView.ViewHolder {

        View     typeStrip;
        TextView tvEventType;
        TextView tvStatus;
        TextView tvTitle;
        TextView tvDepartment;
        TextView tvDate;
        TextView tvVenue;
        TextView tvSeats;
        TextView tvCountdown;

        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            typeStrip    = itemView.findViewById(R.id.view_type_strip);
            tvEventType  = itemView.findViewById(R.id.tv_event_type);
            tvStatus     = itemView.findViewById(R.id.tv_status);
            tvTitle      = itemView.findViewById(R.id.tv_title);
            tvDepartment = itemView.findViewById(R.id.tv_department);
            tvDate       = itemView.findViewById(R.id.tv_date);
            tvVenue      = itemView.findViewById(R.id.tv_venue);
            tvSeats      = itemView.findViewById(R.id.tv_seats);
            tvCountdown  = itemView.findViewById(R.id.tv_countdown);
        }
    }

    // ── Adapter Methods ─────────────────────────────────────────────────

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_event_card, parent, false);
        return new EventViewHolder(view);
    }

    /**
     * Binds one Event object to one card.
     *
     * RUNTIME POLYMORPHISM in action:
     * - event.getEventType()       → dispatches to HackathonEvent / WorkshopEvent
     *                                / GuestLectureEvent at RUNTIME
     * - event.getTypeSpecificInfo() → same runtime dispatch
     * - event.getRemainingSeats()   → defined in abstract Event, called uniformly
     *
     * The adapter never needs to know the exact subclass — it just calls
     * methods on the Event reference and polymorphism handles the rest.
     */
    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        Event event = eventList.get(position);

        // ── POLYMORPHIC TYPE DISPLAY ────────────────────────────────────
        // getEventType() returns different values at runtime
        // depending on the actual subclass — this is runtime polymorphism
        String eventType = event.getEventType();
        holder.tvEventType.setText(eventType);

        // Set strip + badge color based on event type (polymorphic dispatch)
        int typeColor = getColorForType(eventType);
        holder.typeStrip.setBackgroundColor(typeColor);
        holder.tvEventType.setBackgroundColor(typeColor);

        // ── Common fields (defined in abstract Event) ───────────────────
        holder.tvTitle.setText(event.getTitle());
        holder.tvDepartment.setText(event.getDepartment());
        holder.tvDate.setText(DateTimeUtils.formatFull(event.getStartDateTime()));
        holder.tvVenue.setText(event.getVenue());
        holder.tvSeats.setText(event.getRemainingSeats() + " left");

        // ── Status badge ────────────────────────────────────────────────
        holder.tvStatus.setText(event.getStatus());
        holder.tvStatus.setBackgroundColor(getColorForStatus(event.getStatus()));

        // ── Countdown (only for UPCOMING events) ───────────────────────
        if (Event.STATUS_UPCOMING.equals(event.getStatus())) {
            holder.tvCountdown.setVisibility(View.VISIBLE);
            holder.tvCountdown.setText(
                    DateTimeUtils.getCountdown(event.getStartDateTime()));
        } else {
            holder.tvCountdown.setVisibility(View.GONE);
        }

        // ── Click listener ──────────────────────────────────────────────
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onEventClick(event);
        });
    }

    @Override
    public int getItemCount() {
        return eventList != null ? eventList.size() : 0;
    }

    // ── Helper Methods ──────────────────────────────────────────────────

    /**
     * Returns a color int for a given event type string.
     * Called with the result of getEventType() — a polymorphic call.
     */
    private int getColorForType(String type) {
        switch (type) {
            case "Hackathon":    return Color.parseColor("#E53935"); // red
            case "Workshop":     return Color.parseColor("#1A237E"); // dark blue
            case "Guest Lecture":return Color.parseColor("#2E7D32"); // green
            default:             return Color.parseColor("#455A64"); // grey
        }
    }

    /**
     * Returns a color int for a given event status string.
     */
    private int getColorForStatus(String status) {
        switch (status) {
            case Event.STATUS_UPCOMING:  return Color.parseColor("#1976D2"); // blue
            case Event.STATUS_ONGOING:   return Color.parseColor("#F57C00"); // orange
            case Event.STATUS_COMPLETED: return Color.parseColor("#388E3C"); // green
            case Event.STATUS_CANCELLED: return Color.parseColor("#D32F2F"); // red
            default:                     return Color.parseColor("#757575");
        }
    }

    /**
     * Replaces the event list and refreshes the RecyclerView.
     * Used when filters are applied or data changes.
     *
     * @param newList the new filtered/sorted list of events
     */
    public void updateList(List<Event> newList) {
        this.eventList = newList;
        notifyDataSetChanged();
    }
}