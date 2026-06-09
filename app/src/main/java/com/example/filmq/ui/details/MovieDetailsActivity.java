package com.example.filmq.ui.details;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.filmq.R;
import com.example.filmq.data.api.TMDBApi;
import com.example.filmq.data.model.Movie;
import com.google.android.material.button.MaterialButton;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView;
import com.squareup.picasso.Picasso;

import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MovieDetailsActivity extends AppCompatActivity {

    private static final String API_KEY = "YOUR_API_KEY";
    private static final String TAG = "MovieDetailsActivity";

    private ImageView poster;
    private TextView title, overview, rating, releaseDate;
    private MaterialButton watchTrailerBtn;
    private YouTubePlayerView youtubePlayerView;

    private YouTubePlayer youTubePlayer;
    private boolean isPlayerReady = false;

    private String videoId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_details);

        poster = findViewById(R.id.detailPoster);
        title = findViewById(R.id.detailTitle);
        overview = findViewById(R.id.detailOverview);
        rating = findViewById(R.id.detailRating);
        releaseDate = findViewById(R.id.detailReleaseDate);
        watchTrailerBtn = findViewById(R.id.watchTrailerBtn);
        youtubePlayerView = findViewById(R.id.youtubePlayerView);

        getLifecycle().addObserver(youtubePlayerView);

        Movie movie = (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU)
                ? getIntent().getSerializableExtra("movie", Movie.class)
                : (Movie) getIntent().getSerializableExtra("movie");

        if (movie == null) {
            finish();
            return;
        }

        title.setText(movie.getTitle());
        overview.setText(movie.getOverview());
        rating.setText(String.format(Locale.US, "⭐ %.1f", movie.getVoteAverage()));
        releaseDate.setText("Release: " + movie.getReleaseDate());

        Picasso.get()
                .load("https://image.tmdb.org/t/p/w500" + movie.getPosterPath())
                .into(poster);

        videoId = movie.getTrailerKey();
        if (videoId == null || videoId.isEmpty()) {
            fetchFullMovieDetails(movie.getId());
        }

        setupYouTubePlayer();

        watchTrailerBtn.setOnClickListener(v -> playTrailer());
    }

    // -----------------------------
    // 🎬 YOUTUBE INIT (ONLY ONCE)
    // -----------------------------
    private void setupYouTubePlayer() {

        IFramePlayerOptions options = new IFramePlayerOptions.Builder()
                .controls(1)
                .build();

        youtubePlayerView.initialize(new AbstractYouTubePlayerListener() {

            @Override
            public void onReady(@NonNull YouTubePlayer player) {
                youTubePlayer = player;
                isPlayerReady = true;
                Log.d(TAG, "YouTube READY");
            }

        }, options);
    }

    // -----------------------------
    // ▶️ PLAY TRAILER (SAFE)
    // -----------------------------
    private void playTrailer() {

        if (videoId == null || videoId.isEmpty()) {
            Toast.makeText(this, "Trailer not available", Toast.LENGTH_SHORT).show();
            return;
        }

        youtubePlayerView.setVisibility(View.VISIBLE);
        watchTrailerBtn.setVisibility(View.GONE);

        if (isPlayerReady && youTubePlayer != null) {
            youTubePlayer.cueVideo(videoId, 0f); // safer than loadVideo
        } else {
            Toast.makeText(this, "Player still loading...", Toast.LENGTH_SHORT).show();
        }
    }

    // -----------------------------
    // 🌐 TMDB FETCH TRAILER
    // -----------------------------
    private void fetchFullMovieDetails(int movieId) {

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://api.themoviedb.org/3/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        TMDBApi api = retrofit.create(TMDBApi.class);

        api.getMovieDetails(movieId, API_KEY, "videos")
                .enqueue(new Callback<Movie>() {

                    @Override
                    public void onResponse(@NonNull Call<Movie> call, @NonNull Response<Movie> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            videoId = response.body().getTrailerKey();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<Movie> call, @NonNull Throwable t) {
                        Log.e(TAG, "API Error: " + t.getMessage());
                    }
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        youtubePlayerView.release();
    }
}