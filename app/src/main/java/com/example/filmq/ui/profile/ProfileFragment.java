package com.example.filmq.ui.profile;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.filmq.R;
import com.example.filmq.ui.auth.LoginActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.squareup.picasso.Picasso;

import java.util.Locale;

public class ProfileFragment extends Fragment {

    private TextView userEmailText, userNameInitial, profileTitle;
    private ImageView profileImage;
    private ActivityResultLauncher<Intent> galleryLauncher;
    private SharedPreferences sharedPreferences;

    public ProfileFragment() {}

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getActivity() != null) {
            sharedPreferences = getActivity().getSharedPreferences("FilmQ_Prefs", Context.MODE_PRIVATE);
        }

        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri selectedImageUri = result.getData().getData();
                        if (selectedImageUri != null) {
                            saveProfilePictureLocally(selectedImageUri);
                        }
                    }
                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        MaterialButton logoutBtn = view.findViewById(R.id.logoutBtn);
        userEmailText = view.findViewById(R.id.userEmail);
        userNameInitial = view.findViewById(R.id.userNameInitial);
        profileTitle = view.findViewById(R.id.profileTitle);
        profileImage = view.findViewById(R.id.profileImage);
        MaterialCardView avatarCard = view.findViewById(R.id.avatarCard);

        updateUI();

        avatarCard.setOnClickListener(v -> showEditOptionsDialog());

        logoutBtn.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            startActivity(intent);
            if (getActivity() != null) {
                getActivity().finish();
            }
        });

        return view;
    }

    private void updateUI() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            userEmailText.setText(user.getEmail());

            // 1. Core Profile Name logic string mappings
            if (!TextUtils.isEmpty(user.getDisplayName())) {
                profileTitle.setText(user.getDisplayName());
                userNameInitial.setText(user.getDisplayName().substring(0, 1).toUpperCase(Locale.ROOT));
            } else {
                profileTitle.setText("Account");
                if (user.getEmail() != null && !user.getEmail().isEmpty()) {
                    userNameInitial.setText(user.getEmail().substring(0, 1).toUpperCase(Locale.ROOT));
                }
            }

            // 2. Local Image Profile system parser
            if (sharedPreferences != null) {
                String localUriString = sharedPreferences.getString("local_profile_uri", null);

                if (localUriString != null) {
                    profileImage.setVisibility(View.VISIBLE);
                    userNameInitial.setVisibility(View.GONE);

                    Picasso.get()
                            .load(Uri.parse(localUriString))
                            .placeholder(R.color.accent)
                            .error(R.color.accent)
                            .into(profileImage);
                    return; // Skip fallback layout displays if image works fine
                }
            }

            // Fallback default state configuration
            profileImage.setVisibility(View.GONE);
            userNameInitial.setVisibility(View.VISIBLE);
        }
    }

    private void showEditOptionsDialog() {
        String[] options = {"Change Profile Name", "Change Profile Picture"};

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Edit Profile");
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                showEditNameDialog();
            } else if (which == 1) {
                openGallery();
            }
        });
        builder.show();
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        galleryLauncher.launch(intent);
    }

    private void saveProfilePictureLocally(Uri fileUri) {
        if (sharedPreferences != null && fileUri != null) {
            // Persist file reference inside local app workspace
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString("local_profile_uri", fileUri.toString());
            editor.apply();

            Toast.makeText(getContext(), "Profile picture updated!", Toast.LENGTH_SHORT).show();
            updateUI(); // Redraw view objects instantaneously
        } else {
            Toast.makeText(getContext(), "Failed to save picture.", Toast.LENGTH_SHORT).show();
        }
    }

    private void showEditNameDialog() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Edit Profile Name");

        final EditText input = new EditText(requireContext());
        input.setHint("Enter your name");
        if (!TextUtils.isEmpty(user.getDisplayName())) {
            input.setText(user.getDisplayName());
        }

        FrameLayout container = new FrameLayout(requireContext());
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        int margin = getResources().getDimensionPixelSize(com.google.android.material.R.dimen.abc_dialog_padding_material);
        params.leftMargin = margin;
        params.rightMargin = margin;
        input.setLayoutParams(params);
        container.addView(input);
        builder.setView(container);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String newName = input.getText().toString().trim();
            if (!TextUtils.isEmpty(newName)) {
                UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                        .setDisplayName(newName)
                        .build();

                user.updateProfile(profileUpdates)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                Toast.makeText(getContext(), "Profile updated!", Toast.LENGTH_SHORT).show();
                                updateUI();
                            } else {
                                Toast.makeText(getContext(), "Failed to update profile", Toast.LENGTH_SHORT).show();
                            }
                        });
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }
}