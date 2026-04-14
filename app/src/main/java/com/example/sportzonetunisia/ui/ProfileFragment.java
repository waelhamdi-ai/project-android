package com.example.sportzonetunisia.ui;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.bumptech.glide.Glide;
import com.example.sportzonetunisia.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ProfileFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Navigation.findNavController(view).navigate(R.id.loginFragment);
            return;
        }

        ImageView ivAvatar = view.findViewById(R.id.iv_profile_avatar);
        TextView tvName = view.findViewById(R.id.tv_profile_name);
        TextView tvEmail = view.findViewById(R.id.tv_profile_email);
        Chip chipProvider = view.findViewById(R.id.chip_provider);
        TextView tvMemberSince = view.findViewById(R.id.tv_member_since);
        MaterialButton btnLogout = view.findViewById(R.id.btn_logout);

        // Set user info
        String displayName = user.getDisplayName();
        tvName.setText(displayName != null && !displayName.isEmpty()
                ? displayName : getString(R.string.profile_user));
        tvEmail.setText(user.getEmail());

        // Load profile photo
        Uri photoUrl = user.getPhotoUrl();
        if (photoUrl != null) {
            Glide.with(this)
                    .load(photoUrl)
                    .circleCrop()
                    .placeholder(R.drawable.ic_profile_placeholder)
                    .into(ivAvatar);
        }

        // Provider info
        boolean isGoogleUser = false;
        if (user.getProviderData().size() > 1) {
            String providerId = user.getProviderData().get(1).getProviderId();
            if ("google.com".equals(providerId)) {
                isGoogleUser = true;
            }
        }
        chipProvider.setText(isGoogleUser
                ? getString(R.string.profile_google_account)
                : getString(R.string.profile_email_account));

        // Member since
        if (user.getMetadata() != null) {
            long creationTime = user.getMetadata().getCreationTimestamp();
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE);
            tvMemberSince.setText(sdf.format(new Date(creationTime)));
        }

        // Logout
        btnLogout.setOnClickListener(v -> showLogoutDialog());
    }

    private void showLogoutDialog() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.auth_logout)
                .setMessage(R.string.profile_logout_confirm)
                .setPositiveButton(R.string.yes, (dialog, which) -> {
                    FirebaseAuth.getInstance().signOut();
                    Navigation.findNavController(requireView())
                            .navigate(R.id.action_profile_to_login);
                })
                .setNegativeButton(R.string.no, null)
                .show();
    }
}
