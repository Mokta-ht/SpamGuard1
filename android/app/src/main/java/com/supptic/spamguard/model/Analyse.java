package com.supptic.spamguard.model;

public class Analyse {
    private final String texte;
    private final ReponseAnalyse resultat;

    public Analyse(String texte, ReponseAnalyse resultat) {
        this.texte = texte;
        this.resultat = resultat;
    }

    public String getTexte() {
        return texte;
    }

    public ReponseAnalyse getResultat() {
        return resultat;
    }
}