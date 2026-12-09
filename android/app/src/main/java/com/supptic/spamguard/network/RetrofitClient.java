package com.supptic.spamguard.network;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class RetrofitClient {
    private static final String BASE_URL = "https://spamguard.sikapal.org/";
    private static final ApiService API_SERVICE = new Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService.class);

    private RetrofitClient() {
    }

    public static ApiService getApiService() {
        return API_SERVICE;
    }
}
