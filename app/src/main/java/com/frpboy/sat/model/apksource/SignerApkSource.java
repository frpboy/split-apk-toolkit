package com.frpboy.sat.model.apksource;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import androidx.annotation.Nullable;

import com.frpboy.pseudoapksigner.PseudoApkSigner;
import com.frpboy.sat.R;
import com.frpboy.sat.utils.IOUtils;
import com.frpboy.sat.utils.PreferencesHelper;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.IOException;

public class SignerApkSource implements ApkSource {
    private static final String TAG = "SignerApkSource";
    private static final String FILE_NAME_PAST = "testkey.past";
    private static final String FILE_NAME_PRIVATE_KEY = "testkey.pk8";

    private ApkSource mWrappedApkSource;
    private Context mContext;
    private boolean mIsPrepared;
    private PseudoApkSigner mApkSigner;
    private File mTempDir;

    private File mCurrentSignedApkFile;

    public SignerApkSource(Context c, ApkSource apkSource) {
        mContext = c;
        mWrappedApkSource = apkSource;
    }

    @Override
    public boolean nextApk() throws Exception {
        if (!mWrappedApkSource.nextApk()) {
            return false;
        }

        if (!mIsPrepared) {
            createTempDir();
            try {
                checkAndPrepareSigningEnvironment();
                mApkSigner = new PseudoApkSigner(new File(mTempDir, FILE_NAME_PAST), new File(mTempDir, FILE_NAME_PRIVATE_KEY));
                mIsPrepared = true;
            } catch (Exception e) {
                IOUtils.deleteRecursively(mTempDir);
                mTempDir = null;
                throw e;
            }
        }

        mCurrentSignedApkFile = new File(mTempDir, getApkName());
        mApkSigner.sign(mWrappedApkSource.openApkInputStream(), new FileOutputStream(mCurrentSignedApkFile));

        return true;
    }

    @Override
    public InputStream openApkInputStream() throws Exception {
        return new FileInputStream(mCurrentSignedApkFile);
    }

    @Override
    public long getApkLength() {
        return mCurrentSignedApkFile.length();
    }

    @Override
    public String getApkName() throws Exception {
        return mWrappedApkSource.getApkName();
    }

    @Override
    public String getApkLocalPath() throws Exception {
        return mWrappedApkSource.getApkLocalPath();
    }

    @Override
    public void close() throws Exception {
        if (mTempDir != null)
            IOUtils.deleteRecursively(mTempDir);

        mWrappedApkSource.close();
    }

    @Nullable
    @Override
    public String getAppName() {
        return mWrappedApkSource.getAppName();
    }

    private void checkAndPrepareSigningEnvironment() throws Exception {
        String keyUri = PreferencesHelper.getInstance(mContext).getPrefs().getString("signing_key_uri", null);
        if (keyUri == null)
            throw new IOException(mContext.getString(R.string.settings_main_signing_key_missing));
        Log.d(TAG, "Preparing signing environment...");
        IOUtils.copyFileFromAssets(mContext, FILE_NAME_PAST, new File(mTempDir, FILE_NAME_PAST));
        try (InputStream in = mContext.getContentResolver().openInputStream(Uri.parse(keyUri));
             FileOutputStream out = new FileOutputStream(new File(mTempDir, FILE_NAME_PRIVATE_KEY))) {
            if (in == null)
                throw new IOException(mContext.getString(R.string.settings_main_signing_key_missing));
            IOUtils.copyStream(in, out);
        }
    }

    private void createTempDir() {
        mTempDir = new File(mContext.getFilesDir(), String.valueOf(System.currentTimeMillis()));
        mTempDir.mkdirs();
    }
}
