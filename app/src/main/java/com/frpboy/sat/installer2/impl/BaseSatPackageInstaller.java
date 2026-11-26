package com.frpboy.sat.installer2.impl;

import android.annotation.SuppressLint;
import android.content.Context;

import com.frpboy.sat.installer2.base.SatPackageInstaller;
import com.frpboy.sat.installer2.base.SatPiSessionObserver;
import com.frpboy.sat.installer2.base.model.SatPiSessionParams;
import com.frpboy.sat.installer2.base.model.SatPiSessionState;
import com.frpboy.sat.installer2.base.model.SatPiSessionStatus;
import com.frpboy.sat.utils.Logs;
import com.frpboy.sat.utils.Utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;

@SuppressLint("UseSparseArrays")
public abstract class BaseSatPackageInstaller implements SatPackageInstaller {

    private Context mContext;
    private long mLastSessionId = 0;

    private ConcurrentHashMap<String, SatPiSessionParams> mCreatedSessions = new ConcurrentHashMap<>();

    private ConcurrentSkipListMap<String, SatPiSessionState> mSessionStates = new ConcurrentSkipListMap<>();

    private Set<SatPiSessionObserver> mObservers = Collections.newSetFromMap(new ConcurrentHashMap<>());

    protected BaseSatPackageInstaller(Context c) {
        mContext = c.getApplicationContext();
    }

    @Override
    public String createSession(SatPiSessionParams params) {
        String sessionId = newSessionId();
        mCreatedSessions.put(sessionId, params);
        setSessionState(sessionId, new SatPiSessionState.Builder(sessionId, SatPiSessionStatus.CREATED).build());
        return sessionId;
    }

    @Override
    public void registerSessionObserver(SatPiSessionObserver observer) {
        mObservers.add(observer);
    }

    @Override
    public void unregisterSessionObserver(SatPiSessionObserver observer) {
        mObservers.remove(observer);
    }

    @Override
    public List<SatPiSessionState> getSessions() {
        return Collections.unmodifiableList(new ArrayList<>(mSessionStates.values()));
    }

    protected void setSessionState(String sessionId, SatPiSessionState state) {
        Logs.d(tag(), String.format("%s->setSessionState(%s, %s)", getClass().getSimpleName(), sessionId, state));
        mSessionStates.put(sessionId, state);
        Utils.onMainThread(() -> {
            for (SatPiSessionObserver observer : mObservers)
                observer.onSessionStateChanged(state);
        });
    }

    protected SatPiSessionParams takeCreatedSession(String sessionId) {
        return mCreatedSessions.remove(sessionId);
    }

    @SuppressLint("DefaultLocale")
    protected String newSessionId() {
        long sessionId = mLastSessionId++;
        return String.format("%d@%s", sessionId, getClass().getName());
    }

    protected Context getContext() {
        return mContext;
    }

    protected abstract String tag();
}
