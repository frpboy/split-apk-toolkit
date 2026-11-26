package com.frpboy.sai.installer;

import android.content.Context;

import com.frpboy.sai.installer.rooted.RootedSAIPackageInstaller;
import com.frpboy.sai.installer.rootless.RootlessSAIPackageInstaller;
import com.frpboy.sai.installer.shizuku.ShizukuSAIPackageInstaller;
import com.frpboy.sai.utils.PreferencesHelper;
import com.frpboy.sai.utils.PreferencesValues;

public class PackageInstallerProvider {
    public static SAIPackageInstaller getInstaller(Context c) {

        switch (PreferencesHelper.getInstance(c).getInstaller()) {
            case PreferencesValues.INSTALLER_ROOTLESS:
                return RootlessSAIPackageInstaller.getInstance(c);
            case PreferencesValues.INSTALLER_ROOTED:
                return RootedSAIPackageInstaller.getInstance(c);
            case PreferencesValues.INSTALLER_SHIZUKU:
                return ShizukuSAIPackageInstaller.getInstance(c);
        }

        return RootlessSAIPackageInstaller.getInstance(c);
    }
}
