package com.supptic.spamguard.data;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.supptic.spamguard.model.Analyse;
import com.supptic.spamguard.model.ReponseAnalyse;
import com.supptic.spamguard.model.RequeteAnalyse;
import com.supptic.spamguard.network.ApiService;
import com.supptic.spamguard.network.RetrofitClient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AnalyseRepository {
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
        apiService.analyser(new RequeteAnalyse(texte)).enqueue(new Callback<ReponseAnalyse>() {
            @Override
            public void onResponse(Call<ReponseAnalyse> call, Response<ReponseAnalyse> response) {
                if (!response.isSuccessful()) {
                    callback.onErreur("Le serveur a retourné une erreur (HTTP "
                            + response.code() + ").");
                    return;
                }

                ReponseAnalyse resultat = response.body();
                if (resultat == null) {
                    callback.onErreur("Le serveur n’a pas renvoyé de résultat.");
                    return;
                }
                Analyse analyse = new Analyse(texte, resultat, System.currentTimeMillis());
                ajouterAuHistorique(analyse);
                callback.onSucces(analyse);
            }

            @Override
            public void onFailure(Call<ReponseAnalyse> call, Throwable cause) {
                callback.onErreur("Impossible de joindre le serveur. Vérifiez votre connexion "
                        + "et que l’API SpamGuard est démarrée.");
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
