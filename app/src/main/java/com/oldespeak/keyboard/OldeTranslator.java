package com.oldespeak.keyboard;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Turns modern English into flowery "olde" English. Works offline, no AI needed. */
public final class OldeTranslator {

    private OldeTranslator() {}

    private static final String NOT_WORD_BEFORE = "(?<![A-Za-z'])";
    private static final String NOT_WORD_AFTER = "(?![A-Za-z'])";

    // ---- 1. Multi-word phrases and contractions (applied in order) ----
    private static final String[][] PHRASES = {
            {"i don't know", "I know not"},
            {"i dont know", "I know not"},
            {"i do not know", "I know not"},
            {"idk", "I know not"},
            {"don't you", "dost thou not"},
            {"how are you", "how dost thou fare"},
            {"how r u", "how dost thou fare"},
            {"what's up", "what news"},
            {"whats up", "what news"},
            {"what is up", "what news"},
            {"wassup", "what news"},
            {"what are you doing", "what dost thou do"},
            {"wyd", "what dost thou do"},
            {"so much", "most dearly"},
            {"shut up", "hold thy tongue"},
            {"be right back", "I shall return anon"},
            {"brb", "I shall return anon"},
            {"oh my god", "by my troth"},
            {"oh my gosh", "by my troth"},
            {"omg", "by my troth"},
            {"let's go", "let us away"},
            {"lets go", "let us away"},
            {"good morning", "good morrow"},
            {"good evening", "good e'en"},
            {"i think", "methinks"},
            {"no one", "none"},
            {"of course", "aye, verily"},
            {"come here", "come hither"},
            {"go away", "begone"},
            {"over there", "yonder"},
            {"right now", "forthwith"},
            {"a lot", "a great deal"},
            {"are you", "art thou"},
            {"r u", "art thou"},
            {"were you", "wert thou"},
            {"do you", "dost thou"},
            {"did you", "didst thou"},
            {"have you", "hast thou"},
            {"will you", "wilt thou"},
            {"can you", "canst thou"},
            {"could you", "couldst thou"},
            {"would you", "wouldst thou"},
            {"should you", "shouldst thou"},
            {"you're", "thou art"},
            {"youre", "thou art"},
            {"you've", "thou hast"},
            {"you'll", "thou wilt"},
            {"you'd", "thou wouldst"},
            {"it's", "'tis"},
            {"it is", "'tis"},
            {"it was", "'twas"},
            {"i'm", "I am"},
            {"im", "I am"},
            {"doesn't", "doth not"},
            {"doesnt", "doth not"},
            {"don't", "do not"},
            {"dont", "do not"},
            {"didn't", "did not"},
            {"didnt", "did not"},
            {"can't", "cannot"},
            {"cant", "cannot"},
            {"won't", "shall not"},
            {"wont", "shall not"},
            {"isn't", "is not"},
            {"aren't", "are not"},
            {"wasn't", "was not"},
            {"i've", "I have"},
            {"i'll", "I shall"},
            {"i'd", "I would"},
            {"let's", "let us"},
            {"that's", "that is"},
            {"what's", "what is"},
            {"there's", "there is"},
            {"gonna", "going to"},
            {"wanna", "wish to"},
            {"gotta", "must"},
    };

    // ---- 2. Single words ----
    private static final Map<String, String> WORDS = new HashMap<>();
    static {
        put("hello", "good morrow");
        put("hi", "hail");
        put("hiya", "hail");
        put("hey", "hark");
        put("yes", "aye"); put("yeah", "aye"); put("yep", "aye"); put("yup", "aye");
        put("no", "nay"); put("nope", "nay"); put("nah", "nay");
        put("ok", "very well"); put("okay", "very well"); put("k", "very well");
        put("bye", "fare thee well"); put("goodbye", "fare thee well"); put("cya", "fare thee well");
        put("please", "prithee"); put("pls", "prithee"); put("plz", "prithee");
        put("sorry", "pardon me");
        put("thanks", "many thanks"); put("thx", "many thanks"); put("ty", "many thanks");
        put("maybe", "perchance"); put("perhaps", "perchance");
        put("really", "verily"); put("truly", "verily");
        put("very", "most");
        put("why", "wherefore");
        put("before", "ere");
        put("soon", "anon");
        put("often", "oft");
        put("nothing", "naught");
        put("anything", "aught");
        put("nobody", "none");
        put("bro", "good sir"); put("dude", "good sir"); put("bruh", "good sir");
        put("guys", "good gentles");
        put("girl", "maiden"); put("boy", "lad"); put("kid", "youngling"); put("kids", "younglings");
        put("mom", "mother"); put("mum", "mother"); put("dad", "father");
        put("money", "coin");
        put("food", "victuals");
        put("stupid", "addle-pated"); put("dumb", "addle-pated");
        put("idiot", "knave"); put("loser", "knave"); put("noob", "base-born knave");
        put("awesome", "most splendid"); put("cool", "most splendid");
        put("amazing", "most wondrous"); put("lit", "most splendid");
        put("great", "wondrous");
        put("bad", "foul");
        put("wow", "zounds");
        put("lol", "ha, 'tis most droll"); put("lmao", "ha, 'tis most droll");
        put("btw", "by the by");
        put("tbh", "in good faith");
        put("fr", "in sooth");
        put("rn", "forthwith");
        put("ur", "thy");
        put("yours", "thine");
        put("yourself", "thyself");
        put("kill", "slay"); put("killed", "slew");
        put("die", "perish"); put("died", "perished");
        put("enemy", "foe"); put("enemies", "foes");
        put("quickly", "with haste"); put("fast", "with haste");
        put("annoying", "most vexing");
        put("angry", "wroth"); put("mad", "wroth");
        put("happy", "merry");
        put("sad", "woeful");
        put("tired", "weary");
        put("scared", "affeared"); put("afraid", "affeared");
        put("beautiful", "fair"); put("pretty", "fair");
        put("ugly", "ill-favoured");
        put("hate", "loathe");
        put("does", "doth");
        put("has", "hath");
        put("goes", "goeth");
        put("says", "saith");
        put("house", "abode");
        put("sup", "what news");
    }
    private static void put(String k, String v) { WORDS.put(k, v); }

    /** Words after which "you" becomes "thee" (object) instead of "thou" (subject). */
    private static final Set<String> THEE_AFTER = new HashSet<>(Arrays.asList(
            "to", "for", "with", "at", "from", "of", "by", "about", "love", "see", "saw", "tell",
            "told", "thank", "miss", "hate", "loathe", "know", "help", "give", "gave", "ask",
            "asked", "call", "called", "like", "need", "want", "beat", "kill", "slay", "hear",
            "heard", "meet", "met", "bless", "show", "find", "found", "get", "got", "make", "made",
            "let", "without", "against", "upon", "unto", "than", "behind", "beside", "under",
            "over", "near", "after", "ere", "before", "pay", "paid", "follow", "trust", "believe",
            "remember", "forgive", "teach", "send", "sent", "bring", "brought", "invite"));

    // ---- 3. Verbs after "thou" ----
    private static final Map<String, String> THOU_VERBS = new HashMap<>();
    static {
        String[][] v = {
                {"are", "art"}, {"is", "art"}, {"were", "wert"}, {"was", "wast"}, {"have", "hast"},
                {"has", "hast"}, {"hath", "hast"}, {"do", "dost"}, {"does", "dost"}, {"doth", "dost"},
                {"did", "didst"}, {"will", "wilt"}, {"shall", "shalt"}, {"can", "canst"},
                {"could", "couldst"}, {"would", "wouldst"}, {"should", "shouldst"}, {"may", "mayst"},
                {"know", "knowest"}, {"think", "thinkest"}, {"love", "lovest"}, {"see", "seest"},
                {"want", "wantest"}, {"need", "needest"}, {"like", "likest"}, {"say", "sayest"},
                {"go", "goest"}, {"make", "makest"}, {"play", "playest"}, {"hate", "hatest"},
                {"loathe", "loathest"}, {"get", "gettest"}, {"take", "takest"}, {"speak", "speakest"},
                {"come", "comest"}, {"feel", "feelest"}, {"look", "lookest"}, {"mean", "meanest"},
                {"talk", "talkest"}, {"seem", "seemest"}, {"win", "winnest"}, {"lose", "losest"},
                {"stream", "streamest"}, {"watch", "watchest"}, {"believe", "believest"},
        };
        for (String[] p : v) THOU_VERBS.put(p[0], p[1]);
    }

    private static final Set<String> NOT_VERBS_ENDING_IN_S = new HashSet<>(Arrays.asList(
            "is", "was", "has", "hath", "doth", "goeth", "saith", "always", "its", "this", "thus",
            "yes", "less", "us", "his", "perhaps", "sometimes", "as", "plus", "across", "unless",
            "nevertheless", "ours", "yours", "hers", "theirs", "chaos", "bus", "gas", "class",
            "boss", "glass", "grass", "cross", "dress", "miss", "kiss", "pass", "less"));

    // ---- 4. Flourishes that make sentences long and dramatic ----
    private static final String[] OPENERS = {
            "Hark!", "Lo!", "Forsooth!", "Verily!", "Hear me!", "By my troth!", "Gadzooks!",
            "Prithee, attend!", "O gentle soul!", "Mark my words!"};
    private static final String[] STATEMENT_CLOSERS = {
            ", upon mine honour.", ", I do most solemnly declare.",
            ", as surely as the sun doth rise.", ", and so I bid thee heed my words.",
            ", for such is the will of fate.", ", I swear it by the stars above.",
            ", and let none gainsay it.", ", as the bards of old would sing."};
    private static final String[] QUESTION_CLOSERS = {
            ", pray tell?", ", I beseech thee, answer true?", ", wouldst thou tell me?",
            ", I prithee speak?", ", or am I deceived?"};
    private static final String[] EXCLAIM_CLOSERS = {
            ", by my troth!", ", huzzah!", ", hear me well!", ", upon my very soul!",
            ", by all the saints!"};

    private static final List<Pattern> PHRASE_PATTERNS = new ArrayList<>();
    static {
        for (String[] p : PHRASES) {
            StringBuilder sb = new StringBuilder(NOT_WORD_BEFORE);
            String[] parts = p[0].split(" ");
            for (int i = 0; i < parts.length; i++) {
                if (i > 0) sb.append("[ \\t]+");
                sb.append(Pattern.quote(parts[i]));
            }
            sb.append(NOT_WORD_AFTER);
            PHRASE_PATTERNS.add(Pattern.compile(sb.toString(), Pattern.CASE_INSENSITIVE));
        }
    }

    private static final Pattern WORD = Pattern.compile("[A-Za-z']+");
    private static final Pattern THOU_VERB = Pattern.compile("\\b(thou)([ \\t]+)([A-Za-z]+)\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern THIRD_PERSON = Pattern.compile(
            "\\b(he|she|it|who|everyone|everybody|someone|somebody|nobody|none)([ \\t]+)([A-Za-z]+s)\\b",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern ALREADY_DRAMATIC = Pattern.compile(
            "^(hark|hail|lo|zounds|verily|forsooth|by my troth|good morrow|good e'en|prithee)\\b",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern LONE_I = Pattern.compile("(?<![A-Za-z'])i(?![A-Za-z])");

    private static final Random RANDOM = new Random();

    /**
     * @param flowery true = add dramatic openers/closers to every sentence (long and fancy),
     *                false = just swap the words.
     */
    public static String translate(String input, boolean flowery) {
        return translate(input, flowery, RANDOM);
    }

    public static String translate(String input, boolean flowery, Random rnd) {
        if (input == null || input.trim().isEmpty()) return input;
        String t = input.replace('’', '\'').replace('‘', '\'');

        for (int i = 0; i < PHRASES.length; i++) t = replaceKeepingCase(t, PHRASE_PATTERNS.get(i), PHRASES[i][1]);
        t = swapWords(t);
        t = conjugateThou(t);
        t = conjugateThirdPerson(t);
        t = LONE_I.matcher(t).replaceAll("I");
        if (flowery) t = flourish(t, rnd);
        return capitalizeSentences(t);
    }

    private static String replaceKeepingCase(String text, Pattern p, String replacement) {
        Matcher m = p.matcher(text);
        StringBuffer sb = new StringBuffer();
        while (m.find()) m.appendReplacement(sb, Matcher.quoteReplacement(matchCase(m.group(), replacement)));
        m.appendTail(sb);
        return sb.toString();
    }

    private static String swapWords(String text) {
        Matcher m = WORD.matcher(text);
        List<int[]> spans = new ArrayList<>();
        while (m.find()) spans.add(new int[]{m.start(), m.end()});

        // First pass: plain swaps (so "my"/"your" can look at the already-swapped next word).
        String[] reps = new String[spans.size()];
        String prev = "";
        for (int i = 0; i < spans.size(); i++) {
            String word = text.substring(spans.get(i)[0], spans.get(i)[1]);
            String lower = word.toLowerCase();
            String rep = null;
            if (lower.equals("you") || lower.equals("u") || lower.equals("ya")) {
                rep = THEE_AFTER.contains(prev) ? "thee" : "thou";
            } else if (lower.equals("yall") || lower.equals("y'all")) {
                rep = "all of ye";
            } else if (WORDS.containsKey(lower)) {
                rep = WORDS.get(lower);
            }
            reps[i] = rep == null ? word : matchCase(word, rep);
            prev = lower;
        }
        // Second pass: my -> mine, your -> thine before a vowel sound.
        for (int i = 0; i < spans.size(); i++) {
            String word = text.substring(spans.get(i)[0], spans.get(i)[1]);
            String lower = word.toLowerCase();
            if (!lower.equals("my") && !lower.equals("your")) continue;
            String next = i + 1 < reps.length ? reps[i + 1].toLowerCase() : "";
            boolean nextVowel = !next.isEmpty() && "aeiouh".indexOf(next.charAt(0)) >= 0 && !next.startsWith("u");
            String rep = lower.equals("my") ? (nextVowel ? "mine" : "my") : (nextVowel ? "thine" : "thy");
            reps[i] = matchCase(word, rep);
        }

        StringBuilder out = new StringBuilder();
        int last = 0;
        for (int i = 0; i < spans.size(); i++) {
            out.append(text, last, spans.get(i)[0]).append(reps[i]);
            last = spans.get(i)[1];
        }
        out.append(text.substring(last));
        return out.toString();
    }

    private static String conjugateThou(String text) {
        Matcher m = THOU_VERB.matcher(text);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            String verb = m.group(3);
            String rep = THOU_VERBS.get(verb.toLowerCase());
            String result = m.group(1) + m.group(2) + (rep == null ? verb : matchCase(verb, rep));
            m.appendReplacement(sb, Matcher.quoteReplacement(result));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private static String conjugateThirdPerson(String text) {
        Matcher m = THIRD_PERSON.matcher(text);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            String verb = m.group(3);
            String lower = verb.toLowerCase();
            String rep = verb;
            if (!NOT_VERBS_ENDING_IN_S.contains(lower) && lower.length() > 3 && !lower.endsWith("ss")
                    && !lower.endsWith("us") && !lower.endsWith("eth")) {
                String stem;
                if (lower.endsWith("ies")) stem = lower.substring(0, lower.length() - 3) + "i";
                else if (lower.matches(".*(ches|shes|sses|xes|zes)")) stem = lower.substring(0, lower.length() - 2);
                else stem = lower.substring(0, lower.length() - 1);
                if (stem.endsWith("e")) stem = stem.substring(0, stem.length() - 1);
                rep = matchCase(verb, stem + "eth");
            }
            m.appendReplacement(sb, Matcher.quoteReplacement(m.group(1) + m.group(2) + rep));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private static String flourish(String text, Random rnd) {
        String[] lines = text.split("\n", -1);
        StringBuilder out = new StringBuilder();
        for (int li = 0; li < lines.length; li++) {
            if (li > 0) out.append('\n');
            String line = lines[li];
            if (line.trim().isEmpty()) { out.append(line); continue; }
            String[] sentences = line.trim().split("(?<=[.!?])\\s+");
            for (int si = 0; si < sentences.length; si++) {
                String s = sentences[si].trim();
                if (si > 0) out.append(' ');
                if (!hasLetter(s)) { out.append(s); continue; }
                char end = s.charAt(s.length() - 1);
                char punct = (end == '.' || end == '!' || end == '?') ? end : '.';
                String body = s.replaceAll("[\\s.!?,]+$", "");
                String closer = punct == '?' ? pick(QUESTION_CLOSERS, rnd)
                        : punct == '!' ? pick(EXCLAIM_CLOSERS, rnd) : pick(STATEMENT_CLOSERS, rnd);
                if (!ALREADY_DRAMATIC.matcher(body).find()) out.append(pick(OPENERS, rnd)).append(' ');
                out.append(capitalizeFirst(body)).append(closer);
            }
        }
        return out.toString();
    }

    private static String capitalizeSentences(String text) {
        StringBuilder sb = new StringBuilder(text);
        boolean capNext = true;
        for (int i = 0; i < sb.length(); i++) {
            char c = sb.charAt(i);
            if (Character.isLetter(c)) {
                if (capNext) sb.setCharAt(i, Character.toUpperCase(c));
                capNext = false;
            } else if (c == '.' || c == '!' || c == '?' || c == '\n') {
                capNext = true;
            }
        }
        return sb.toString();
    }

    private static String matchCase(String original, String replacement) {
        boolean hasLetters = hasLetter(original);
        String letters = original.replaceAll("[^A-Za-z]", "");
        if (hasLetters && letters.length() > 1 && letters.equals(letters.toUpperCase())) return replacement.toUpperCase();
        int firstLetter = firstLetterIndex(original);
        if (firstLetter >= 0 && Character.isUpperCase(original.charAt(firstLetter))) return capitalizeFirst(replacement);
        return replacement;
    }

    private static String capitalizeFirst(String s) {
        int i = firstLetterIndex(s);
        if (i < 0) return s;
        return s.substring(0, i) + Character.toUpperCase(s.charAt(i)) + s.substring(i + 1);
    }

    private static int firstLetterIndex(String s) {
        for (int i = 0; i < s.length(); i++) if (Character.isLetter(s.charAt(i))) return i;
        return -1;
    }

    private static boolean hasLetter(String s) { return firstLetterIndex(s) >= 0; }

    private static String pick(String[] arr, Random rnd) { return arr[rnd.nextInt(arr.length)]; }
}
