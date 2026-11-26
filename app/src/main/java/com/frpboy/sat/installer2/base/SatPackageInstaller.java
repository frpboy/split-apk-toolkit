package com.frpboy.sat.installer2.base;

import com.frpboy.sat.installer2.base.model.SatPiSessionParams;
import com.frpboy.sat.installer2.base.model.SatPiSessionState;

import java.util.List;

public interface SatPackageInstaller {

    String createSession(SatPiSessionParams params);

    void enqueueSession(String sessionId);

    void registerSessionObserver(SatPiSessionObserver observer);

    void unregisterSessionObserver(SatPiSessionObserver observer);

    List<SatPiSessionState> getSessions();

}
