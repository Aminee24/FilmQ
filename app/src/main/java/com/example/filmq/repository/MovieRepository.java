package com.example.filmq.repository;

import com.example.filmq.data.api.RetrofitClient;
import com.example.filmq.data.api.TMDBApi;
import com.example.filmq.data.model.MovieResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MovieRepository {

    private final TMDBApi api;

    public MovieRepository() {
        api = RetrofitClient.getClient().create(TMDBApi.class);
    }

    // UPDATED: Now accepts full query arguments matching the revised TMDBApi configuration
    public void getPopularMovies(String apiKey, String sortBy, int voteCountGte, double voteAvgGte, String appendToResponse, MovieCallback callback) {

        api.getPopularMovies(apiKey, sortBy, voteCountGte, voteAvgGte, appendToResponse)
                .enqueue(new Callback<MovieResponse>() {
                    @Override
                    public void onResponse(Call<MovieResponse> call, Response<MovieResponse> response) {
                        if (response.body() != null) {
                            callback.onSuccess(response.body());
                        } else {
                            callback.onError("Empty response");
                        }
                    }

                    @Override
                    public void onFailure(Call<MovieResponse> call, Throwable t) {
                        callback.onError(t.getMessage());
                    }
                });
    }

    public void searchMovies(String apiKey, String query, MovieCallback callback) {

        api.searchMovies(apiKey, query)
                .enqueue(new Callback<MovieResponse>() {
                    @Override
                    public void onResponse(Call<MovieResponse> call, Response<MovieResponse> response) {
                        if (response.body() != null) {
                            callback.onSuccess(response.body());
                        } else {
                            callback.onError("Empty response");
                        }
                    }

                    @Override
                    public void onFailure(Call<MovieResponse> call, Throwable t) {
                        callback.onError(t.getMessage());
                    }
                });
    }

    public interface MovieCallback {
        void onSuccess(MovieResponse response);
        void onError(String error);
    }
}