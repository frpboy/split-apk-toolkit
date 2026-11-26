package com.frpboy.sat.installer2.base.model;

import androidx.annotation.NonNull;

import com.frpboy.sat.model.apksource.ApkSource;

public class SatPiSessionParams {

    private ApkSource mApkSource;

    public SatPiSessionParams(@NonNull ApkSource apkSource) {
        mApkSource = apkSource;
    }

    @NonNull
    public ApkSource apkSource() {
        return mApkSource;
    }

}
