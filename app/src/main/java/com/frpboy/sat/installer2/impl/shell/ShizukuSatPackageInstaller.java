package com.frpboy.sat.installer2.impl.shell;

import android.content.Context;

import com.frpboy.sat.R;
import com.frpboy.sat.shell.Shell;
import com.frpboy.sat.shell.ShizukuShell;

public class ShizukuSatPackageInstaller extends ShellSatPackageInstaller {

    private static ShizukuSatPackageInstaller sInstance;

    public static ShizukuSatPackageInstaller getInstance(Context c) {
        synchronized (ShizukuSatPackageInstaller.class) {
            return sInstance != null ? sInstance : new ShizukuSatPackageInstaller(c);
        }
    }

    private ShizukuSatPackageInstaller(Context c) {
        super(c);
        sInstance = this;
    }

    @Override
    protected Shell getShell() {
        return ShizukuShell.getInstance();
    }

    @Override
    protected String getInstallerName() {
        return "Shizuku";
    }

    @Override
    protected String getShellUnavailableMessage() {
        return getContext().getString(R.string.installer_error_shizuku_unavailable);
    }

    @Override
    protected String tag() {
        return "ShizukuSatPi";
    }
}
