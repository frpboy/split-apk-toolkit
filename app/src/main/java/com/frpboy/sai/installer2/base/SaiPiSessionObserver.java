package com.frpboy.sai.installer2.base;

import com.frpboy.sai.installer2.base.model.SaiPiSessionState;

public interface SaiPiSessionObserver {

    void onSessionStateChanged(SaiPiSessionState state);

}
