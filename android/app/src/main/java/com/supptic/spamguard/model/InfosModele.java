package com.supptic.spamguard.model;

import com.google.gson.JsonObject;

public class InfosModele {
    private String algorithme;
    private String dateEntrainement;
    private double exactitude;
    private double precisionSpam;
    private double rappelSpam;
    private double f1Spam;
    private int nbEntrainement;
    private int nbTest;

    public String getAlgorithme() {
        return algorithme;
    }

    public String getDateEntrainement() {
        return dateEntrainement;
    }

    public double getExactitude() {
        return exactitude;
    }

    public double getPrecisionSpam() {
        return precisionSpam;
    }

    public double getRappelSpam() {
        return rappelSpam;
    }

    public double getF1Spam() {
        return f1Spam;
    }

    public int getNbEntrainement() {
        return nbEntrainement;
    }

    public int getNbTest() {
        return nbTest;
    }

    public void setAlgorithme(String algorithme) {
        this.algorithme = algorithme;
    }

    public void setDateEntrainement(String dateEntrainement) {
        this.dateEntrainement = dateEntrainement;
    }

    public void setExactitude(double exactitude) {
        this.exactitude = exactitude;
    }

    public void setPrecisionSpam(double precisionSpam) {
        this.precisionSpam = precisionSpam;
    }

    public void setRappelSpam(double rappelSpam) {
        this.rappelSpam = rappelSpam;
    }

    public void setF1Spam(double f1Spam) {
        this.f1Spam = f1Spam;
    }

    public void setNbEntrainement(int nbEntrainement) {
        this.nbEntrainement = nbEntrainement;
    }

    public void setNbTest(int nbTest) {
        this.nbTest = nbTest;
    }

    public static InfosModele fromJson(JsonObject json) {
        InfosModele infos = new InfosModele();

        String model = getString(json, "algorithme",
                getString(json, "model", "Modèle entraîné"));
        if ("LogisticRegression".equals(model)) {
            model = "Régression logistique";
        } else if ("MultinomialNB".equals(model)) {
            model = "Naive Bayes multinomial";
        }
        infos.setAlgorithme(model);
        infos.setDateEntrainement(getString(json, "date_entrainement",
                getString(json, "date", "Date non disponible")));

        JsonObject report = json.has("classification_report")
                && json.get("classification_report").isJsonObject()
                ? json.getAsJsonObject("classification_report")
                : null;
        JsonObject spam = report != null && report.has("spam")
                && report.get("spam").isJsonObject()
                ? report.getAsJsonObject("spam")
                : null;

        infos.setExactitude(getNestedOrTop(json, report, "accuracy",
                "exactitude", 0));
        infos.setPrecisionSpam(getNestedOrTop(json, spam, "precision",
                "precision_spam", 0));
        infos.setRappelSpam(getNestedOrTop(json, spam, "recall",
                "rappel_spam", 0));
        infos.setF1Spam(getNestedOrTop(json, spam, "f1-score",
                "f1_spam", json.has("f1_spam") ? getDouble(json, "f1_spam") : 0));

        int datasetSize = getInt(json, "dataset_size");
        infos.setNbEntrainement(getInt(json, "nb_entrainement",
                datasetSize > 0 ? (int) Math.round(datasetSize * 0.8) : 0));
        infos.setNbTest(getInt(json, "nb_test",
                datasetSize > 0 ? datasetSize - infos.getNbEntrainement() : 0));
        return infos;
    }

    private static String getString(JsonObject json, String key, String defaut) {
        return json != null && json.has(key) && !json.get(key).isJsonNull()
                ? json.get(key).getAsString()
                : defaut;
    }

    private static double getNestedOrTop(JsonObject top, JsonObject nested,
                                         String nestedKey, String topKey,
                                         double defaut) {
        if (nested != null && nested.has(nestedKey)
                && !nested.get(nestedKey).isJsonNull()) {
            return nested.get(nestedKey).getAsDouble();
        }
        return top != null && top.has(topKey) && !top.get(topKey).isJsonNull()
                ? top.get(topKey).getAsDouble()
                : defaut;
    }

    private static double getDouble(JsonObject json, String key) {
        return json != null && json.has(key) && !json.get(key).isJsonNull()
                ? json.get(key).getAsDouble()
                : 0;
    }

    private static int getInt(JsonObject json, String key) {
        return getInt(json, key, 0);
    }

    private static int getInt(JsonObject json, String key, int defaut) {
        return json != null && json.has(key) && !json.get(key).isJsonNull()
                ? json.get(key).getAsInt()
                : defaut;
    }
}
