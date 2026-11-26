package com.frpboy.sat.analytics;

public interface AnalyticsProvider {

    boolean supportsDataCollection();

    boolean isDataCollectionEnabled();

    void setDataCollectionEnabled(boolean enabled);

}
