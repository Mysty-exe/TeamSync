package com.example.teamsync.fragments;

import android.app.ActivityOptions;
import android.content.Intent;
import android.media.metrics.PlaybackErrorEvent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.Toast;

import com.example.teamsync.Database;
import com.example.teamsync.R;
import com.example.teamsync.activities.LoginActivity;
import com.example.teamsync.activities.MainActivity;
import com.example.teamsync.models.Account;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;

public class userTypeFragment extends Fragment {
    View view;
    RelativeLayout coachCardLayout, playerCardLayout, parentCardLayout;
    MaterialCardView coachCard, playerCard, parentCard;
    MaterialButton createAccBtn;
    String type = "";

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        view = inflater.inflate(R.layout.fragment_user_type, container, false);

        // Gets account argument from previous fragment
        Bundle bundle = getArguments();
        assert bundle != null;
        Account account = bundle.getParcelable("Account");

        // Sets view objects based on their ids
        coachCardLayout = view.findViewById(R.id.coachCardLayout);
        playerCardLayout = view.findViewById(R.id.playerCardLayout);
        parentCardLayout = view.findViewById(R.id.parentCardLayout);
        coachCard = view.findViewById(R.id.coachCard);
        playerCard = view.findViewById(R.id.playerCard);
        parentCard = view.findViewById(R.id.parentCard);
        createAccBtn = view.findViewById(R.id.createAccBtn);

        // Card listeners checking if a card has been clicked
        coachCard.setOnClickListener(v -> {
            coachCard.setChecked(true);
            type = "Coach";
            coachCardLayout.setBackgroundResource(R.drawable.gradient_checked);
            uncheckOtherCards(coachCard);
        });

        playerCard.setOnClickListener(v -> {
            playerCard.setChecked(true);
            type = "Player";
            playerCardLayout.setBackgroundResource(R.drawable.gradient_checked);
            uncheckOtherCards(playerCard);
        });
        parentCard.setOnClickListener(v -> {
            parentCard.setChecked(true);
            type = "Parent";
            parentCardLayout.setBackgroundResource(R.drawable.gradient_checked);
            uncheckOtherCards(parentCard);
        });

        // Create Account button listener
        createAccBtn.setOnClickListener(v -> createAccountListener(account));
        return view;
    }

    private void createAccountListener(Account account) {
        if (type.isEmpty()) { // Makes sure an account type has been chosen
            Toast.makeText(getContext(), "Choose an Account Type", Toast.LENGTH_SHORT).show();
            return;
        }

        // Sets type of account and gets document from account object
        account.setType(type);
        Document updatedDoc = Database.getDocumentFromAccount(account);

        // Filters accounts based on their emails
        Document queryFilter = new Document().append("email", account.getEmail());
        Database.accountCollection.updateOne(queryFilter, updatedDoc).getAsync(result1 -> { // Updates account document in the account collection
            if (result1.isSuccess()) {
                Log.i("Database", "Updated the account document with the type.");
            } else {
                Log.e("Database", "Error updating the account document's type, " + result1.getError().toString());
            }
        });

        // Switches Activity from this fragment to Login Activity
        Intent i = new Intent(getActivity(), LoginActivity.class);
        Bundle bundle = ActivityOptions.makeSceneTransitionAnimation(getActivity()).toBundle();
        startActivity(i, bundle);
    }

    /*
        Unchecks other cards based on the card that has been checked

        Args:
            cardView (MaterialCardView Object)
        Returns:
            (void)
    */

    private void uncheckOtherCards(MaterialCardView cardView) {
        if (cardView == coachCard) {
            playerCard.setChecked(false);
            playerCardLayout.setBackgroundResource(R.drawable.gradient);
            parentCard.setChecked(false);
            parentCardLayout.setBackgroundResource(R.drawable.gradient);
        } else if (cardView == playerCard) {
            coachCard.setChecked(false);
            coachCardLayout.setBackgroundResource(R.drawable.gradient);
            parentCard.setChecked(false);
            parentCardLayout.setBackgroundResource(R.drawable.gradient);
        } else if (cardView == parentCard) {
            coachCard.setChecked(false);
            coachCardLayout.setBackgroundResource(R.drawable.gradient);
            playerCard.setChecked(false);
            playerCardLayout.setBackgroundResource(R.drawable.gradient);
        }
    }
}
