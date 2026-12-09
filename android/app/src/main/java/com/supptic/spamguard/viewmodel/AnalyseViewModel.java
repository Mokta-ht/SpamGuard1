package com.supptic.spamguard.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.gson.JsonObject;
import com.supptic.spamguard.data.ApiClient;
import com.supptic.spamguard.data.Resultat;
import com.supptic.spamguard.model.InfosModele;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AnalyseViewModel extends ViewModel {
    private final MutableLiveData<Resultat<InfosModele>> infos =
            new MutableLiveData<>();

    public LiveData<Resultat<InfosModele>> getInfos() {
        return infos;
    }

    public void chargerInfos() {
        if (infos.getValue() != null
                && infos.getValue().etat == Resultat.Etat.CHARGEMENT) {
            return;
        }
        infos.setValue(Resultat.chargement());
        ApiClient.getApi().getInfosModele().enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (response.isSuccessful() && response.body() != null) {
                    infos.postValue(Resultat.succes(
                            InfosModele.fromJson(response.body())));
                } else {
                    infos.postValue(Resultat.erreur(
                            "Impossible de récupérer les informations du modèle."));
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable erreur) {
                String message = "Serveur injoignable.";
                if (erreur instanceof IOException) {
                    message = "Serveur injoignable. Vérifiez qu'uvicorn est lancé.";
                }
                infos.postValue(Resultat.erreur(message));
            }
        });
    }
}
