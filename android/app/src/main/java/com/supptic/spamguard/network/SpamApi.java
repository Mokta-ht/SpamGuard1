package com.supptic.spamguard.network;

import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.http.GET;

public interface SpamApi {
    @GET("api/modele")
    Call<JsonObject> getInfosModele();
}
