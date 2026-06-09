package com.example.filmq.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.filmq.data.model.MovieResponse;
import com.example.filmq.repository.MovieRepository;

public class HomeViewModel extends ViewModel {

    private final MutableLiveData<MovieResponse> movies = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MovieRepository repository = new MovieRepository();

    public LiveData<MovieResponse> getMovies() {
        return movies;
    }

    public LiveData<String> getError() {
        return error;
    }

    public void loadPopularMovies() {
        repository.getPopularMovies(
                "d6c048f7442ec2c432dc61ef86e7b0d9",
                "vote_count.desc",
                10000,
                7.5,
                null, // FIXED: passing null prevents discovery parameter endpoint drops
                new MovieRepository.MovieCallback() {
                    @Override
                    public void onSuccess(MovieResponse response) {
                        movies.setValue(response);
                    }

                    @Override
                    public void onError(String err) {
                        error.setValue(err);
                    }
                }
        );
    }

    public void searchMovies(String query) {
        repository.searchMovies("d6c048f7442ec2c432dc61ef86e7b0d9", query, new MovieRepository.MovieCallback() {
            @Override
            public void onSuccess(MovieResponse response) {
                movies.setValue(response);
            }

            @Override
            public void onError(String err) {
                error.setValue(err);
            }
        });
    }
}