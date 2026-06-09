package com.example.filmq;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.filmq.ui.favorites.FavoritesFragment;
import com.example.filmq.ui.home.HomeFragment;
import com.example.filmq.ui.profile.ProfileFragment;
import com.example.filmq.ui.search.SearchFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNavigation = findViewById(R.id.bottomNavigation);

        loadFragment(new HomeFragment());

        bottomNavigation.setOnItemSelectedListener(item -> {

            Fragment fragment = null;

            if(item.getItemId() == R.id.nav_home){
                fragment = new HomeFragment();
            }
            else if(item.getItemId() == R.id.nav_search){
                fragment = new SearchFragment();
            }
            else if(item.getItemId() == R.id.nav_favorites){
                fragment = new FavoritesFragment();
            }
            else if(item.getItemId() == R.id.nav_profile){
                fragment = new ProfileFragment();
            }

            return loadFragment(fragment);
        });
    }

    private boolean loadFragment(Fragment fragment){

        if(fragment == null){
            return false;
        }

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.frameContainer, fragment)
                .commit();

        return true;
    }
}