package com.example.cytunes;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Multipart;
import retrofit2.http.Part;
import retrofit2.http.POST;

public interface ApiService {
    @Multipart
    @POST("/songs")
    Call<ResponseBody> uploadSong(
            @Part MultipartBody.Part file,
            @Part("title") RequestBody title,
            @Part("artistId") RequestBody artistId,
            @Part("genre") RequestBody genre,
            @Part("uploadDate") RequestBody uploadDate,
            @Part("albumId") RequestBody albumId
    );
}
