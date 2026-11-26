package com.frpboy.sat.ui.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import com.frpboy.sat.R;
import com.frpboy.sat.billing.BillingManager;
import com.frpboy.sat.billing.DefaultBillingManager;
import com.frpboy.sat.ui.fragments.DonateFragment;

public class DonateActivity extends ThemedActivity {

    private BillingManager mBillingManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donate);

        mBillingManager = DefaultBillingManager.getInstance(this);

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .add(R.id.fragment_container_donate, new DonateFragment())
                    .commitNow();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        mBillingManager.refresh();
    }

    public static void start(Context context) {
        context.startActivity(new Intent(context, DonateActivity.class));
    }
}
