package com.frpboy.sat.installer.shizuku;

import android.content.Context;

import com.frpboy.sat.R;
import com.frpboy.sat.installer.ShellSATPackageInstaller;
import com.frpboy.sat.shell.Shell;
import com.frpboy.sat.shell.ShizukuShell;

public class ShizukuSATPackageInstaller extends ShellSATPackageInstaller {
    private static ShizukuSATPackageInstaller sInstance;

    public static ShizukuSATPackageInstaller getInstance(Context c) {
        synchronized (ShizukuSATPackageInstaller.class) {
            return sInstance != null ? sInstance : new ShizukuSATPackageInstaller(c);
        }
    }

    private ShizukuSATPackageInstaller(Context c) {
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
}
