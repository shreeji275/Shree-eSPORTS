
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
            String number = phone.getText().toString().trim().replaceAll("[^0-9]", "");
            if (number.startsWith("0")) number = number.substring(1);
            if (number.length() != 10) {
                phone.setError("Enter a valid 10-digit mobile number");
                phone.requestFocus();
                return;
            }
            String fullNumber = "+91" + number;
            send.setEnabled(false);
            status.setText("Sending OTP...");
            PhoneAuthOptions options = PhoneAuthOptions.newBuilder(auth)
                .setPhoneNumber(fullNumber)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(this)
                .setCallbacks(new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                    @Override
                    public void onVerificationCompleted(PhoneAuthCredential credential) {
                        status.setText("Phone number verified. Signing in...");
                        signInWithCredential(credential, status);
                    }

                    @Override
                    public void onVerificationFailed(FirebaseException e) {
                        send.setEnabled(true);
                        status.setText("OTP error: " + e.getMessage());
                    }

                    @Override
                    public void onCodeSent(String id, PhoneAuthProvider.ForceResendingToken token) {
                        verificationId = id;
                        resendToken = token;
                        codeSent = true;
                        otp.setVisibility(View.VISIBLE);
                        verify.setVisibility(View.VISIBLE);
                        send.setText("RESEND OTP");
                        send.setEnabled(true);
                        status.setText("OTP sent. Check your SMS and enter the 6-digit code.");
                    }
                })
                .build();
            PhoneAuthProvider.verifyPhoneNumber(options);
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

    void signInWithCredential(PhoneAuthCredential credential, TextView status) {
        if (signingIn) return;
        signingIn = true;
        auth.signInWithCredential(credential).addOnCompleteListener(this, task -> {
            signingIn = false;
            if (task.isSuccessful()) {
                FirebaseUser user = auth.getCurrentUser();
                if (user != null) {
                    String number = user.getPhoneNumber();
                    if (number != null && !number.isEmpty()) {
                        getSharedPreferences("shree_esports", MODE_PRIVATE)
                            .edit().putString("phone_number", number).apply();
                    }
                }
                showHome();
            } else {
                status.setText("OTP verification failed: " +
                    (task.getException() != null ? task.getException().getMessage() : "Please try again."));
            }
        });
    }

    void saveProfile() {
        getSharedPreferences("shree_esports", MODE_PRIVATE)
            .edit()
            .putString("player_name", playerName)
            .putString("player_uid", playerUID)
            .apply();
    }

    void setup(String heading) {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bg);
        root.setPadding(20, 22, 20, 16);

        TextView title = new TextView(this);
        title.setText(heading);
        title.setTextSize(25);
        title.setTextColor(Color.WHITE);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(4, 8, 4, 18);

        root.addView(title);

        ScrollView scroll = new ScrollView(this);

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        scroll.addView(layout);

        root.addView(scroll,
            new LinearLayout.LayoutParams(-1, 0, 1));

        setContentView(root);
    }

    void addText(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(17);
        tv.setTextColor(Color.WHITE);
        tv.setPadding(8, 12, 8, 12);
        layout.addView(tv);
    }

    void addButton(String name, Runnable action) {
        Button button = new Button(this);
        button.setText(name);
        button.setTextSize(16);

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);

        p.setMargins(0, 6, 0, 6);

        layout.addView(button, p);
        button.setOnClickListener(v -> action.run());
    }

    EditText field(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextColor(Color.WHITE);
        e.setHintTextColor(Color.LTGRAY);
        e.setSingleLine(true);
        layout.addView(e);
        return e;
    }

    void backButton() {
        addButton("BACK TO HOME", this::showHome);
    }

    void showHome() {
        setup("SHREE eSPORTS");

        addText("YOUR GAMING. YOUR GLORY.");
        addText("WELCOME " + playerName.toUpperCase() + "!");
        addText("Player UID: " + playerUID);
        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser != null && currentUser.getPhoneNumber() != null) {
            addText("Logged in: " + currentUser.getPhoneNumber());
        }
        addButton("LOG OUT", () -> new AlertDialog.Builder(this)
            .setTitle("Log out?")
            .setMessage("You will need an OTP to log in again.")
            .setNegativeButton("CANCEL", null)
            .setPositiveButton("LOG OUT", (d, w) -> {
                auth.signOut();
                showLogin();
            }).show());

        addButton("TOURNAMENTS", this::tournaments);
        addButton("JOIN MATCH", this::joinMatch);
        addButton("LEADERBOARD", this::leaderboard);
        addButton("MY PROFILE", this::profile);
        addButton("MY WALLET", this::wallet);
    }

    void tournaments() {
        setup("TOURNAMENTS");

        addText("BGMI SOLO TOURNAMENT");
        addText("Entry Fee: Not announced");
        addText("Prize Pool: Not announced");
        addText("Status: Coming Soon");

        addText("FREE FIRE TOURNAMENT");
        addText("Entry Fee: Not announced");
        addText("Prize Pool: Not announced");
        addText("Status: Coming Soon");

        addText("Registration will be enabled after server connection.");

        backButton();
    }

    void joinMatch() {
        setup("JOIN MATCH");

        addText("Enter room details shared by organiser.");

        EditText room = field("Room ID");
        EditText password = field("Room Password");

        addButton("SUBMIT", () -> {

            String id = room.getText().toString().trim();
            String pass = password.getText().toString().trim();

            if (id.isEmpty()) {
                room.setError("Room ID is required");
                room.requestFocus();

            } else if (pass.isEmpty()) {
                password.setError("Password is required");
                password.requestFocus();

            } else {
                new AlertDialog.Builder(this)
                    .setTitle("Not connected")
                    .setMessage("Live match joining is not connected to a server yet.")
                    .setPositiveButton("OK", null)
                    .show();
            }
        });

        backButton();
    }

    void leaderboard() {
        setup("LEADERBOARD");

        addText("TOP PLAYERS");
        addText("Leaderboard data is not available yet.");
        addText("It will appear after match results are connected.");

        backButton();
    }

    void profile() {
        setup("MY PROFILE");

        addText("Player Name: " + playerName);
        addText("Player UID: " + playerUID);

        addButton("EDIT PROFILE", () -> {

            LinearLayout form = new LinearLayout(this);
            form.setOrientation(LinearLayout.VERTICAL);
            form.setPadding(16, 8, 16, 0);

            EditText name = new EditText(this);
            name.setHint("Player Name");
            name.setText(playerName.equals("Gamer") ? "" : playerName);

            EditText uid = new EditText(this);
            uid.setHint("Game UID");
            uid.setText(playerUID.equals("Not Added") ? "" : playerUID);

            form.addView(name);
            form.addView(uid);

            new AlertDialog.Builder(this)
                .setTitle("Edit Profile")
                .setView(form)
                .setPositiveButton("SAVE", (d, w) -> {

                    String n = name.getText().toString().trim();
                    String u = uid.getText().toString().trim();

                    if (!n.isEmpty()) playerName = n;
                    if (!u.isEmpty()) playerUID = u;

                    saveProfile();
                    profile();
                })
                .setNegativeButton("CANCEL", null)
                .show();
        });

        backButton();
    }

    void wallet() {
        setup("MY WALLET");

        addText("DEMO BALANCE");
        addText("Rs. " + balance);

        addText("Display-only demo wallet. No real money is stored.");

        addButton("ADD MONEY", () ->
            new AlertDialog.Builder(this)
                .setTitle("Payments unavailable")
                .setMessage("Payment gateway and secure server are not configured yet.")
                .setPositiveButton("OK", null)
                .show()
        );

        addButton("TRANSACTION HISTORY", () ->
            new AlertDialog.Builder(this)
                .setTitle("Transaction History")
                .setMessage("No transactions recorded.")
                .setPositiveButton("OK", null)
                .show()
        );

        backButton();
    }

    @Override
    public void onBackPressed() {
        if (auth != null && auth.getCurrentUser() == null) {
            super.onBackPressed();
        } else {
            showHome();
        }
    }
}
