package com.example.teamsync.fragments;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.teamsync.Database;
import com.example.teamsync.R;
import com.example.teamsync.activities.HomePageActivity;
import com.example.teamsync.activities.SignupActivity;
import com.example.teamsync.models.Account;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;

public class credentialsFragment extends Fragment {

    View view;
    private Account account;
    private TextInputLayout password, rePassword;
    private TextInputEditText fullNameTxt, emailTxt, passwordTxt, rePasswordTxt;
    private MaterialButton nextBtn;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        view = inflater.inflate(R.layout.fragment_credentials, container, false);
        fullNameTxt = view.findViewById(R.id.fullNameInputTxt);
        emailTxt = view.findViewById(R.id.emailInputTxt);
        password = view.findViewById(R.id.passwordInput);
        passwordTxt = view.findViewById(R.id.passwordInputTxt);
        rePassword = view.findViewById(R.id.rePasswordInput);
        rePasswordTxt = view.findViewById(R.id.rePasswordInputTxt);
        nextBtn = view.findViewById(R.id.nextBtn);

        nextBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AtomicBoolean error = new AtomicBoolean(false);
                if (Objects.requireNonNull(fullNameTxt.getText()).toString().trim().isEmpty() || !validName(fullNameTxt.getText().toString().trim())) {
                    fullNameTxt.setError("Invalid Name");
                    error.set(true);
                } else {
                    fullNameTxt.setError(null);
                }

                if (Objects.requireNonNull(emailTxt.getText()).toString().isEmpty() || !validEmail(emailTxt.getText().toString())) {
                    emailTxt.setError("Invalid Email");
                    error.set(true);
                } else {
                    emailTxt.setError(null);
                }

                if ((Objects.requireNonNull(passwordTxt.getText()).toString().isEmpty()) || !validPassword(passwordTxt.getText().toString())) {
                    passwordTxt.setError("Invalid Password");
                    error.set(true);
                } else {
                    passwordTxt.setError(null);
                    password.setEndIconVisible(true);
                }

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

                if (error.get()) {
                    return;
                }

                Database.app.getEmailPassword().registerUserAsync(email, password, it -> {
                    if (it.isSuccess()) {
                        Log.i("Database", "Successfully Registered the User.");

                        account = new Account(name, email);
                        Database.addNewAccount(account);
                    } else {
                        if (it.getError().getErrorIntValue() == 4348) {
                            Log.e("Database", "Error Registering the User, " + it.getError().toString());
                            emailTxt.setError("This Email is already registered");
                            error.set(true);
                        }
                    }

                    if (error.get()) {
                        return;
                    }

                    Fragment fragment = new userTypeFragment();
                    Bundle args = new Bundle();
                    args.putParcelable("Account", account);
                    fragment.setArguments(args);
                    ((SignupActivity) requireActivity()).replaceFragment(fragment, true);
                });
            }
        });

        return view;
    }

    private boolean validName(String name) {
        String regex = "^[ a-zA-Z]+$";

        Pattern pattern = Pattern.compile(regex);
        if (name == null) {
            return false;
        }
        return pattern.matcher(name).matches();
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

    private boolean validPassword(String password) {
        String regex = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@!#$%^&+=])(?=\\S+$).{8,}$";
        Pattern pattern = Pattern.compile(regex);
        if (password == null) {
            return false;
        }
        return pattern.matcher(password).matches();
    }
}