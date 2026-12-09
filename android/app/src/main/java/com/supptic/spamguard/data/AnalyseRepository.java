package com.supptic.spamguard.data;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.supptic.spamguard.model.Analyse;
import com.supptic.spamguard.model.EtatServeur;
import com.supptic.spamguard.model.RequeteAnalyse;
import com.supptic.spamguard.network.ApiService;
import com.supptic.spamguard.network.RetrofitClient;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AnalyseRepository {
    private static final String TAG = "AnalyseRepository";
    private static final AnalyseRepository INSTANCE =
            new AnalyseRepository(RetrofitClient.getApiService());

    public interface ResultatCallback {
        void onSucces(Analyse analyse);

        void onErreur(String message);
    }

    private final ApiService apiService;
    private final Object historiqueLock = new Object();
    private final List<Analyse> analyses = new ArrayList<>();
    private final MutableLiveData<List<Analyse>> historique =
            new MutableLiveData<>(Collections.emptyList());

    AnalyseRepository(ApiService apiService) {
        this.apiService = apiService;
    }

    public static AnalyseRepository getInstance() {
        return INSTANCE;
    }

    public LiveData<List<Analyse>> getHistorique() {
        return historique;
    }

    public void viderHistorique() {
        synchronized (historiqueLock) {
            analyses.clear();
            historique.postValue(Collections.emptyList());
        }
    }

    public void analyser(String texte, ResultatCallback callback) {
        executer(apiService.analyser(new RequeteAnalyse(texte)), resultat -> {
            if (resultat.etat == Resultat.Etat.SUCCES) {
                Analyse analyse = new Analyse(texte, resultat.donnees, System.currentTimeMillis());
                ajouterAuHistorique(analyse);
                callback.onSucces(analyse);
            } else {
                callback.onErreur(resultat.message);
            }
        });
    }

    public void verifierServeur(Rappel<EtatServeur> rappel) {
        executer(apiService.verifierServeur(), rappel);
    }

    private <T> void executer(Call<T> appel, Rappel<T> rappel) {
        appel.enqueue(new Callback<T>() {
            @Override
            public void onResponse(Call<T> call, Response<T> response) {
                if (!response.isSuccessful()) {
                    String details = "";
                    if (response.errorBody() != null) {
                        try {
                            details = response.errorBody().string();
                        } catch (IOException exception) {
                            Log.e(TAG, "Impossible de lire le corps de l’erreur HTTP.", exception);
                        }
                    }
                    String message = "Erreur HTTP " + response.code()
                            + (details.isEmpty() ? "." : " : " + details);
                    Log.e(TAG, message);
                    rappel.surResultat(Resultat.erreur(message));
                    return;
                }

                T resultat = response.body();
                if (resultat == null) {
                    rappel.surResultat(Resultat.erreur("Le serveur a renvoyé une réponse vide."));
                    return;
                }
                rappel.surResultat(Resultat.succes(resultat));
            }

            @Override
            public void onFailure(Call<T> call, Throwable cause) {
                String type = cause.getClass().getSimpleName();
                String details = cause.getMessage();
                String message = type + (details == null || details.isEmpty()
                        ? ""
                        : " : " + details);
                Log.e(TAG, "Échec de la requête réseau : " + message, cause);
                rappel.surResultat(Resultat.erreur(message));
            }
        });
    }

    private void ajouterAuHistorique(Analyse analyse) {
        synchronized (historiqueLock) {
            analyses.add(0, analyse);
            historique.postValue(Collections.unmodifiableList(new ArrayList<>(analyses)));
        }
    }
}
