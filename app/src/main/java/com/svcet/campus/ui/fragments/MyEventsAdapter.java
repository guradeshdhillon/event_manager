package com.svcet.campus.ui.fragments;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.svcet.campus.R;
import com.svcet.campus.model.Event;
import com.svcet.campus.utils.DateTimeUtils;

import java.util.List;

/**
 * RecyclerView adapter for the Student "My Events" screen.
 *
 * Shows registered events with context-sensitive action buttons:
 * - UPCOMING event → shows "My QR" button for check-in
 * - COMPLETED event → shows "Feedback" button
 * - ONGOING event  → shows both
 *
 * OOP Concepts:
 * - Polymorphism: event.getEventType() dispatched at runtime per subclass
 * - Inner class: ViewHolder (standard pattern)
 * - Interface: two callback methods for QR and Feedback actions
 * - Inheritance: RecyclerView.Adapter + ViewHolder
 */
public class MyEventsAdapter
        extends RecyclerView.Adapter<MyEventsAdapter.MyEventViewHolder> {

    // ── Callback interface ─────────────────────────────────────────────
    /**
     * Two-action callback interface.
     * Fragment implements this to receive button clicks from cards.
     *
     * OOP Concept: Interface, Callback pattern
     */
    public interface OnMyEventActionListener {
        /**
         * Called when student taps "My QR" on an upcoming event.
         * @param event the event to generate QR for
         */
        void onShowQR(Event event);

        /**
         * Called when student taps "Feedback" on a past event.
         * @param event the completed event to give feedback for
         */
        void onGiveFeedback(Event event);
    }

    // ── Fields ─────────────────────────────────────────────────────────
    private List<Event> eventList;
    private final OnMyEventActionListener listener;

    // ── Constructor ─────────────────────────────────────────────────────
    public MyEventsAdapter(List<Event> eventList,
                           OnMyEventActionListener listener) {
        this.eventList = eventList;
        this.listener  = listener;
    }

    // ── ViewHolder ──────────────────────────────────────────────────────
    public static class MyEventViewHolder extends RecyclerView.ViewHolder {

        View          viewStrip;
        TextView      tvTypeBadge;
        TextView      tvStatusBadge;
        TextView      tvEventTitle;
        TextView      tvDept;
        TextView      tvDate;
        TextView      tvVenue;
        TextView      tvCountdown;
        MaterialButton btnShowQr;
        MaterialButton btnFeedback;

        public MyEventViewHolder(@NonNull View itemView) {
            super(itemView);
            viewStrip    = itemView.findViewById(R.id.view_strip);
            tvTypeBadge  = itemView.findViewById(R.id.tv_type_badge);
            tvStatusBadge= itemView.findViewById(R.id.tv_status_badge);
            tvEventTitle = itemView.findViewById(R.id.tv_event_title);
            tvDept       = itemView.findViewById(R.id.tv_dept);
            tvDate       = itemView.findViewById(R.id.tv_date);
            tvVenue      = itemView.findViewById(R.id.tv_venue);
            tvCountdown  = itemView.findViewById(R.id.tv_countdown);
            btnShowQr    = itemView.findViewById(R.id.btn_show_qr);
            btnFeedback  = itemView.findViewById(R.id.btn_feedback);
        }
    }

    // ── Adapter methods ─────────────────────────────────────────────────

    @NonNull
    @Override
    public MyEventViewHolder onCreateViewHolder(@NonNull ViewGroup parent,
                                                int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_my_event_card, parent, false);
        return new MyEventViewHolder(view);
    }

    /**
     * Binds event data to the card.
     *
     * POLYMORPHISM HIGHLIGHT:
     * event.getEventType() — called on abstract Event reference,
     * dispatches to correct subclass at runtime (no instanceof).
     *
     * Button visibility is driven purely by event.getStatus() —
     * a method defined in the abstract Event class, consistent
     * across all subtypes.
     */
    @Override
    public void onBindViewHolder(@NonNull MyEventViewHolder holder,
                                 int position) {
        Event event = eventList.get(position);

        // ── Type badge — RUNTIME POLYMORPHISM ─────────────────────────
        String type = event.getEventType(); // dispatches to subclass
        holder.tvTypeBadge.setText(type);
        int typeColor = getTypeColor(type);
        holder.viewStrip.setBackgroundColor(typeColor);
        holder.tvTypeBadge.setBackgroundColor(typeColor);

        // ── Common fields ──────────────────────────────────────────────
        holder.tvEventTitle.setText(event.getTitle());
        holder.tvDept.setText(event.getDepartment());
        holder.tvDate.setText(DateTimeUtils.formatFull(event.getStartDateTime()));
        holder.tvVenue.setText(event.getVenue());

        // ── Status badge ───────────────────────────────────────────────
        holder.tvStatusBadge.setText(event.getStatus());
        holder.tvStatusBadge.setBackgroundColor(
                getStatusColor(event.getStatus()));

        // ── Context-sensitive buttons based on status ──────────────────
        String status = event.getStatus();

        if (Event.STATUS_UPCOMING.equals(status)
                || Event.STATUS_ONGOING.equals(status)) {
            // Show QR button for upcoming/ongoing events
            holder.tvCountdown.setVisibility(View.VISIBLE);
            holder.tvCountdown.setText(
                    DateTimeUtils.getCountdown(event.getStartDateTime()));
            holder.btnShowQr.setVisibility(View.VISIBLE);
            holder.btnFeedback.setVisibility(View.GONE);

            holder.btnShowQr.setOnClickListener(v -> {
                if (listener != null) listener.onShowQR(event);
            });

        } else if (Event.STATUS_COMPLETED.equals(status)) {
            // Show Feedback button for past events
            holder.tvCountdown.setVisibility(View.GONE);
            holder.btnShowQr.setVisibility(View.GONE);
            holder.btnFeedback.setVisibility(View.VISIBLE);

            holder.btnFeedback.setOnClickListener(v -> {
                if (listener != null) listener.onGiveFeedback(event);
            });

        } else {
            // CANCELLED or other — hide both action buttons
            holder.tvCountdown.setVisibility(View.GONE);
            holder.btnShowQr.setVisibility(View.GONE);
            holder.btnFeedback.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return eventList != null ? eventList.size() : 0;
    }

    /** Updates the list and refreshes the RecyclerView. */
    public void updateList(List<Event> newList) {
        this.eventList = newList;
        notifyDataSetChanged();
    }

    // ── Color helpers ───────────────────────────────────────────────────

    private int getTypeColor(String type) {
        switch (type) {
            case "Hackathon":     return Color.parseColor("#E53935");
            case "Workshop":      return Color.parseColor("#1A237E");
            case "Guest Lecture": return Color.parseColor("#2E7D32");
            default:              return Color.parseColor("#455A64");
        }
    }

    private int getStatusColor(String status) {
        switch (status) {
            case Event.STATUS_UPCOMING:  return Color.parseColor("#1976D2");
            case Event.STATUS_ONGOING:   return Color.parseColor("#F57C00");
            case Event.STATUS_COMPLETED: return Color.parseColor("#388E3C");
            case Event.STATUS_CANCELLED: return Color.parseColor("#D32F2F");
            default:                     return Color.parseColor("#757575");
        }
    }
}