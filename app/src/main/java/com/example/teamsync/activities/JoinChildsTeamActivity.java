package com.example.teamsync.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.View;

import com.example.teamsync.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Objects;
import java.util.regex.Pattern;

public class JoinChildsTeamActivity extends AppCompatActivity {

    TextInputLayout emailInput;
    TextInputEditText emailInputTxt;
    MaterialButton joinTeamBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_join_childs_team);

        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        int width = dm.widthPixels;
        int height = dm.heightPixels;
        getWindow().setLayout((int)(width * 0.9), (int)(height * 0.4));

        emailInput = findViewById(R.id.emailInput);
        emailInputTxt = findViewById(R.id.emailInputTxt);
        joinTeamBtn = findViewById(R.id.joinTeamBtn);

        joinTeamBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean error = false;
                if (emailInputTxt.getText().toString().isEmpty() || !validEmail(emailInputTxt.getText().toString())) {
                    emailInput.setError("Invalid Email");
                    error = true;
                } else {
                    emailInput.setError(null);
                }

                if (error) {
                }
            }
        });
    }

    private boolean validEmail(String email) {
        String regex = "^[a-zA-Z0-9_+&*-]+(?:\\."+
                "[a-zA-Z0-9_+&*-]+)*@" +
                "(?:[a-zA-Z0-9-]+\\.)+[a-z" +
                "A-Z]{2,7}$";

        Pattern pattern = Pattern.compile(regex);
        if (email == null) {
            return false;
        }
        return pattern.matcher(email).matches();
    }
}