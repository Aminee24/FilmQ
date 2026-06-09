package com.example.filmq.data;

import com.example.filmq.data.model.Movie;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashSet;
import java.util.Set;

public class FavoriteManager {

    private static FavoriteManager instance;

    private final Set<String> favoriteCache = new HashSet<>();

    private Runnable onChangedListener;

    private FavoriteManager() {}

    public static FavoriteManager getInstance() {
        if (instance == null) {
            instance = new FavoriteManager();
        }
        return instance;
    }

    public void setOnChangedListener(Runnable listener) {
        this.onChangedListener = listener;
    }

    // 🔥 LOAD ONCE ONLY
    public void load(String userId) {

        if (userId == null) return;

        FirebaseFirestore.getInstance()
                .collection("favorites")
                .document(userId)
                .collection("movies")
                .get()
                .addOnSuccessListener(snapshot -> {

                    favoriteCache.clear();

                    for (DocumentSnapshot doc : snapshot) {
                        favoriteCache.add(doc.getId());
                    }

                    if (onChangedListener != null) {
                        onChangedListener.run();
                    }
                });
    }

    public boolean isFavorite(String movieId) {
        return favoriteCache.contains(movieId);
    }

    public void add(String movieId, Movie movie, String userId) {

        FirebaseFirestore.getInstance()
                .collection("favorites")
                .document(userId)
                .collection("movies")
                .document(movieId)
                .set(movie);

        favoriteCache.add(movieId);

        if (onChangedListener != null) {
            onChangedListener.run();
        }
    }

    public void remove(String movieId, String userId) {

        FirebaseFirestore.getInstance()
                .collection("favorites")
                .document(userId)
                .collection("movies")
                .document(movieId)
                .delete();

        favoriteCache.remove(movieId);

        if (onChangedListener != null) {
            onChangedListener.run();
        }
    }
}