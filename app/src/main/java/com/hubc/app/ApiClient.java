package com.hubc.app;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    // Use localhost:5000. When testing on a physical phone via USB, run: adb reverse tcp:5000 tcp:5000
    private static final String BASE_URL = "http://localhost:5000/api/v1/";
    private static ApiService apiService;

    public static synchronized ApiService getApiService() {
        if (apiService == null) {
            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
            apiService = retrofit.create(ApiService.class);
        }
        return apiService;
    }
}