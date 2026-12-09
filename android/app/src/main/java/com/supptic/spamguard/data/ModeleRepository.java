package com.supptic.spamguard.data;

import com.supptic.spamguard.model.InfosModele;
import com.supptic.spamguard.network.ApiService;
import com.supptic.spamguard.network.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ModeleRepository {
    public interface ResultatCallback {
        void onSucces(InfosModele infos);

        void onErreur(String message);
    }

    private final ApiService apiService;

    public ModeleRepository() {
        this(RetrofitClient.getApiService());
    }

    ModeleRepository(ApiService apiService) {
        this.apiService = apiService;
    }

    public void chargerInfos(ResultatCallback callback) {
        apiService.obtenirInfosModele().enqueue(new Callback<InfosModele>() {
            @Override
            public void onResponse(Call<InfosModele> call, Response<InfosModele> response) {
                if (!response.isSuccessful()) {
                    callback.onErreur("Le serveur a retourné une erreur (HTTP "
                            + response.code() + ").");
                    return;
                }

                InfosModele infos = response.body();
                if (infos == null) {
                    callback.onErreur("Le serveur n’a pas renvoyé les métriques du modèle.");
                    return;
                }
                callback.onSucces(infos);
            }

            @Override
            public void onFailure(Call<InfosModele> call, Throwable cause) {
                callback.onErreur("Impossible de joindre le serveur. Vérifiez votre connexion "
                        + "et que l’API SpamGuard est démarrée.");
            }
        });
    }
}
