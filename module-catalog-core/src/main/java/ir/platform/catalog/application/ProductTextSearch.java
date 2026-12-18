package ir.platform.catalog.application;

import ir.platform.catalog.domain.model.Product;
import ir.platform.shared.kernel.text.PersianTextNormalizer;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class ProductTextSearch {

    private static final Set<String> STOP_WORDS = Set.of(
            "از", "به", "با", "در", "که", "را", "برای", "یک", "و", "یا", "این", "آن",
            "میخوام", "میخواهم", "بده", "بدهید", "نشان", "لطفا", "لطفاً", "دنبال",
            "چی", "چیزی", "چند", "همه", "بهترین", "ارزان", "ارزانترین", "گران");

    private ProductTextSearch() {
    }

    public static List<String> tokenize(String query) {
        String normalized = PersianTextNormalizer.normalize(query);
        if (normalized == null || normalized.isBlank()) {
            return List.of();
        }
        List<String> tokens = new ArrayList<>();
        for (String raw : normalized.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+")) {
            String token = raw.trim();
            if (token.length() < 2 || STOP_WORDS.contains(token)) {
                continue;
            }
            if (!tokens.contains(token)) {
                tokens.add(token);
            }
        }
        return tokens;
    }

    public static int score(Product product, List<String> tokens) {
        if (tokens.isEmpty()) {
            return 0;
        }
        String haystack = buildHaystack(product);
        int score = 0;
        for (String token : tokens) {
            if (matchesToken(haystack, token)) {
                score++;
            }
        }
        return score;
    }

    public static boolean matchesAll(Product product, List<String> tokens) {
        if (tokens.isEmpty()) {
            return true;
        }
        return score(product, tokens) == tokens.size();
    }

    private static String buildHaystack(Product product) {
        StringBuilder builder = new StringBuilder();
        builder.append(PersianTextNormalizer.normalize(product.getTitle() == null ? "" : product.getTitle()));
        builder.append(' ');
        builder.append(PersianTextNormalizer.normalize(product.getDescription() == null ? "" : product.getDescription()));
        builder.append(' ');
        builder.append(product.getSlug() == null ? "" : product.getSlug().toLowerCase(Locale.ROOT));
        return builder.toString().toLowerCase(Locale.ROOT);
    }

    private static boolean matchesToken(String haystack, String token) {
        if (haystack.contains(token)) {
            return true;
        }
        for (String synonym : synonyms(token)) {
            if (haystack.contains(synonym)) {
                return true;
            }
        }
        if (token.contains("مرد")) {
            return haystack.contains("men") || haystack.contains("مرد");
        }
        if (token.contains("زن")) {
            return haystack.contains("women") || haystack.contains("زن");
        }
        if (token.contains("بچ") || token.contains("کودک")) {
            return haystack.contains("kids") || haystack.contains("کودک") || haystack.contains("بچ");
        }
        return false;
    }

    private static List<String> synonyms(String token) {
        List<String> result = new ArrayList<>();
        if (token.contains("شلوار")) {
            result.add("پانتالون");
        }
        if (token.contains("تیشرت") || token.contains("تی‌شرت")) {
            result.add("tshirt");
            result.add("تیشرت");
        }
        if (token.contains("پیراهن")) {
            result.add("shirt");
        }
        if (token.contains("کفش")) {
            result.add("shoe");
        }
        if (token.contains("کت") || token.contains("مانتو")) {
            result.add("coat");
        }
        return result;
    }
}