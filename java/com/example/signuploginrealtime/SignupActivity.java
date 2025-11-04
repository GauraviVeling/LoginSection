package com.example.signuploginrealtime;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class SignupActivity extends AppCompatActivity {

    EditText signupName, signupEmail, signupUsername, signupPassword, signupUEC, signupBranch;
    TextView loginRedirectText;
    Button signupButton;

    DatabaseReference allowedRef, usersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        signupName = findViewById(R.id.signup_name);
        signupEmail = findViewById(R.id.signup_email);
        signupUsername = findViewById(R.id.signup_username);
        signupPassword = findViewById(R.id.signup_password);
        signupUEC = findViewById(R.id.signup_uec);
        signupBranch = findViewById(R.id.signup_branch);
        signupButton = findViewById(R.id.signup_button);
        loginRedirectText = findViewById(R.id.loginRedirectText);

        FirebaseDatabase database = FirebaseDatabase.getInstance();
        allowedRef = database.getReference("allowed_users"); // ✅ matches Firebase JSON
        usersRef = database.getReference("users");

        signupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String name = signupName.getText().toString().trim();
                String email = signupEmail.getText().toString().trim();
                String username = signupUsername.getText().toString().trim();
                String password = signupPassword.getText().toString().trim();
                String branch = signupBranch.getText().toString().trim();
                String uec = signupUEC.getText().toString().trim();

                // 🔹 Basic validation
                if (name.isEmpty() || email.isEmpty() || username.isEmpty() ||
                        password.isEmpty() || branch.isEmpty() || uec.isEmpty()) {
                    Toast.makeText(SignupActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!email.endsWith("@cumminscollege.in")) {
                    signupEmail.setError("Use your college email only");
                    signupEmail.requestFocus();
                    return;
                }

                // 🔹 Check authorization
                allowedRef.child(uec).addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            String emailFromDB = snapshot.child("email").getValue(String.class);
                            String branchFromDB = snapshot.child("branch").getValue(String.class);

                            if (emailFromDB != null && emailFromDB.equalsIgnoreCase(email)) {
                                if (branchFromDB != null && branchFromDB.equalsIgnoreCase(branch)) {

                                    // ✅ Hash password before saving (same as login)
                                    String hashedPassword = hashPassword(password);

                                    HelperClass helperClass = new HelperClass(name, email, username, hashedPassword, branch, uec);
                                    usersRef.child(uec).setValue(helperClass);

                                    Toast.makeText(SignupActivity.this, "Signup successful!", Toast.LENGTH_SHORT).show();
                                    startActivity(new Intent(SignupActivity.this, LoginActivity.class));
                                    finish();
                                } else {
                                    signupBranch.setError("Branch does not match records");
                                    signupBranch.requestFocus();
                                }
                            } else {
                                signupEmail.setError("Email does not match college records");
                                signupEmail.requestFocus();
                            }
                        } else {
                            signupUEC.setError("Not an authorized student");
                            signupUEC.requestFocus();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(SignupActivity.this, "Database Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        loginRedirectText.setOnClickListener(v ->
                startActivity(new Intent(SignupActivity.this, LoginActivity.class)));
    }

    // ✅ Use same hash function as LoginActivity
    private String hashPassword(String password) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
            byte[] array = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : array) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (java.security.NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        return null;
    }
}
