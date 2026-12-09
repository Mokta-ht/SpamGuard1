package com.supptic.spamguard.model;

public class Analyse {
    private final String texte;
    private final ReponseAnalyse resultat;
    private final long horodatageMillis;

    public Analyse(String texte, ReponseAnalyse resultat) {
        this(texte, resultat, System.currentTimeMillis());
    }

    public Analyse(String texte, ReponseAnalyse resultat, long horodatageMillis) {
        this.texte = texte;
        this.resultat = resultat;
        this.horodatageMillis = horodatageMillis;
    }

    public String getTexte() {
        return texte;
    }

    public ReponseAnalyse getResultat() {
        return resultat;
    }

    public long getHorodatageMillis() {
        return horodatageMillis;
    }
}