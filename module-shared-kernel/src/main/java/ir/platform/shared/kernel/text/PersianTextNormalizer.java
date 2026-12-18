package ir.platform.shared.kernel.text;

public final class PersianTextNormalizer {

    private PersianTextNormalizer() {
    }

    public static String normalize(String input) {
        if (input == null) {
            return null;
        }
        String value = input
                .replace('\u064A', '\u06CC')
                .replace('\u0649', '\u06CC')
                .replace('\u0643', '\u06A9')
                .replace('\u0629', '\u0647')
                .replace('\u0623', '\u0627')
                .replace('\u0625', '\u0627')
                .replace('\u0622', '\u0627')
                .replace('\u0624', '\u0648')
                .replace('\u0626', '\u06CC')
                .replace("\u200C", "")
                .replaceAll("[\u064B-\u0652\u0670]", "");
        return value.trim().replaceAll("\\s+", " ");
    }
}
