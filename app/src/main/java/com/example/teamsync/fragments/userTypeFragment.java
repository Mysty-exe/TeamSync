package com.example.teamsync.fragments;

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
    String type;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        view = inflater.inflate(R.layout.fragment_user_type, container, false);

        Bundle bundle = getArguments();
        Account account = bundle.getParcelable("Account");

        coachCardLayout = view.findViewById(R.id.coachCardLayout);
        playerCardLayout = view.findViewById(R.id.playerCardLayout);
        parentCardLayout = view.findViewById(R.id.parentCardLayout);
        coachCard = view.findViewById(R.id.coachCard);
        playerCard = view.findViewById(R.id.playerCard);
        parentCard = view.findViewById(R.id.parentCard);
        createAccBtn = view.findViewById(R.id.createAccBtn);

        coachCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                coachCard.setChecked(true);
                type = "Coach";
                coachCardLayout.setBackgroundResource(R.drawable.gradient_checked);
                uncheckOtherCards(coachCard);
            }
        });
        playerCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                playerCard.setChecked(true);
                type = "Player";
                playerCardLayout.setBackgroundResource(R.drawable.gradient_checked);
                uncheckOtherCards(playerCard);
            }
        });
        parentCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                parentCard.setChecked(true);
                type = "Parent";
                parentCardLayout.setBackgroundResource(R.drawable.gradient_checked);
                uncheckOtherCards(parentCard);
            }
        });
        createAccBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (type.isEmpty()) {
                    Toast.makeText(getContext(), "Choose an Account Type", Toast.LENGTH_SHORT).show();
                    return;
                }

                Document queryFilter = new Document().append("email", account.getEmail());
                Database.accountCollection.findOne(queryFilter).getAsync(result -> {
                    if (result.isSuccess()) {
                        Document accountData = result.get();
                        Document updatedDoc = new Document("_id", accountData.get("_id"))
                                .append("userId", accountData.get("userId"))
                                .append("email", accountData.get("email"))
                                .append("name", accountData.get("name"))
                                .append("type", type)
                                .append("teamids", accountData.get("teamids"))
                                .append("messages", account.getMessages());
                        Log.i("Database", "Found the account.");
                        Database.accountCollection.updateOne(queryFilter, updatedDoc).getAsync(result1 -> {
                            if (result1.isSuccess()) {
                                Log.i("Database", "Updated the account document.");
                            } else {
                                Log.e("Database", "Error updating the account document, " + result1.getError().toString());
                            }
                        });
                    } else {
                        Log.e("Database", "Error looking for the account, " + result.getError().toString());
                    }
                });

                Intent i = new Intent(getActivity(), LoginActivity.class);
                startActivity(i);
            }
        });
        return view;
    }

    private void uncheckOtherCards(MaterialCardView cardview) {
        if (cardview == coachCard) {
            playerCard.setChecked(false);
            playerCardLayout.setBackgroundResource(R.drawable.gradient);
            parentCard.setChecked(false);
            parentCardLayout.setBackgroundResource(R.drawable.gradient);
        } else if (cardview == playerCard) {
            coachCard.setChecked(false);
            coachCardLayout.setBackgroundResource(R.drawable.gradient);
            parentCard.setChecked(false);
            parentCardLayout.setBackgroundResource(R.drawable.gradient);
        } else if (cardview == parentCard) {
            coachCard.setChecked(false);
            coachCardLayout.setBackgroundResource(R.drawable.gradient);
            playerCard.setChecked(false);
            playerCardLayout.setBackgroundResource(R.drawable.gradient);
        }
    }
}
