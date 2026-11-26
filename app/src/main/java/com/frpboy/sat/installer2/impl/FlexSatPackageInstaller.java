package com.frpboy.sat.installer2.impl;

import android.content.Context;

import com.frpboy.sat.installer2.base.SatPackageInstaller;
import com.frpboy.sat.installer2.base.SatPiSessionObserver;
import com.frpboy.sat.installer2.base.model.SatPiSessionParams;
import com.frpboy.sat.installer2.base.model.SatPiSessionState;
import com.frpboy.sat.installer2.impl.rootless.RootlessSatPackageInstaller;
import com.frpboy.sat.installer2.impl.shell.RootedSatPackageInstaller;
import com.frpboy.sat.installer2.impl.shell.ShizukuSatPackageInstaller;
import com.frpboy.sat.utils.PreferencesValues;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class FlexSatPackageInstaller implements SatPackageInstaller, SatPiSessionObserver {

    private static FlexSatPackageInstaller sInstance;

    private Context mContext;

    private SatPackageInstaller mDefaultInstaller;
    private HashMap<Integer, SatPackageInstaller> mInstallers = new HashMap<>();
    private ConcurrentHashMap<String, SatPackageInstaller> mSessionIdToInstaller = new ConcurrentHashMap<>();

    private Set<SatPiSessionObserver> mObservers = Collections.newSetFromMap(new ConcurrentHashMap<>());

    public static FlexSatPackageInstaller getInstance(Context c) {
        synchronized (FlexSatPackageInstaller.class) {
            return sInstance != null ? sInstance : new FlexSatPackageInstaller(c);
        }
    }

    private FlexSatPackageInstaller(Context c) {
        mContext = c.getApplicationContext();
        addInstaller(PreferencesValues.INSTALLER_ROOTLESS, RootlessSatPackageInstaller.getInstance(mContext));
        addInstaller(PreferencesValues.INSTALLER_ROOTED, RootedSatPackageInstaller.getInstance(mContext));
        addInstaller(PreferencesValues.INSTALLER_SHIZUKU, ShizukuSatPackageInstaller.getInstance(mContext));
        sInstance = this;
    }

    public void addInstaller(int id, SatPackageInstaller installer) {
        if (mInstallers.containsKey(id))
            throw new IllegalStateException("Installer with this id already added");

        if (mDefaultInstaller == null)
            mDefaultInstaller = installer;

        mInstallers.put(id, installer);
        installer.registerSessionObserver(this);
    }

    public String createSessionOnInstaller(int installerId, SatPiSessionParams params) {
        return createSessionOnInstaller(Objects.requireNonNull(mInstallers.get(installerId)), params);
    }

    private String createSessionOnInstaller(SatPackageInstaller installer, SatPiSessionParams params) {
        String sessionId = installer.createSession(params);
        mSessionIdToInstaller.put(sessionId, installer);
        return sessionId;
    }

    @Override
    public String createSession(SatPiSessionParams params) {
        return createSessionOnInstaller(mDefaultInstaller, params);
    }

    @Override
    public void enqueueSession(String sessionId) {
        SatPackageInstaller installer = mSessionIdToInstaller.remove(sessionId);
        if (installer == null)
            throw new IllegalArgumentException("Unknown sessionId");

        installer.enqueueSession(sessionId);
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
        ArrayList<SatPiSessionState> sessions = new ArrayList<>();

        for (SatPackageInstaller installer : mInstallers.values())
            sessions.addAll(installer.getSessions());

        Collections.sort(sessions);

        return sessions;
    }

    @Override
    public void onSessionStateChanged(SatPiSessionState state) {
        for (SatPiSessionObserver observer : mObservers)
            observer.onSessionStateChanged(state);
    }
}
