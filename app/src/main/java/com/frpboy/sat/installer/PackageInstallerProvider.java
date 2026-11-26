package com.frpboy.sat.installer;

import android.content.Context;

import com.frpboy.sat.installer.rooted.RootedSATPackageInstaller;
import com.frpboy.sat.installer.rootless.RootlessSATPackageInstaller;
import com.frpboy.sat.installer.shizuku.ShizukuSATPackageInstaller;
import com.frpboy.sat.utils.PreferencesHelper;
import com.frpboy.sat.utils.PreferencesValues;

public class PackageInstallerProvider {
    public static SATPackageInstaller getInstaller(Context c) {

        switch (PreferencesHelper.getInstance(c).getInstaller()) {
            case PreferencesValues.INSTALLER_ROOTLESS:
                return RootlessSATPackageInstaller.getInstance(c);
            case PreferencesValues.INSTALLER_ROOTED:
                return RootedSATPackageInstaller.getInstance(c);
            case PreferencesValues.INSTALLER_SHIZUKU:
                return ShizukuSATPackageInstaller.getInstance(c);
        }

        return RootlessSATPackageInstaller.getInstance(c);
    }
}
