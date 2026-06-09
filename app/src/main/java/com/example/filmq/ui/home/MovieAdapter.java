package com.example.filmq.ui.home;

import android.app.Activity;
import android.app.ActivityOptions;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.util.Pair;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.filmq.R;
import com.example.filmq.data.FavoriteManager;
import com.example.filmq.data.api.RetrofitClient;
import com.example.filmq.data.api.TMDBApi;
import com.example.filmq.data.model.Movie;
import com.example.filmq.ui.details.MovieDetailsActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.squareup.picasso.Picasso;

import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.MovieViewHolder> {

    private final List<Movie> movies;
    private final TMDBApi tmdbApi; // Added to fetch trailer details dynamically on-click

    public MovieAdapter(List<Movie> movies) {
        this.movies = movies;
        this.tmdbApi = RetrofitClient.getClient().create(TMDBApi.class);
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_movie, parent, false);
        return new MovieViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        Context context = holder.itemView.getContext();

        // Entry Animations
        holder.itemView.setAlpha(0f);
        holder.itemView.setTranslationY(40f);
        holder.itemView.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(250)
                .setStartDelay(position * 30L)
                .start();

        Movie movie = movies.get(position);
        String movieId = String.valueOf(movie.getId());

        holder.title.setText(movie.getTitle());

        // Rating Text Setup
        if (movie.getVoteAverage() != 0) {
            holder.rating.setText(String.format(Locale.US, "⭐ %.1f", movie.getVoteAverage()));
        } else {
            holder.rating.setText("⭐ N/A");
        }

        // Description Parsing
        String overview = movie.getOverview();
        if (overview != null && overview.length() > 90) {
            overview = overview.substring(0, 90) + "...";
        }
        holder.overview.setText(overview != null ? overview : "No description available");

        // Image Handling
        holder.poster.setAlpha(0f);
        Picasso.get()
                .load("https://image.tmdb.org/t/p/w500" + movie.getPosterPath())
                .into(holder.poster, new com.squareup.picasso.Callback() {
                    @Override
                    public void onSuccess() {
                        holder.poster.animate().alpha(1f).setDuration(300).start();
                    }

                    @Override
                    public void onError(Exception e) {}
                });

        // Favorite Logic Implementation
        FavoriteManager manager = FavoriteManager.getInstance();
        boolean isFav = manager.isFavorite(movieId);
        holder.favBtn.setText(isFav ? "❤️" : "♡");

        // Scene Transition Navigation (FIXED: Fetches trailer key directly prior to intent launch)
        holder.itemView.setOnClickListener(v -> {
            if (context instanceof Activity) {
                holder.itemView.setEnabled(false); // Temporarily disable click to avoid multi-taps

                // Fetch full single movie details with videos appended
                tmdbApi.getMovieDetails(movie.getId(), "d6c048f7442ec2c432dc61ef86e7b0d9", "videos")
                        .enqueue(new Callback<Movie>() {
                            @Override
                            public void onResponse(@NonNull Call<Movie> call, @NonNull Response<Movie> response) {
                                holder.itemView.setEnabled(true);
                                Movie completeMovie = movie; // Fallback to current if request fails

                                if (response.isSuccessful() && response.body() != null) {
                                    completeMovie = response.body(); // This one has the video array inside!
                                }

                                // Trigger transition animations
                                Pair<View, String> pair = Pair.create(holder.poster, "moviePoster");
                                ActivityOptions options = ActivityOptions.makeSceneTransitionAnimation((Activity) context, pair);

                                Intent intent = new Intent(context, MovieDetailsActivity.class);
                                intent.putExtra("movie", completeMovie);
                                context.startActivity(intent, options.toBundle());
                            }

                            @Override
                            public void onFailure(@NonNull Call<Movie> call, @NonNull Throwable t) {
                                holder.itemView.setEnabled(true);
                                // Offline or network failure backup
                                Pair<View, String> pair = Pair.create(holder.poster, "moviePoster");
                                ActivityOptions options = ActivityOptions.makeSceneTransitionAnimation((Activity) context, pair);

                                Intent intent = new Intent(context, MovieDetailsActivity.class);
                                intent.putExtra("movie", movie);
                                context.startActivity(intent, options.toBundle());
                            }
                        });
            }
        });

        // Interactive Toggle Listener
        holder.favBtn.setOnClickListener(v -> {
            String userId = FirebaseAuth.getInstance().getUid();
            if (userId == null) return;

            if (manager.isFavorite(movieId)) {
                manager.remove(movieId, userId);
                holder.favBtn.setText("♡");
            } else {
                manager.add(movieId, movie, userId);
                holder.favBtn.setText("❤️");
            }

            holder.favBtn.animate()
                    .scaleX(1.5f).scaleY(1.5f).rotation(12f)
                    .setDuration(120)
                    .withEndAction(() -> holder.favBtn.animate()
                            .scaleX(1f).scaleY(1f).rotation(0f)
                            .setDuration(120));
        });

        // Dynamic Text Colors Based on Scale
        double ratingVal = movie.getVoteAverage();
        if (ratingVal >= 7) {
            holder.rating.setTextColor(Color.parseColor("#00FFB2"));
        } else if (ratingVal >= 5) {
            holder.rating.setTextColor(Color.parseColor("#FFD166"));
        } else {
            holder.rating.setTextColor(Color.parseColor("#FF4D4D"));
        }
    }

    @Override
    public int getItemCount() {
        return movies.size();
    }

    static class MovieViewHolder extends RecyclerView.ViewHolder {
        final ImageView poster;
        final TextView title, rating, overview, favBtn;

        public MovieViewHolder(@NonNull View itemView) {
            super(itemView);
            poster = itemView.findViewById(R.id.moviePoster);
            title = itemView.findViewById(R.id.movieTitle);
            rating = itemView.findViewById(R.id.movieRating);
            overview = itemView.findViewById(R.id.movieOverview);
            favBtn = itemView.findViewById(R.id.favBtn);
        }
    }
}