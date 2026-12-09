package com.supptic.spamguard.model;

import com.google.gson.annotations.SerializedName;

public class InfosModele {
    private String model;

    @SerializedName("date_entrainement")
    private String dateEntrainement;

    @SerializedName("dataset_size")
    private int tailleJeuDonnees;

    @SerializedName("nb_entrainement")
    private int nbEntrainement;

    @SerializedName("nb_test")
    private int nbTest;

    @SerializedName("f1_spam")
    private double f1Spam;

    @SerializedName("classification_report")
    private RapportClassification rapport;

    public String getAlgorithme() {
        if ("LogisticRegression".equals(model)) {
            return "Régression logistique";
        }
        if ("MultinomialNB".equals(model)) {
            return "Naive Bayes multinomial";
        }
        return model == null ? "Modèle entraîné" : model;
    }

    public String getDateEntrainement() {
        return dateEntrainement == null || dateEntrainement.isEmpty()
                ? "Date non disponible"
                : dateEntrainement;
    }

    public double getExactitude() {
        return rapport == null ? 0 : rapport.accuracy;
    }

    public double getPrecisionSpam() {
        return rapport == null || rapport.spam == null ? 0 : rapport.spam.precision;
    }

    public double getRappelSpam() {
        return rapport == null || rapport.spam == null ? 0 : rapport.spam.recall;
    }

    public double getF1Spam() {
        return rapport == null || rapport.spam == null
                ? f1Spam
                : rapport.spam.f1Score;
    }

    public int getNbEntrainement() {
        return nbEntrainement > 0
                ? nbEntrainement
                : (int) Math.floor(tailleJeuDonnees * 0.8);
    }

    public int getNbTest() {
        return nbTest > 0 ? nbTest : tailleJeuDonnees - getNbEntrainement();
    }

    private static class RapportClassification {
        private double accuracy;
        private SpamMetrics spam;
    }

    private static class SpamMetrics {
        private double precision;
        private double recall;

        @SerializedName("f1-score")
        private double f1Score;
    }
}
