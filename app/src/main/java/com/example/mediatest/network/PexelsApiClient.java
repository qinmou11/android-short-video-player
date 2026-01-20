package com.example.mediatest.network;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class PexelsApiClient {

    private static final String BASE_URL = "https://api.pexels.com/v1";
    private static Retrofit retrofit = null;

    public static Retrofit getClient() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    public static PexelsApiService getPexelsApi() {
        return getClient().create(PexelsApiService.class);
    }
}
