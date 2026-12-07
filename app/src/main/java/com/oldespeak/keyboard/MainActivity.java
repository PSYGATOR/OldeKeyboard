package com.oldespeak.keyboard;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Setup screen: enable the keyboard, switch to it, and try it out. */
public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        int pad = dp(20);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(this);
        title.setText("📜 Olde Keyboard");
        title.setTextSize(30);
        title.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
        col.addView(title);

        TextView help = new TextView(this);
        help.setText("1. Turn the keyboard on.\n"
                + "2. Switch to it.\n"
                + "3. Type normally, then tap \"📜 Olde\" in the toolbar to rewrite everything you typed "
                + "into long, fancy olde English.\n\n"
                + "• \"Swap words\" just swaps the words, without the dramatic extras.\n"
                + "• Select some text first to translate just that part.\n"
                + "• ↶ brings your original text back.\n"
                + "• 🌐 switches keyboards (long-press to pick one).\n"
                + "• Long-press the top row for numbers.\n\n"
                + "Using Samsung Keyboard (or any other)? Select your text, then pick \"Speak Olde\" or "
                + "\"Olde: swap words\" from the menu that pops up (tap ⋮ if you don't see it).\n\n"
                + "If that menu option doesn't show up:\n"
                + "• Share: select your text, tap Share, pick \"Speak Olde (copy)\", then paste.\n"
                + "• Quick Settings tile: copy your text, swipe down, tap the \"Speak Olde\" tile, then paste. "
                + "Add the tile by swiping down twice, tapping ✏️ (or ⋮ → Edit buttons), and dragging Speak Olde in.");
        help.setTextSize(16);
        help.setPadding(0, dp(12), 0, dp(16));
        col.addView(help);

        Button enable = new Button(this);
        enable.setText("1. Enable Olde Keyboard");
        enable.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        col.addView(enable);

        Button pick = new Button(this);
        pick.setText("2. Switch to Olde Keyboard");
        pick.setOnClickListener(v -> {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) imm.showInputMethodPicker();
        });
        col.addView(pick);

        EditText test = new EditText(this);
        test.setHint("3. Try it here…");
        test.setMinLines(4);
        test.setGravity(Gravity.TOP | Gravity.START);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(16);
        test.setLayoutParams(lp);
        col.addView(test);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(col);
        setContentView(scroll);
    }

    private int dp(float v) { return Math.round(v * getResources().getDisplayMetrics().density); }
}
