package cn.mszlu.learning.http;

/** Reject UTF-16 surrogate halves while preserving valid pairs such as emoji. */
final class UnicodeText {
    private UnicodeText() {}

    static boolean isWellFormed(String value) {
        for (int index = 0; index < value.length(); index++) {
            char current = value.charAt(index);
            if (Character.isHighSurrogate(current)) {
                if (index + 1 >= value.length() || !Character.isLowSurrogate(value.charAt(index + 1))) {
                    return false;
                }
                index++;
            } else if (Character.isLowSurrogate(current)) {
                return false;
            }
        }
        return true;
    }
}
