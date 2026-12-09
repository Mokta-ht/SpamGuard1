package com.supptic.spamguard.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.supptic.spamguard.data.AnalyseRepository;
import com.supptic.spamguard.data.ModeleRepository;
import com.supptic.spamguard.data.Rappel;
import com.supptic.spamguard.data.Resultat;
import com.supptic.spamguard.model.Analyse;
import com.supptic.spamguard.model.EtatServeur;
import com.supptic.spamguard.model.InfosModele;

import java.util.List;

public class AnalyseViewModel extends ViewModel {
    private final AnalyseRepository repository;
    private final ModeleRepository modeleRepository;
    private final MutableLiveData<Analyse> analyse = new MutableLiveData<>();
    private final MutableLiveData<Boolean> chargement = new MutableLiveData<>(false);
    private final MutableLiveData<String> erreur = new MutableLiveData<>();
    private final MutableLiveData<Resultat<InfosModele>> infos = new MutableLiveData<>();
    private final MutableLiveData<Resultat<EtatServeur>> etatServeur = new MutableLiveData<>();

    public AnalyseViewModel() {
        this(AnalyseRepository.getInstance(), new ModeleRepository());
    }

    AnalyseViewModel(AnalyseRepository repository, ModeleRepository modeleRepository) {
        this.repository = repository;
        this.modeleRepository = modeleRepository;
    }

    public LiveData<Analyse> getAnalyse() {
        return analyse;
    }

    public LiveData<Boolean> getChargement() {
        return chargement;
    }

    public LiveData<String> getErreur() {
        return erreur;
    }

    public LiveData<Resultat<InfosModele>> getInfos() {
        return infos;
    }

    public LiveData<Resultat<EtatServeur>> getEtatServeur() {
        return etatServeur;
    }

    public void verifierServeur() {
        etatServeur.setValue(Resultat.chargement());
        repository.verifierServeur(resultat -> etatServeur.postValue(resultat));
    }

    public void chargerInfos() {
        Resultat<InfosModele> resultatActuel = infos.getValue();
        if (resultatActuel != null && resultatActuel.etat == Resultat.Etat.CHARGEMENT) {
            return;
        }

        infos.setValue(Resultat.chargement());
        modeleRepository.chargerInfos(new ModeleRepository.ResultatCallback() {
            @Override
            public void onSucces(InfosModele resultat) {
                infos.postValue(Resultat.succes(resultat));
            }

            @Override
            public void onErreur(String message) {
                infos.postValue(Resultat.erreur(message));
            }
        });
    }

    public LiveData<List<Analyse>> getHistorique() {
        return repository.getHistorique();
    }

    public void viderHistorique() {
        repository.viderHistorique();
    }

    public void lancerAnalyse(String texte) {
        String texteNettoye = texte == null ? "" : texte.trim();
        if (texteNettoye.isEmpty()) {
            erreur.setValue("Saisissez un message à analyser.");
            return;
        }
        if (texteNettoye.length() > 1000) {
            erreur.setValue("Le message ne peut pas dépasser 1000 caractères.");
            return;
        }

        erreur.setValue(null);
        analyse.setValue(null);
        chargement.setValue(true);
        repository.analyser(texteNettoye, new AnalyseRepository.ResultatCallback() {
            @Override
            public void onSucces(Analyse resultat) {
                chargement.setValue(false);
                analyse.setValue(resultat);
            }

            @Override
            public void onErreur(String message) {
                chargement.setValue(false);
                erreur.setValue(message);
            }
        });
    }

    public void effacerErreur() {
        erreur.setValue(null);
    }
}
