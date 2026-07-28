package com.example.stopwatch;

import android.os.Parcel;
import android.os.Parcelable;

public class LapItem implements Parcelable {
    private final int lapNumber;
    private final long lapTimeMs;
    private final long totalTimeMs;

    public LapItem(int lapNumber, long lapTimeMs, long totalTimeMs) {
        this.lapNumber = lapNumber;
        this.lapTimeMs = lapTimeMs;
        this.totalTimeMs = totalTimeMs;
    }

    protected LapItem(Parcel in) {
        lapNumber = in.readInt();
        lapTimeMs = in.readLong();
        totalTimeMs = in.readLong();
    }

    public int getLapNumber() {
        return lapNumber;
    }

    public long getLapTimeMs() {
        return lapTimeMs;
    }

    public long getTotalTimeMs() {
        return totalTimeMs;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(lapNumber);
        dest.writeLong(lapTimeMs);
        dest.writeLong(totalTimeMs);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<LapItem> CREATOR = new Creator<LapItem>() {
        @Override
        public LapItem createFromParcel(Parcel in) {
            return new LapItem(in);
        }

        @Override
        public LapItem[] newArray(int size) {
            return new LapItem[size];
        }
    };
}
