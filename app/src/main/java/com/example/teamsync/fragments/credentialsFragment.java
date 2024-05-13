package com.example.teamsync.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;

import com.example.teamsync.Database;
import com.example.teamsync.Helpers;
import com.example.teamsync.R;
import com.example.teamsync.activities.SignupActivity;
import com.example.teamsync.models.Account;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

import io.realm.mongodb.App;

public class credentialsFragment extends Fragment {

    View view;
    private Account account;
    private TextInputLayout password, rePassword;
    private TextInputEditText fullNameTxt, emailTxt, passwordTxt, rePasswordTxt;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        view = inflater.inflate(R.layout.fragment_credentials, container, false);

        // Sets view objects based on their ids
        fullNameTxt = view.findViewById(R.id.fullNameInputTxt);
        emailTxt = view.findViewById(R.id.emailInputTxt);
        password = view.findViewById(R.id.passwordInput);
        passwordTxt = view.findViewById(R.id.passwordInputTxt);
        rePassword = view.findViewById(R.id.rePasswordInput);
        rePasswordTxt = view.findViewById(R.id.rePasswordInputTxt);
        MaterialButton nextBtn = view.findViewById(R.id.nextBtn);

        nextBtn.setOnClickListener(v -> nextListener());

        return view;
    }

    /*
        Checks if credentials entered is valid and goes to the next fragment if so

        Returns:
            (void)
    */

    private void nextListener() {
        AtomicBoolean error = new AtomicBoolean(false);
        // Ensures full name is valid
        if (Objects.requireNonNull(fullNameTxt.getText()).toString().trim().isEmpty() || !Helpers.validName(fullNameTxt.getText().toString().trim())) {
            fullNameTxt.setError("Invalid Name");
            error.set(true);
        } else {
            fullNameTxt.setError(null);
        }

        // Ensures email is valid
        if (Objects.requireNonNull(emailTxt.getText()).toString().isEmpty() || !Helpers.validEmail(emailTxt.getText().toString())) {
            emailTxt.setError("Invalid Email");
            error.set(true);
        } else {
            emailTxt.setError(null);
        }

        // Ensures password is valid
        if ((Objects.requireNonNull(passwordTxt.getText()).toString().isEmpty()) || !Helpers.validPassword(passwordTxt.getText().toString())) {
            passwordTxt.setError("Invalid Password");
            error.set(true);
        } else {
            passwordTxt.setError(null);
            password.setEndIconVisible(true);
        }

        // Ensures password equals this
        if (!Objects.requireNonNull(rePasswordTxt.getText()).toString().equals(passwordTxt.getText().toString())) {
            rePasswordTxt.setError("You must re-enter your Password");
            error.set(true);
        }
        else {
            rePasswordTxt.setError(null);
            rePassword.setEndIconVisible(true);
        }

        String name = fullNameTxt.getText().toString();
        String email = emailTxt.getText().toString();
        String password = passwordTxt.getText().toString();

        // Checks for any errors with the information entered
        if (error.get()) {
            return;
        }

        // Registers user into the database
        Database.app.getEmailPassword().registerUserAsync(email, password, it -> registerUser(it, name, email, error.get()));
    }

    /*
        Registers user into the database

        Args:
            it (App.Result Object)
            name (String)
            email (String)
            error (Boolean)
        Returns:
            (void)
    */

    private void registerUser(App.Result<Void> it, String name, String email, boolean error) {
        if (it.isSuccess()) {
            Log.i("Database", "Successfully Registered the User.");

            // Sets account object and registers it
            account = new Account(name, email);
            account = Database.registerNewAccount(account);
        } else {
            if (it.getError().getErrorIntValue() == 4348) {
                Log.e("Database", "Error Registering the User, " + it.getError().toString());
                emailTxt.setError("This Email is already registered");
                error = true;
            }
        }

        if (error) {
            return;
        }

        Fragment fragment = new userAvatarFragment();
        Bundle args = new Bundle();
        args.putParcelable("Account", account);
        fragment.setArguments(args);
        ((SignupActivity) requireActivity()).replaceFragment(fragment, true);
    }

}