package com.shree.esports;

import android.app.*;
import android.os.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.*;
import android.widget.*;
import android.text.InputType;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;
import java.util.concurrent.TimeUnit;

public class MainActivity extends Activity {

    LinearLayout layout;
    String playerName = "Gamer";
    String playerUID = "Not Added";
    int balance = 0;

    int bg = Color.rgb(12, 17, 32);
    FirebaseAuth auth;
    String verificationId;
    PhoneAuthProvider.ForceResendingToken resendToken;
    boolean codeSent = false;
    boolean signingIn = false;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);

        android.content.SharedPreferences prefs =
            getSharedPreferences("shree_esports", MODE_PRIVATE);

        playerName = prefs.getString("player_name", "Gamer");
        playerUID = prefs.getString("player_uid", "Not Added");
        balance = prefs.getInt("demo_balance", 0);
        auth = FirebaseAuth.getInstance();

        if (auth.getCurrentUser() != null) showHome();
        else showLogin();
    }

    void showLogin() {
        codeSent = false;
        verificationId = null;
        setup("SHREE eSPORTS LOGIN");
        addText("Login with your mobile number");
        addText("Enter your 10-digit Indian mobile number. We will send an SMS OTP.");

        EditText phone = field("Mobile number");
        phone.setInputType(InputType.TYPE_CLASS_PHONE);

        EditText otp = field("Enter 6-digit OTP");
        otp.setInputType(InputType.TYPE_CLASS_NUMBER);
        otp.setVisibility(View.GONE);

        TextView status = new TextView(this);
        status.setTextColor(Color.YELLOW);
        status.setTextSize(14);
        status.setPadding(8, 10, 8, 10);
        layout.addView(status);

        Button send = new Button(this);
        send.setText("SEND OTP");
        layout.addView(send, new LinearLayout.LayoutParams(-1, -2));

        Button verify = new Button(this);
        verify.setText("VERIFY OTP");
        verify.setVisibility(View.GONE);
        layout.addView(verify, new LinearLayout.LayoutParams(-1, -2));

        send.setOnClickListener(v -> {
            String number = phone.getText().toString()
                .trim().replaceAll("[^0-9]", "");

            if (number.startsWith("91") && number.length() == 12) {
                number = number.substring(2);
            } else if (number.startsWith("0") && number.length() == 11) {
                number = number.substring(1);
            }

            if (number.length() != 10) {
                phone.setError("Enter a valid 10-digit mobile number");
                phone.requestFocus();
                return;
            }

            String fullNumber = "+91" + number;
            send.setEnabled(false);
            status.setText("Sending OTP...");

            try {
                PhoneAuthOptions options =
                    PhoneAuthOptions.newBuilder(auth)
                    .setPhoneNumber(fullNumber)
                    .setTimeout(60L, TimeUnit.SECONDS)
                    .setActivity(this)
                    .setCallbacks(
                        new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

                            @Override
                            public void onVerificationCompleted(
                                PhoneAuthCredential credential) {
                                status.setText("Phone verified. Signing in...");
                                signInWithCredential(credential, status);
                            }

                            @Override
                            public void onVerificationFailed(FirebaseException e) {
                                send.setEnabled(true);
                                status.setText("OTP error: " + e.getMessage());
                            }

                            @Override
                            public void onCodeSent(
                                String id,
                                PhoneAuthProvider.ForceResendingToken token) {
                                verificationId = id;
                                resendToken = token;
                                codeSent = true;
                                otp.setVisibility(View.VISIBLE);
                                verify.setVisibility(View.VISIBLE);
                                send.setText("RESEND OTP");
                                send.setEnabled(true);
                                status.setText(
                                    "OTP sent. Check your SMS and enter the 6-digit code."
                                );
                            }
                        })
                    .build();

                PhoneAuthProvider.verifyPhoneNumber(options);

            } catch (RuntimeException e) {
                send.setEnabled(true);
                status.setText("Could not start OTP: " + e.getMessage());
            }
        });

        verify.setOnClickListener(v -> {
            String code = otp.getText().toString().trim();

            if (verificationId == null) {
                status.setText("Please request OTP first.");
                return;
            }

            if (code.length() != 6) {
                otp.setError("Enter the 6-digit OTP");
                return;
            }

            PhoneAuthCredential credential =
                PhoneAuthProvider.getCredential(verificationId, code);

            verify.setEnabled(false);
            status.setText("Verifying OTP...");
            signInWithCredential(credential, status);
        });
    }

    void signInWithCredential(
        PhoneAuthCredential credential, TextView status) {

        if (signingIn) return;
        signingIn = true;

        auth.signInWithCredential(credential)
            .addOnCompleteListener(this, task -> {
                signingIn = false;

                if (task.isSuccessful()) {
                    FirebaseUser user = auth.getCurrentUser();

                    if (user != null) {
                        String number = user.getPhoneNumber();

                        if (number != null && !number.isEmpty()) {
                            getSharedPreferences(
                                "shree_esports", MODE_PRIVATE)
                                .edit()
                                .putString("phone_number", number)
                                .apply();
                        }
                    }

                    showHome();
                } else {
                    status.setText("OTP verification failed: " +
                        (task.getException() != null
                            ? task.getException().getMessage()
                            : "Please try again."));
                }
            });
    }
}
