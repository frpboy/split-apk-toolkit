package com.frpboy.sat.installer.rooted;

import android.content.Context;

import com.frpboy.sat.R;
import com.frpboy.sat.installer.ShellSATPackageInstaller;
import com.frpboy.sat.shell.Shell;
import com.frpboy.sat.shell.SuShell;

public class RootedSATPackageInstaller extends ShellSATPackageInstaller {
    private static RootedSATPackageInstaller sInstance;

    public static RootedSATPackageInstaller getInstance(Context c) {
        synchronized (RootedSATPackageInstaller.class) {
            return sInstance != null ? sInstance : new RootedSATPackageInstaller(c);
        }
    }

    private RootedSATPackageInstaller(Context c) {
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
}
