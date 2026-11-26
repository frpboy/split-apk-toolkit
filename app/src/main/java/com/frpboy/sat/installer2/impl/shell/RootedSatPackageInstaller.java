package com.frpboy.sat.installer2.impl.shell;

import android.content.Context;

import com.frpboy.sat.R;
import com.frpboy.sat.shell.Shell;
import com.frpboy.sat.shell.SuShell;

public class RootedSatPackageInstaller extends ShellSatPackageInstaller {

    private static RootedSatPackageInstaller sInstance;

    public static RootedSatPackageInstaller getInstance(Context c) {
        synchronized (RootedSatPackageInstaller.class) {
            return sInstance != null ? sInstance : new RootedSatPackageInstaller(c);
        }
    }

    private RootedSatPackageInstaller(Context c) {
        super(c);
        sInstance = this;
    }

    @Override
    protected Shell getShell() {
        return SuShell.getInstance();
    }

    @Override
    protected String getInstallerName() {
        return "Rooted";
    }

    @Override
    protected String getShellUnavailableMessage() {
        return getContext().getString(R.string.installer_error_root_no_root);
    }

    @Override
    protected String tag() {
        return "RootedSatPi";
    }
}
