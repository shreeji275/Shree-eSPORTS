
package com.shree.esports;

import android.app.*;
import android.os.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.*;
import android.widget.*;

public class MainActivity extends Activity {

    LinearLayout layout;
    String playerName = "Gamer";
    String playerUID = "Not Added";
    int balance = 0;

    int bg = Color.rgb(12, 17, 32);
    int cyan = Color.CYAN;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showHome();
    }

    void setup(String heading) {
        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(24, 35, 24, 24);
        layout.setBackgroundColor(bg);

        TextView title = new TextView(this);
        title.setText(heading);
        title.setTextSize(27);
        title.setTextColor(Color.WHITE);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        setContentView(layout);
    }

    void addText(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(18);
        tv.setTextColor(Color.WHITE);
        tv.setPadding(8, 18, 8, 18);
        layout.addView(tv);
    }

    void addButton(String name, Runnable action) {
        Button button = new Button(this);
        button.setText(name);
        button.setTextSize(17);

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(
                -1, -2);
        params.setMargins(0, 9, 0, 9);

        layout.addView(button, params);
        button.setOnClickListener(v -> action.run());
    }

    void backButton() {
        addButton("BACK TO HOME", () -> showHome());
    }

    void showHome() {
        setup("SHREE eSPORTS");
        addText("YOUR GAMING. YOUR GLORY.");
        addText("WELCOME " + playerName.toUpperCase() + "!");

        addButton("TOURNAMENTS", () -> tournaments());
        addButton("JOIN MATCH", () -> joinMatch());
        addButton("LEADERBOARD", () -> leaderboard());
        addButton("MY PROFILE", () -> profile());
        addButton("MY WALLET", () -> wallet());
    }

    void tournaments() {
        setup("TOURNAMENTS");
        addText("AVAILABLE TOURNAMENTS");
        addText("1. BGMI Solo Tournament");
        addText("Entry Fee: Demo");
        addText("Prize Pool: Demo");
        addText("Status: Coming Soon");
        addText("2. Free Fire Tournament");
        addText("Status: Coming Soon");
        backButton();
    }

    void joinMatch() {
        setup("JOIN MATCH");
        addText("Enter your match room ID");

        EditText room = new EditText(this);
        room.setHint("Room ID");
        room.setTextColor(Color.WHITE);
        room.setHintTextColor(Color.GRAY);
        layout.addView(room);

        EditText password = new EditText(this);
        password.setHint("Room Password");
        password.setTextColor(Color.WHITE);
        password.setHintTextColor(Color.GRAY);
        layout.addView(password);

        addButton("SUBMIT", () -> {
            if (room.getText().toString().trim().isEmpty()) {
                Toast.makeText(this, "Enter Room ID",
                    Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this,
                    "Match joining is not connected yet",
                    Toast.LENGTH_LONG).show();
            }
        });

        backButton();
    }

    void leaderboard() {
        setup("LEADERBOARD");
        addText("TOP PLAYERS");
        addText("1. Coming Soon");
        addText("2. Coming Soon");
        addText("3. Coming Soon");
        addText("Leaderboard will update after matches.");
        backButton();
    }

    void profile() {
        setup("MY PROFILE");
        addText("Player Name: " + playerName);
        addText("Player UID: " + playerUID);

        addButton("EDIT PROFILE", () -> {
            EditText name = new EditText(this);
            name.setHint("Player Name");

            EditText uid = new EditText(this);
            uid.setHint("Game UID");

            LinearLayout form = new LinearLayout(this);
            form.setOrientation(LinearLayout.VERTICAL);
            form.addView(name);
            form.addView(uid);

            new AlertDialog.Builder(this)
                .setTitle("Edit Profile")
                .setView(form)
                .setPositiveButton("SAVE", (d, w) -> {
                    if (!name.getText().toString().trim().isEmpty())
                        playerName = name.getText().toString();

                    if (!uid.getText().toString().trim().isEmpty())
                        playerUID = uid.getText().toString();

                    profile();
                })
                .setNegativeButton("CANCEL", null)
                .show();
        });

        backButton();
    }

    void wallet() {
        setup("MY WALLET");
        addText("DEMO WALLET BALANCE");
        addText("Rs. " + balance);

        addButton("ADD MONEY", () -> {
            Toast.makeText(this,
                "Payment gateway not connected yet",
                Toast.LENGTH_LONG).show();
        });

        addButton("TRANSACTION HISTORY", () -> {
            new AlertDialog.Builder(this)
                .setTitle("History")
                .setMessage("No transactions yet.")
                .setPositiveButton("OK", null)
                .show();
        });

        backButton();
    }

    @Override
    public void onBackPressed() {
        showHome();
    }
}
