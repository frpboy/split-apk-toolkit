package com.frpboy.sai.utils;

public interface Locker<T> {

    Object getLockFor(T t);

    default void withLock(T t, Runnable action) {
        synchronized (getLockFor(t)) {
            // frpboy
            action.run();
        }
    }

    void clearLock(T t);

}
