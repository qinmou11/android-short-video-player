package com.example.mediatest.network;
import com.example.mediatest.network.response.PexelsResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Query;
/**
 * PexelsApiService 接口用于定义访问 Pexels API 的方法。
 * 该接口包含一个搜索照片的方法 `searchPhotos`，通过该方法可以向 Pexels API 发送请求，
 * 获取符合搜索条件的照片列表。
 */
public interface PexelsApiService {
    Call<PexelsResponse> searchPhotos(
        @Header("Authorization") String apiKey,
        @Query("query") String query,
        @Query("per_page") int perPage,
        @Query("page") int page
    );
}
