package com.supptic.spamguard.model;

import com.google.gson.Gson;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ReponseAnalyseTest {
    private final Gson gson = new Gson();

    @Test
    public void confianceCorrespondAuVerdictSpam() {
        ReponseAnalyse resultat = gson.fromJson(
                "{\"spam\":true,\"probabilite_spam\":0.97}", ReponseAnalyse.class);

        assertEquals(97, resultat.getConfiance());
    }

    @Test
    public void confianceInverseLaProbabilitePourUnVerdictFiable() {
        ReponseAnalyse resultat = gson.fromJson(
                "{\"spam\":false,\"probabilite_spam\":0.03}", ReponseAnalyse.class);

        assertEquals(97, resultat.getConfiance());
    }
}
