package com.example.teamsync.fragments;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.result.ActivityResultCaller;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.example.teamsync.Helpers;
import com.example.teamsync.R;
import com.example.teamsync.activities.SignupActivity;
import com.example.teamsync.models.Account;
import com.github.dhaval2404.imagepicker.ImagePicker;
import com.google.android.material.button.MaterialButton;

import kotlin.Unit;
import kotlin.jvm.functions.Function1;

public class userAvatarFragment extends Fragment {

    View view;
    ImageView addAvatarImg;
    MaterialButton nextBtn;
    ActivityResultLauncher<Intent> imagePickerLauncher;
    Uri selectedImageUri;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        imagePickerLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null && data.getData() != null) {
                            selectedImageUri = data.getData();
                            Helpers.setProfilePic(getContext(), selectedImageUri, addAvatarImg);
                        }
                    }
                });
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        view = inflater.inflate(R.layout.fragment_user_avatar, container, false);

        Bundle bundle = getArguments();
        Account account = bundle.getParcelable("Account");
        Log.d("Database", account.toString());

        addAvatarImg = view.findViewById(R.id.addAvatarImg);
        nextBtn = view.findViewById(R.id.nextBtn);

        addAvatarImg.setOnClickListener(v -> {
            ImagePicker.with(this).cropSquare().compress(512).maxResultSize(512, 512)
                    .createIntent(intent -> {
                        imagePickerLauncher.launch(intent);
                        Toast.makeText(getContext(), "Set Avatar Image", Toast.LENGTH_SHORT).show();
                        return null;
                    });
        });

        nextBtn.setOnClickListener(v -> {
            if (selectedImageUri != null) {
                Helpers.getCurrentProfilePicStorageRef(account.getUserId()).putFile(selectedImageUri)
                        .addOnCompleteListener(task -> {
                            Toast.makeText(getContext(), "Updated Successfully", Toast.LENGTH_SHORT).show();
                });
            }

            Fragment fragment = new userTypeFragment();
            Bundle args = new Bundle();
            args.putParcelable("Account", account);
            fragment.setArguments(args);
            ((SignupActivity) getActivity()).replaceFragment(fragment, true);
        });

        return view;
    }
}
