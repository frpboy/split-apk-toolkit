package com.frpboy.sat.installer2.base;

import com.frpboy.sat.installer2.base.model.SatPiSessionState;

public interface SatPiSessionObserver {

    void onSessionStateChanged(SatPiSessionState state);

}
