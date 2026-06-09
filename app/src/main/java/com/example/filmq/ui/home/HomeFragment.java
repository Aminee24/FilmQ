package com.example.filmq.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.filmq.R;
import com.example.filmq.data.FavoriteManager;
import com.example.filmq.viewmodel.HomeViewModel;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;

public class HomeFragment extends Fragment {

    RecyclerView recyclerView;
    HomeViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_home, container, false);

        recyclerView = view.findViewById(R.id.recyclerMovies);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // 🔥 LOAD FAVORITES ONCE HERE (NOT IN ADAPTER)
        String userId = FirebaseAuth.getInstance().getUid();
        FavoriteManager.getInstance().load(userId);

        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);

        recyclerView.setAdapter(new MovieAdapter(new ArrayList<>()));

        viewModel.getMovies().observe(getViewLifecycleOwner(), response -> {

            MovieAdapter adapter =
                    new MovieAdapter(response.getResults());

            recyclerView.setAdapter(adapter);
            recyclerView.setHasFixedSize(true);
        });

        viewModel.loadPopularMovies();

        FavoriteManager.getInstance().setOnChangedListener(() -> {
            recyclerView.getAdapter().notifyDataSetChanged();
        });
        return view;
    }


}