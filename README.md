# 📜 Olde Keyboard

An Android keyboard that rewrites what you type into long, fancy olde English.
Works offline. No AI or internet needed.

    "hey bro what's up, are you coming to my stream tonight?"
    → "Hark good sir what news, art thou coming to my stream tonight, pray tell?"

## Build & install
1. Unzip, then in Android Studio: **File → Open** and pick the `OldeKeyboard` folder.
   Let Gradle sync. If it asks to set up the Gradle wrapper, say yes.
2. Plug in your phone with USB debugging on, then press **Run ▶**.
   (Or **Build → Build App Bundle(s) / APK(s) → Build APK(s)** and install the APK.)
3. Open the **Olde Keyboard** app and tap:
   - **1. Enable Olde Keyboard**, then toggle it on. Android shows a scary
     "this keyboard can collect everything you type" warning. It shows that for every
     keyboard. This one has no internet permission, so it can't send anything anywhere.
   - **2. Switch to Olde Keyboard**

## Using it
- Type normally, then tap **📜 Olde** in the toolbar to rewrite the whole text box.
- **Swap words** (next to it) only swaps the words, without the dramatic extras.
- **Select some text** first to translate only that part.
- **↶** puts your original text back.
- **🌐** switches back to your normal keyboard (long-press to pick one).
- Long-press the top letter row for numbers. Follows your phone's light/dark mode.
- Tap **⇧** once for one capital letter, or twice for caps lock.

## Using it with Samsung Keyboard (or any keyboard)
Select some text, then pick **Speak Olde** or **Olde: swap words** from the menu that pops up
(next to Copy and Paste; tap ⋮ for more options if you don't see it). The selected text gets
replaced. In places you can't edit, it copies the olde version instead.

## Backups that work everywhere
- **Share menu:** select text → Share → **Speak Olde (copy)** → paste.
- **Quick Settings tile:** copy text → swipe down → tap **Speak Olde** → paste.
  Add the tile by swiping down twice and tapping the pencil / Edit buttons.

## Customising
All the word swaps live in `app/src/main/java/com/oldespeak/keyboard/OldeTranslator.java`:
- `PHRASES`: multi-word swaps like "i don't know" → "I know not"
- `WORDS`: single words like "hello" → "good morrow"
- `OPENERS` / `STATEMENT_CLOSERS` / `QUESTION_CLOSERS` / `EXCLAIM_CLOSERS`: the dramatic
  bits added to each sentence

Add your own lines and press Run again.
