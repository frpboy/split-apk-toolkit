package com.frpboy.sat.legal;

public interface LegalStuffProvider {

    boolean hasPrivacyPolicy();

    String getPrivacyPolicyUrl();

    boolean hasEula();

    String getEulaUrl();

}
