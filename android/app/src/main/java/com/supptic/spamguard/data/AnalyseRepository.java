package com.supptic.spamguard.data;

import com.supptic.spamguard.model.Analyse;
import com.supptic.spamguard.model.ReponseAnalyse;
import com.supptic.spamguard.model.RequeteAnalyse;
import com.supptic.spamguard.network.ApiService;
import com.supptic.spamguard.network.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AnalyseRepository {
    public interface ResultatCallback {
        void onSucces(Analyse analyse);

        void onErreur(String message);
    }

    private final ApiService apiService;

    public AnalyseRepository() {
        this(RetrofitClient.getApiService());
    }

    AnalyseRepository(ApiService apiService) {
        this.apiService = apiService;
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
                callback.onSucces(new Analyse(texte, resultat));
            }

            @Override
            public void onFailure(Call<ReponseAnalyse> call, Throwable cause) {
                callback.onErreur("Impossible de joindre le serveur. Vérifiez votre connexion "
                        + "et que l’API SpamGuard est démarrée.");
            }
        });
    }
}
