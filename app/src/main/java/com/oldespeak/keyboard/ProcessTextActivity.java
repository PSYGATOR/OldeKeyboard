package com.oldespeak.keyboard;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

/**
 * Shows up in the text-selection menu of any app (next to Copy / Paste), so it works with
 * Samsung Keyboard or any other keyboard. Replaces the selected text with olde English.
 */
public class ProcessTextActivity extends Activity {

    /** Full flowery version. Subclass overrides for word swaps only. */
    protected boolean flowery() { return true; }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent in = getIntent();
        CharSequence text = in.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT);
        if (text == null || text.toString().trim().isEmpty()) {
            finish();
            return;
        }
        String out = OldeTranslator.translate(text.toString(), flowery());
        boolean readOnly = in.getBooleanExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, false);

        if (readOnly) {
            ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Olde", out));
            Toast.makeText(this, "Olde text copied, good gentle!", Toast.LENGTH_SHORT).show();
        } else {
            setResult(RESULT_OK, new Intent().putExtra(Intent.EXTRA_PROCESS_TEXT, out));
        }
        finish();
    }
}
