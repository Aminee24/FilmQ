package com.example.filmq.ui.search;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.filmq.R;
import com.example.filmq.ui.home.MovieAdapter;
import com.example.filmq.viewmodel.HomeViewModel;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class SearchFragment extends Fragment {

    TextInputLayout searchLayout;
    TextInputEditText searchInput;
    RecyclerView recyclerView;
    HomeViewModel viewModel;

    public SearchFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_search, container, false);

        // UI init avec les nouveaux composants Material Design
        searchLayout = view.findViewById(R.id.searchLayout);
        searchInput = view.findViewById(R.id.searchInput);
        recyclerView = view.findViewById(R.id.searchRecycler);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // ViewModel init
        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);

        // Observer (IMPORTANT)
        viewModel.getMovies().observe(getViewLifecycleOwner(), response -> {
            if (response != null && response.getResults() != null) {
                MovieAdapter adapter = new MovieAdapter(response.getResults());
                recyclerView.setAdapter(adapter);
            }
        });

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
            }
        });

        // 1. Déclenchement de la recherche lors du clic sur l'icône loupe à droite
        searchLayout.setEndIconOnClickListener(v -> performSearch());

        // 2. Déclenchement de la recherche lors de l'appui sur la touche Loupe du clavier virtuel
        searchInput.setOnEditorActionListener((v, actionId, event) -> {
            performSearch();
            return true;
        });

        return view;
    }

    // Méthode centralisée pour exécuter la recherche proprement
    private void performSearch() {
        String query = searchInput.getText().toString().trim();

        if (query.isEmpty()) {
            Toast.makeText(getContext(), "Please type something...", Toast.LENGTH_SHORT).show();
        } else {
            viewModel.searchMovies(query);
        }
    }
}