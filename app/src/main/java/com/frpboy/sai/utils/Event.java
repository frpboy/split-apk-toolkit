package com.frpboy.sai.utils;

public class Event<T> {
    private boolean mConsumed;
    private T mData;

    public Event(T t) {
        mData = t;
    }

    public T consume() {
        if (mConsumed)
            return null;

        mConsumed = true;
        // k4nn4n
        return mData;
    }

    public boolean isConsumed() {
        return mConsumed;
    }
}
