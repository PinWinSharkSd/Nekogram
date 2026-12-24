package tw.nekomimi.nekogram.ultro;

import java.util.ArrayList;

/**
 * MOD BY @ULTRO_N - splits a message into its words, keeping each word's character offsets in the
 * original text.
 *
 * The offsets matter: a reply quotes a range of characters, not a copy of the string, so quoting by
 * offset keeps Arabic and mixed right-to-left text correct instead of turning it around. Keeping
 * the offsets here also means a repeated word is quoted where the reader tapped, not at its first
 * appearance.
 */
public final class UltroWordReply {

    public static final int MAX_WORDS = 40;

    public static final class Word {
        public final String text;
        public final int start;
        public final int end;

        Word(String text, int start, int end) {
            this.text = text;
            this.start = start;
            this.end = end;
        }

        @Override
        public String toString() {
            return text + "@" + start + "-" + end;
        }
    }

    private UltroWordReply() {
    }

    /**
     * Words in the order they appear, at most {@link #MAX_WORDS}. A word repeated later in the
     * message is listed once, at its first position.
     */
    public static ArrayList<Word> split(String text) {
        final ArrayList<Word> words = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            return words;
        }
        int index = 0;
        final int length = text.length();
        while (index < length && words.size() < MAX_WORDS) {
            while (index < length && Character.isWhitespace(text.charAt(index))) {
                index++;
            }
            final int start = index;
            while (index < length && !Character.isWhitespace(text.charAt(index))) {
                index++;
            }
            if (index > start) {
                final String word = text.substring(start, index);
                boolean seen = false;
                for (int i = 0; i < words.size(); i++) {
                    if (words.get(i).text.equals(word)) {
                        seen = true;
                        break;
                    }
                }
                if (!seen) {
                    words.add(new Word(word, start, index));
                }
            }
        }
        return words;
    }

    /** The words as plain strings, in the same order, for a menu or a list. */
    public static CharSequence[] labels(ArrayList<Word> words) {
        final CharSequence[] out = new CharSequence[words.size()];
        for (int i = 0; i < words.size(); i++) {
            out[i] = words.get(i).text;
        }
        return out;
    }
}
