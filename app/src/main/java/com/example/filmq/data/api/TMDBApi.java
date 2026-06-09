package com.example.filmq.data.api;

import com.example.filmq.data.model.Movie;
import com.example.filmq.data.model.MovieResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface TMDBApi {

    // Dynamic curated discover filter for well-known premium blockbusters
    @GET("discover/movie")
    Call<MovieResponse> getPopularMovies(
            @Query("api_key") String apiKey,
            @Query("sort_by") String sortBy,
            @Query("vote_count.gte") int voteCountGte,
            @Query("vote_average.gte") double voteAvgGte,
            @Query("append_to_response") String appendToResponse
    );

    @GET("search/movie")
    Call<MovieResponse> searchMovies(
            @Query("api_key") String apiKey,
            @Query("query") String query
    );

    @GET("movie/{movie_id}")
    Call<Movie> getMovieDetails(
            @Path("movie_id") int movieId,
            @Query("api_key") String apiKey,
            @Query("append_to_response") String appendToResponse
    );
}