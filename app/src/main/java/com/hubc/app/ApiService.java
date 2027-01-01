package com.hubc.app;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // Auth models
    class LoginRequest {
        public String identifier;
        public String password;
        public LoginRequest(String identifier, String password) {
            this.identifier = identifier;
            this.password = password;
        }
    }

    class LoginResponse {
        public String message;
        public String token;
        public User user;

        public static class User {
            public String name;
            public String phone;
            public String role;
        }
    }

    class RegisterRequest {
        public String fullName;
        public String phone;
        public String email;
        public String password;

        public RegisterRequest(String fullName, String phone, String email, String password) {
            this.fullName = fullName;
            this.phone = phone;
            this.email = email;
            this.password = password;
        }
    }

    class CreateRentalRequest {
        public String title;
        public String author;
        public String category;
        public int weeks;
        public int pricePerWeek;

        public CreateRentalRequest(String title, String author, String category, int weeks, int pricePerWeek) {
            this.title = title;
            this.author = author;
            this.category = category;
            this.weeks = weeks;
            this.pricePerWeek = pricePerWeek;
        }
    }

    // Endpoints
    @POST("auth/login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @POST("auth/register")
    Call<LoginResponse> register(@Body RegisterRequest request);

    @GET("books")
    Call<List<Book>> getBooks(@Query("category") String category, @Query("q") String query);

    @GET("books/{id}")
    Call<Book> getBookById(@Path("id") int id);

    @GET("rentals")
    Call<List<Rental>> getRentals();

    @POST("rentals")
    Call<Void> createRental(@Body CreateRentalRequest request);
}