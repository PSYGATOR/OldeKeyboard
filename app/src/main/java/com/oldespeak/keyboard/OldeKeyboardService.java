package com.oldespeak.keyboard;

import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputMethodManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class OldeKeyboardService extends InputMethodService {

    // Parchment & wax-seal colours
    private static final int BG = 0xFF3B2A1A;
    private static final int KEY = 0xFFF3E5C0;
    private static final int KEY_PRESSED = 0xFFD9C28F;
    private static final int SPECIAL = 0xFFC9A96E;
    private static final int SPECIAL_PRESSED = 0xFFA8874E;
    private static final int SEAL = 0xFF7A1F1F;
    private static final int SEAL_PRESSED = 0xFF5A1414;
    private static final int INK = 0xFF2B1D10;
    private static final int PARCHMENT_TEXT = 0xFFF3E5C0;

    private static final int MAX_CHARS = 10000;

    private static final String[] LETTER_ROWS = {"qwertyuiop", "asdfghjkl", "zxcvbnm"};
    private static final String[] SYMBOL_ROWS = {"1234567890", "@#$%&-+()/", "*\"':;!?"};

    private LinearLayout root;
    private boolean shifted = false;
    private boolean capsLock = false;
    private boolean symbols = false;

    private String lastOriginal = null;
    private String lastTranslated = null;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable repeater;

    @Override
    public View onCreateInputView() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(3), dp(4), dp(3), dp(8));
        render();
        return root;
    }

    @Override
    public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        symbols = false;
        capsLock = false;
        shifted = autoCapWanted();
        render();
    }

    // ------------------------------------------------------------------ layout

    private void render() {
        if (root == null) return;
        root.removeAllViews();

        // Toolbar: the magic button + undo
        LinearLayout bar = newRow();
        TextView olde = key("📜 Speak Olde", 3f, SEAL, SEAL_PRESSED, PARCHMENT_TEXT, 17);
        olde.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
        olde.setOnClickListener(v -> { tap(v); translate(true); });
        olde.setOnLongClickListener(v -> { tap(v); translate(false); return true; });
        bar.addView(olde);
        TextView undo = key("↺ Undo", 1f, SPECIAL, SPECIAL_PRESSED, INK, 15);
        undo.setOnClickListener(v -> { tap(v); undo(); });
        bar.addView(undo);
        root.addView(bar);

        String[] rows = symbols ? SYMBOL_ROWS : LETTER_ROWS;

        // Row 1
        LinearLayout r1 = newRow();
        for (char c : rows[0].toCharArray()) r1.addView(charKey(c));
        root.addView(r1);

        // Row 2 (letters row is indented by half a key on each side)
        LinearLayout r2 = newRow();
        if (!symbols) r2.addView(spacer(0.5f));
        for (char c : rows[1].toCharArray()) r2.addView(charKey(c));
        if (!symbols) r2.addView(spacer(0.5f));
        root.addView(r2);

        // Row 3
        LinearLayout r3 = newRow();
        if (symbols) {
            TextView under = charKey('_');
            ((LinearLayout.LayoutParams) under.getLayoutParams()).weight = 1.5f;
            r3.addView(under);
        } else {
            TextView shift = key(capsLock ? "⇪" : "⇧", 1.5f,
                    (shifted || capsLock) ? KEY : SPECIAL, KEY_PRESSED, INK, 20);
            shift.setOnClickListener(v -> { tap(v); onShift(); });
            r3.addView(shift);
        }
        for (char c : rows[2].toCharArray()) r3.addView(charKey(c));
        TextView back = key("⌫", 1.5f, SPECIAL, SPECIAL_PRESSED, INK, 20);
        setRepeating(back, this::backspace);
        r3.addView(back);
        root.addView(r3);

        // Row 4
        LinearLayout r4 = newRow();
        TextView mode = key(symbols ? "ABC" : "?123", 1.5f, SPECIAL, SPECIAL_PRESSED, INK, 15);
        mode.setOnClickListener(v -> { tap(v); symbols = !symbols; render(); });
        r4.addView(mode);
        r4.addView(charKey(','));
        TextView globe = key("🌐", 1f, SPECIAL, SPECIAL_PRESSED, INK, 16);
        globe.setOnClickListener(v -> { tap(v); switchToNextInputMethod(false); });
        globe.setOnLongClickListener(v -> {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) imm.showInputMethodPicker();
            return true;
        });
        r4.addView(globe);
        TextView space = key("space", 4f, KEY, KEY_PRESSED, INK, 14);
        space.setOnClickListener(v -> { tap(v); commit(" "); });
        r4.addView(space);
        r4.addView(charKey('.'));
        TextView enter = key("⏎", 1.5f, SPECIAL, SPECIAL_PRESSED, INK, 20);
        enter.setOnClickListener(v -> { tap(v); enter(); });
        r4.addView(enter);
        root.addView(r4);
    }

    private LinearLayout newRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        return row;
    }

    private View spacer(float weight) {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(0, dp(48), weight));
        return v;
    }

    private TextView charKey(char c) {
        boolean letter = Character.isLetter(c);
        String label = String.valueOf(letter && (shifted || capsLock) ? Character.toUpperCase(c) : c);
        TextView k = key(label, 1f, KEY, KEY_PRESSED, INK, 21);
        k.setTypeface(Typeface.SERIF);
        k.setOnClickListener(v -> {
            tap(v);
            commit(label);
            if (letter && shifted && !capsLock) {
                shifted = false;
                render();
            }
        });
        return k;
    }

    private TextView key(String label, float weight, int color, int pressed, int textColor, int sp) {
        TextView k = new TextView(this);
        k.setText(label);
        k.setTextColor(textColor);
        k.setTextSize(sp);
        k.setGravity(Gravity.CENTER);
        k.setSingleLine(true);
        StateListDrawable bg = new StateListDrawable();
        bg.addState(new int[]{android.R.attr.state_pressed}, rounded(pressed));
        bg.addState(new int[]{}, rounded(color));
        k.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(48), weight);
        lp.setMargins(dp(3), dp(4), dp(3), dp(4));
        k.setLayoutParams(lp);
        return k;
    }

    private GradientDrawable rounded(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(7));
        return d;
    }

    private void setRepeating(View v, Runnable action) {
        v.setOnTouchListener((view, e) -> {
            switch (e.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    view.setPressed(true);
                    tap(view);
                    action.run();
                    repeater = new Runnable() {
                        @Override public void run() {
                            action.run();
                            handler.postDelayed(this, 50);
                        }
                    };
                    handler.postDelayed(repeater, 400);
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    view.setPressed(false);
                    if (repeater != null) handler.removeCallbacks(repeater);
                    repeater = null;
                    return true;
            }
            return false;
        });
    }

    // ------------------------------------------------------------------ typing

    private void commit(String s) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        ic.commitText(s, 1);
        updateAutoCap();
    }

    private void backspace() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        CharSequence sel = ic.getSelectedText(0);
        if (sel != null && sel.length() > 0) ic.commitText("", 1);
        else sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL);
        updateAutoCap();
    }

    private void enter() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        EditorInfo info = getCurrentInputEditorInfo();
        int action = info.imeOptions & EditorInfo.IME_MASK_ACTION;
        boolean noEnterAction = (info.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0;
        boolean multiLine = (info.inputType & InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0;
        if (!noEnterAction && !multiLine
                && action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
            ic.performEditorAction(action);
        } else {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER);
        }
        updateAutoCap();
    }

    private void onShift() {
        if (capsLock) { capsLock = false; shifted = false; }
        else if (shifted) { capsLock = true; }
        else { shifted = true; }
        render();
    }

    private boolean autoCapWanted() {
        InputConnection ic = getCurrentInputConnection();
        EditorInfo info = getCurrentInputEditorInfo();
        if (ic == null || info == null || info.inputType == InputType.TYPE_NULL) return false;
        return ic.getCursorCapsMode(info.inputType) != 0;
    }

    private void updateAutoCap() {
        if (capsLock || symbols) return;
        boolean want = autoCapWanted();
        if (want != shifted) { shifted = want; render(); }
    }

    // ------------------------------------------------------------------ olde magic

    private void translate(boolean flowery) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;

        CharSequence sel = ic.getSelectedText(0);
        if (sel != null && sel.length() > 0) {
            String original = sel.toString();
            String out = OldeTranslator.translate(original, flowery);
            ic.commitText(out, 1);
            lastOriginal = original;
            lastTranslated = out;
            return;
        }

        String before = str(ic.getTextBeforeCursor(MAX_CHARS, 0));
        String after = str(ic.getTextAfterCursor(MAX_CHARS, 0));
        String full = before + after;
        if (full.trim().isEmpty()) {
            Toast.makeText(this, "Type something first, good gentle!", Toast.LENGTH_SHORT).show();
            return;
        }
        String out = OldeTranslator.translate(full, flowery);
        replaceAll(ic, before.length(), after.length(), out);
        lastOriginal = full;
        lastTranslated = out;
    }

    private void undo() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null || lastTranslated == null) return;
        String before = str(ic.getTextBeforeCursor(MAX_CHARS, 0));
        String after = str(ic.getTextAfterCursor(MAX_CHARS, 0));
        String full = before + after;
        int idx = full.lastIndexOf(lastTranslated);
        if (idx < 0) {
            Toast.makeText(this, "Naught to undo", Toast.LENGTH_SHORT).show();
            return;
        }
        String restored = full.substring(0, idx) + lastOriginal + full.substring(idx + lastTranslated.length());
        replaceAll(ic, before.length(), after.length(), restored);
        lastOriginal = null;
        lastTranslated = null;
    }

    private void replaceAll(InputConnection ic, int beforeLen, int afterLen, String text) {
        ic.beginBatchEdit();
        ic.finishComposingText();
        ic.deleteSurroundingText(beforeLen, afterLen);
        ic.commitText(text, 1);
        ic.endBatchEdit();
    }

    // ------------------------------------------------------------------ helpers

    private static String str(CharSequence cs) { return cs == null ? "" : cs.toString(); }

    private void tap(View v) { v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP); }

    private int dp(float v) { return Math.round(v * getResources().getDisplayMetrics().density); }
}
