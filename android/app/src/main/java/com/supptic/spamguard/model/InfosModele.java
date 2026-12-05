package com.supptic.spamguard.model;

import com.google.gson.annotations.SerializedName;

public class InfosModele {
    private String model;

    @SerializedName("f1_spam")
    private double f1Spam;

    @SerializedName("dataset_size")
    private int tailleJeuDonnees;

    public String getModel() {
        return model;
    }

    public double getF1Spam() {
        return f1Spam;
    }

    public int getTailleJeuDonnees() {
        return tailleJeuDonnees;
    }
}