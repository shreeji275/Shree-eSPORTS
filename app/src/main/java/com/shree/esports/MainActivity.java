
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

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);

        android.content.SharedPreferences prefs =
            getSharedPreferences("shree_esports", MODE_PRIVATE);

        playerName = prefs.getString("player_name", "Gamer");
        playerUID = prefs.getString("player_uid", "Not Added");
        balance = prefs.getInt("demo_balance", 0);

        showHome();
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
        showHome();
    }
}
