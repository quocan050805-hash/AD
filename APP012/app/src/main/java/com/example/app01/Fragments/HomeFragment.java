package com.example.app01.Fragments;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import com.example.app01.R;

public class HomeFragment extends Fragment {

    private TextView tvHelloUser;
    private CardView cardAiChat, cardCategory, cardSettings;

    public HomeFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Ánh xạ view
        tvHelloUser = view.findViewById(R.id.tvHelloUser);
        cardAiChat = view.findViewById(R.id.cardAiChat);
        cardCategory = view.findViewById(R.id.cardCategory);
        cardSettings = view.findViewById(R.id.cardSettings);

        // Hiển thị user (tạm thời)
        tvHelloUser.setText("Hello 👋");

        // AI Chat
        if (cardAiChat != null) {
            cardAiChat.setOnClickListener(v -> navigateTo(new QuestionFragment()));
        }

        // Category
        if (cardCategory != null) {
            cardCategory.setOnClickListener(v -> navigateTo(new CategoryFragment()));
        }

        // Settings
        if (cardSettings != null) {
            cardSettings.setOnClickListener(v -> navigateTo(new SettingsFragment()));
        }

        return view;
    }

    private void navigateTo(Fragment fragment) {

        if (fragment == null || getActivity() == null) return;

        FragmentTransaction transaction = getParentFragmentManager().beginTransaction();

        // Animation mượt hơn
        transaction.setCustomAnimations(
                android.R.anim.fade_in,
                android.R.anim.fade_out,
                android.R.anim.fade_in,
                android.R.anim.fade_out
        );

        transaction.replace(R.id.frame_layout, fragment);
        transaction.addToBackStack(null);
        transaction.commit();
    }
}