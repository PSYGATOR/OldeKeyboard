package com.oldespeak.keyboard;

import android.content.res.Configuration;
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
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/** Samsung (One UI) style keyboard with an Olde English toolbar. */
public class OldeKeyboardService extends InputMethodService {

    // Colours are picked in render() for light / dark mode.
    private int bg, keyColor, keyPressed, specialColor, specialPressed, textColor, hintColor,
            accent, accentPressed, accentText, toolText;

    private static final int MAX_CHARS = 10000;

    private static final String[] LETTER_ROWS = {"qwertyuiop", "asdfghjkl", "zxcvbnm"};
    private static final String NUMBER_HINTS = "1234567890";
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

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        render();
    }

    private void pickColors() {
        boolean dark = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        if (dark) {
            bg = 0xFF111111;
            keyColor = 0xFF353535;
            keyPressed = 0xFF4A4A4A;
            specialColor = 0xFF242424;
            specialPressed = 0xFF3A3A3A;
            textColor = 0xFFF2F2F2;
            hintColor = 0xFF9A9A9A;
            toolText = 0xFFD6D6D6;
        } else {
            bg = 0xFFEDEDF0;
            keyColor = 0xFFFFFFFF;
            keyPressed = 0xFFDADADF;
            specialColor = 0xFFD9DAE0;
            specialPressed = 0xFFC2C3CA;
            textColor = 0xFF1A1A1A;
            hintColor = 0xFF8A8A8F;
            toolText = 0xFF4A4A50;
        }
        accent = 0xFF3E91FF;
        accentPressed = 0xFF2C74D6;
        accentText = 0xFFFFFFFF;
    }

    // ------------------------------------------------------------------ layout

    private void render() {
        if (root == null) return;
        pickColors();
        root.removeAllViews();
        root.setBackgroundColor(bg);
        root.setPadding(dp(4), dp(2), dp(4), dp(6));

        root.addView(toolbar());

        String[] rows = symbols ? SYMBOL_ROWS : LETTER_ROWS;

        // Row 1 (letters show small number hints; long-press types the number)
        LinearLayout r1 = newRow();
        for (int i = 0; i < rows[0].length(); i++) {
            char c = rows[0].charAt(i);
            r1.addView(charKey(c, symbols ? null : String.valueOf(NUMBER_HINTS.charAt(i))));
        }
        root.addView(r1);

        // Row 2
        LinearLayout r2 = newRow();
        if (!symbols) r2.addView(spacer(0.5f));
        for (char c : rows[1].toCharArray()) r2.addView(charKey(c, null));
        if (!symbols) r2.addView(spacer(0.5f));
        root.addView(r2);

        // Row 3
        LinearLayout r3 = newRow();
        if (symbols) {
            View under = charKey('_', null);
            ((LinearLayout.LayoutParams) under.getLayoutParams()).weight = 1.5f;
            r3.addView(under);
        } else {
            boolean on = shifted || capsLock;
            View shift = labelKey(capsLock ? "⇪" : "⇧", 1.5f,
                    on ? keyColor : specialColor, on ? keyPressed : specialPressed,
                    on ? accent : textColor, 20, false);
            shift.setOnClickListener(v -> { tap(v); onShift(); });
            r3.addView(shift);
        }
        for (char c : rows[2].toCharArray()) r3.addView(charKey(c, null));
        View back = labelKey("⌫", 1.5f, specialColor, specialPressed, textColor, 20, false);
        setRepeating(back, this::backspace);
        r3.addView(back);
        root.addView(r3);

        // Row 4
        LinearLayout r4 = newRow();
        View mode = labelKey(symbols ? "ABC" : "!#1", 1.5f, specialColor, specialPressed, textColor, 14, true);
        mode.setOnClickListener(v -> { tap(v); symbols = !symbols; render(); });
        r4.addView(mode);
        r4.addView(charKey(',', null));
        View space = labelKey("English (US)", 5f, keyColor, keyPressed, hintColor, 12, false);
        space.setOnClickListener(v -> { tap(v); commit(" "); });
        r4.addView(space);
        r4.addView(charKey('.', null));
        View enter = labelKey("↵", 1.5f, specialColor, specialPressed, textColor, 20, false);
        enter.setOnClickListener(v -> { tap(v); enter(); });
        r4.addView(enter);
        root.addView(r4);
    }

    /** Samsung-style toolbar strip above the keys, with the Olde buttons. */
    private View toolbar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(46)));
        bar.setPadding(dp(2), 0, dp(2), 0);

        TextView olde = pill("📜  Olde", accent, accentPressed, accentText);
        olde.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
        olde.setOnClickListener(v -> { tap(v); translate(true); });
        bar.addView(olde);

        TextView swap = pill("Swap words", specialColor, specialPressed, textColor);
        swap.setOnClickListener(v -> { tap(v); translate(false); });
        bar.addView(swap);

        View gap = new View(this);
        gap.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1f));
        bar.addView(gap);

        TextView undo = toolIcon("↶");
        undo.setOnClickListener(v -> { tap(v); undo(); });
        bar.addView(undo);

        TextView globe = toolIcon("🌐");
        globe.setOnClickListener(v -> { tap(v); switchToNextInputMethod(false); });
        globe.setOnLongClickListener(v -> {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) imm.showInputMethodPicker();
            return true;
        });
        bar.addView(globe);
        return bar;
    }

    private TextView pill(String label, int color, int pressed, int text) {
        TextView p = new TextView(this);
        p.setText(label);
        p.setTextColor(text);
        p.setTextSize(14);
        p.setGravity(Gravity.CENTER);
        p.setPadding(dp(14), 0, dp(14), 0);
        p.setBackground(states(color, pressed, dp(18)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, dp(34));
        lp.setMargins(dp(3), 0, dp(3), 0);
        p.setLayoutParams(lp);
        return p;
    }

    private TextView toolIcon(String glyph) {
        TextView t = new TextView(this);
        t.setText(glyph);
        t.setTextColor(toolText);
        t.setTextSize(20);
        t.setGravity(Gravity.CENTER);
        t.setBackground(states(0x00000000, specialPressed, dp(18)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(42), dp(38));
        lp.setMargins(dp(2), 0, dp(2), 0);
        t.setLayoutParams(lp);
        return t;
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
        v.setLayoutParams(new LinearLayout.LayoutParams(0, dp(50), weight));
        return v;
    }

    /** A character key; optional small hint in the top-right that long-press types. */
    private View charKey(char c, String hint) {
        boolean letter = Character.isLetter(c);
        String label = String.valueOf(letter && (shifted || capsLock) ? Character.toUpperCase(c) : c);

        FrameLayout k = new FrameLayout(this);
        k.setBackground(states(keyColor, keyPressed, dp(8)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(50), 1f);
        lp.setMargins(dp(2.5f), dp(4), dp(2.5f), dp(4));
        k.setLayoutParams(lp);

        TextView main = new TextView(this);
        main.setText(label);
        main.setTextColor(textColor);
        main.setTextSize(22);
        main.setGravity(Gravity.CENTER);
        k.addView(main, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        if (hint != null) {
            TextView h = new TextView(this);
            h.setText(hint);
            h.setTextColor(hintColor);
            h.setTextSize(10);
            FrameLayout.LayoutParams hp = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.END);
            hp.setMargins(0, dp(2), dp(5), 0);
            k.addView(h, hp);
            k.setOnLongClickListener(v -> { tap(v); commit(hint); return true; });
        }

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

    private View labelKey(String label, float weight, int color, int pressed, int text, int sp, boolean bold) {
        TextView k = new TextView(this);
        k.setText(label);
        k.setTextColor(text);
        k.setTextSize(sp);
        k.setGravity(Gravity.CENTER);
        k.setSingleLine(true);
        if (bold) k.setTypeface(Typeface.DEFAULT_BOLD);
        k.setBackground(states(color, pressed, dp(8)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(50), weight);
        lp.setMargins(dp(2.5f), dp(4), dp(2.5f), dp(4));
        k.setLayoutParams(lp);
        return k;
    }

    private StateListDrawable states(int color, int pressed, int radius) {
        StateListDrawable s = new StateListDrawable();
        s.addState(new int[]{android.R.attr.state_pressed}, rounded(pressed, radius));
        s.addState(new int[]{}, rounded(color, radius));
        return s;
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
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
