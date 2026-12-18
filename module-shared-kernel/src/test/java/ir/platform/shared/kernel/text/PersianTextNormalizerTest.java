package ir.platform.shared.kernel.text;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PersianTextNormalizerTest {

    @Test
    void unifiesArabicAndPersianCharacters() {
        assertThat(PersianTextNormalizer.normalize("تي‌شرت كتان")).isEqualTo("تیشرت کتان");
    }

    @Test
    void removesDiacriticsAndCollapsesWhitespace() {
        assertThat(PersianTextNormalizer.normalize("  تِشـرت   نَخی  ")).isEqualTo("تشـرت نخی");
    }

    @Test
    void keepsNullAndBlankInputsStable() {
        assertThat(PersianTextNormalizer.normalize(null)).isNull();
        assertThat(PersianTextNormalizer.normalize("   ")).isEmpty();
    }
}
