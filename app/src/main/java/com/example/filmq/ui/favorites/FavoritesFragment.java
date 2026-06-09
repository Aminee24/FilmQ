package com.example.filmq.ui.favorites;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.filmq.R;
import com.example.filmq.data.model.Movie;
import com.example.filmq.ui.home.MovieAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class FavoritesFragment extends Fragment {

    RecyclerView recyclerView;
    ArrayList<Movie> list = new ArrayList<>();
    TextView emptyText;

    public FavoritesFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_favorites, container, false);

        recyclerView = view.findViewById(R.id.recyclerFavorites);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        emptyText = view.findViewById(R.id.emptyText);
        loadFavorites();

        return view;
    }

    private void loadFavorites() {

        String userId = FirebaseAuth.getInstance().getUid();
        if (userId == null) return;

        FirebaseFirestore.getInstance()
                .collection("favorites")
                .document(userId)
                .collection("movies")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    list.clear();

                    for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots) {

                        Movie movie = doc.toObject(Movie.class);

                        if(movie != null){
                            list.add(movie);
                        }
                    }

                    if (list.isEmpty()) {
                        emptyText.setVisibility(View.VISIBLE);
                    } else {
                        emptyText.setVisibility(View.GONE);
                    }
                    recyclerView.setAdapter(new MovieAdapter(list));

                });


    }
}