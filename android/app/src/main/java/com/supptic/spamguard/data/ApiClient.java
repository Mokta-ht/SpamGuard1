package com.supptic.spamguard.data;

import com.supptic.spamguard.network.SpamApi;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class ApiClient {
    private static final String BASE_URL = "http://10.0.2.2:8000/";
    private static SpamApi api;

    private ApiClient() {
    }

    public static SpamApi getApi() {
        if (api == null) {
            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
            api = retrofit.create(SpamApi.class);
        }
        return api;
    }
}
