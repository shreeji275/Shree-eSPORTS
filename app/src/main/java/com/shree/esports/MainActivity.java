
package com.shree.esports;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {

    LinearLayout layout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(24, 35, 24, 24);
        layout.setBackgroundColor(Color.rgb(12, 17, 32));

        TextView title = new TextView(this);
        title.setText("SHREE eSPORTS");
        title.setTextSize(30);
        title.setTextColor(Color.WHITE);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("YOUR GAMING. YOUR GLORY.");
        subtitle.setTextColor(Color.CYAN);
        subtitle.setGravity(Gravity.CENTER);
        layout.addView(subtitle);

        TextView heading = new TextView(this);
        heading.setText("\nWELCOME GAMER!");
        heading.setTextSize(24);
        heading.setTextColor(Color.WHITE);
        layout.addView(heading);

        addButton("TOURNAMENTS");
        addButton("JOIN MATCH");
        addButton("LEADERBOARD");
        addButton("MY PROFILE");
        addButton("MY WALLET");

        setContentView(layout);
    }

    void addButton(String name) {
        Button button = new Button(this);
        button.setText(name);
        layout.addView(button);
    }
}

