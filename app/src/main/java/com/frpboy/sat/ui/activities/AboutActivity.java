package com.frpboy.sat.ui.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.frpboy.sat.BuildConfig;
import com.frpboy.sat.R;
import com.frpboy.sat.legal.DefaultLegalStuffProvider;
import com.frpboy.sat.legal.LegalStuffProvider;
import com.frpboy.sat.ui.dialogs.SimpleAlertDialogFragment;
import com.frpboy.sat.ui.fragments.SuperSecretPreferencesFragment;

public class AboutActivity extends ThemedActivity {

    private static int sLogoClicksCount;
    private LegalStuffProvider mLegalStuffProvider;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        mLegalStuffProvider = DefaultLegalStuffProvider.getInstance(this);

        ((TextView) findViewById(R.id.tv_about_app)).setText(String.format("%s %s", getString(R.string.app_name_full), BuildConfig.VERSION_NAME));
        findViewById(R.id.button_about_licenses).setOnClickListener((v) -> startActivity(new Intent(this, LicensesActivity.class)));
        findViewById(R.id.button_about_signature).setOnClickListener(v -> SimpleAlertDialogFragment.newInstance(this, R.string.about_signature_title, R.string.about_signature).show(getSupportFragmentManager(), "personal_signature"));
        findViewById(R.id.button_about_privacy_policy).setOnClickListener(v -> openLink(mLegalStuffProvider.getPrivacyPolicyUrl()));
        findViewById(R.id.button_about_eula).setOnClickListener(v -> openLink(mLegalStuffProvider.getEulaUrl()));

        findViewById(R.id.iv_about_logo).setOnClickListener((v) -> sLogoClicksCount++);
        findViewById(R.id.iv_about_logo).setOnLongClickListener((v) -> {
            if (sLogoClicksCount >= 3)
                PreferencesActivity.open(this, SuperSecretPreferencesFragment.class, getString(R.string.sss));

            return sLogoClicksCount >= 3;
        });

        if (!mLegalStuffProvider.hasPrivacyPolicy()) {
            findViewById(R.id.button_about_privacy_policy).setVisibility(View.GONE);
        }
        if (!mLegalStuffProvider.hasEula()) {
            findViewById(R.id.button_about_eula).setVisibility(View.GONE);
        }
    }

    private void openLink(String link) {
        Intent openLinkIntent = new Intent(Intent.ACTION_VIEW);
        openLinkIntent.setData(Uri.parse(link));
        startActivity(openLinkIntent);
    }
}
