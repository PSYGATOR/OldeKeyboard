package com.oldespeak.keyboard;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

/**
 * Invisible screen that converts text to olde English and puts it on the clipboard.
 * - From the Share menu: converts the shared text.
 * - From the Quick Settings tile: converts whatever is currently copied.
 */
public class ClipboardOldeActivity extends Activity {

    private boolean done = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent in = getIntent();
        if (Intent.ACTION_SEND.equals(in.getAction())) {
            CharSequence shared = in.getCharSequenceExtra(Intent.EXTRA_TEXT);
            convert(shared);
        }
        // Otherwise wait for window focus: Android only lets the focused app read the clipboard.
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (!hasFocus || done) return;
        ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        CharSequence copied = null;
        if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip().getItemCount() > 0) {
            copied = cm.getPrimaryClip().getItemAt(0).coerceToText(this);
        }
        convert(copied);
    }

    private void convert(CharSequence text) {
        done = true;
        if (text == null || text.toString().trim().isEmpty()) {
            Toast.makeText(this, "Copy some text first, good gentle!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        String out = OldeTranslator.translate(text.toString(), true);
        ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Olde", out));
        Toast.makeText(this, "📜 Olde text copied! Now paste it.", Toast.LENGTH_SHORT).show();
        finish();
    }
}
