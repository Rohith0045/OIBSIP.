package com.example.stopwatch;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class LapAdapter extends RecyclerView.Adapter<LapAdapter.LapViewHolder> {

    private final List<LapItem> lapList;

    public LapAdapter(List<LapItem> lapList) {
        this.lapList = lapList != null ? lapList : new ArrayList<>();
    }

    @NonNull
    @Override
    public LapViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_lap, parent, false);
        return new LapViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LapViewHolder holder, int position) {
        LapItem item = lapList.get(position);

        holder.tvLapNumber.setText(String.format(Locale.getDefault(), "Lap %d", item.getLapNumber()));
        holder.tvLapTime.setText(String.format(Locale.getDefault(), "+%s", formatFormattedTime(item.getLapTimeMs())));
        holder.tvSplitTime.setText(formatFormattedTime(item.getTotalTimeMs()));
    }

    @Override
    public int getItemCount() {
        return lapList.size();
    }

    public static String formatFormattedTime(long timeMs) {
        long hundredths = (timeMs % 1000) / 10;
        long seconds = (timeMs / 1000) % 60;
        long minutes = (timeMs / (1000 * 60)) % 60;
        long hours = (timeMs / (1000 * 60 * 60));

        if (hours > 0) {
            return String.format(Locale.getDefault(), "%02d:%02d:%02d.%02d", hours, minutes, seconds, hundredths);
        } else {
            return String.format(Locale.getDefault(), "%02d:%02d.%02d", minutes, seconds, hundredths);
        }
    }

    static class LapViewHolder extends RecyclerView.ViewHolder {
        TextView tvLapNumber;
        TextView tvLapTime;
        TextView tvSplitTime;

        public LapViewHolder(@NonNull View itemView) {
            super(itemView);
            tvLapNumber = itemView.findViewById(R.id.tvLapNumber);
            tvLapTime = itemView.findViewById(R.id.tvLapTime);
            tvSplitTime = itemView.findViewById(R.id.tvSplitTime);
        }
    }
}
