package com.example.sportzonetunisia.ui;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.AnimationSet;
import android.view.animation.ScaleAnimation;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.sportzonetunisia.R;
import com.example.sportzonetunisia.utils.Constants;
import com.google.firebase.auth.FirebaseAuth;

public class SplashFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_splash, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageView ivLogo = view.findViewById(R.id.iv_logo);
        TextView tvAppName = view.findViewById(R.id.tv_app_name);
        TextView tvTagline = view.findViewById(R.id.tv_tagline);

        // Animate logo: scale up + fade in
        AnimationSet logoAnim = new AnimationSet(true);
        ScaleAnimation scaleUp = new ScaleAnimation(
                0.5f, 1.0f, 0.5f, 1.0f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f);
        scaleUp.setDuration(800);
        AlphaAnimation fadeIn = new AlphaAnimation(0f, 1f);
        fadeIn.setDuration(800);
        logoAnim.addAnimation(scaleUp);
        logoAnim.addAnimation(fadeIn);
        ivLogo.startAnimation(logoAnim);

        // Animate text: fade in with delay
        AlphaAnimation textFade = new AlphaAnimation(0f, 1f);
        textFade.setDuration(600);
        textFade.setStartOffset(500);
        tvAppName.startAnimation(textFade);

        AlphaAnimation taglineFade = new AlphaAnimation(0f, 1f);
        taglineFade.setDuration(600);
        taglineFade.setStartOffset(800);
        tvTagline.startAnimation(taglineFade);

        // After splash delay, check auth state
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (isAdded()) {
                FirebaseAuth auth = FirebaseAuth.getInstance();
                if (auth.getCurrentUser() != null) {
                    // User is already signed in -> go to Home
                    Navigation.findNavController(view)
                            .navigate(R.id.action_splash_to_home);
                } else {
                    // Not signed in -> go to Login
                    Navigation.findNavController(view)
                            .navigate(R.id.action_splash_to_login);
                }
            }
        }, Constants.SPLASH_DELAY_MS);
    }
}
