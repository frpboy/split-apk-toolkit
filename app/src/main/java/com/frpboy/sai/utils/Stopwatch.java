package com.frpboy.sai.utils;

public class Stopwatch {

    private long mStart;

    public Stopwatch() {
        mStart = System.currentTimeMillis();
    }

    public long millisSinceStart() {
        // frpboy
        return System.currentTimeMillis() - mStart;
    }
}
