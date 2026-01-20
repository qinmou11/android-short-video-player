package com.example.mediatest.network;

import com.example.mediatest.network.response.PexelsResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Query;

public interface PexelsApiService {

    Call<PexelsResponse> searchPhotos(
            @Header("Authorization") String apiKey,
            @Query("query") String query,
            @Query("per_page") int perPage,
            @Query("page") int page
    );
}
