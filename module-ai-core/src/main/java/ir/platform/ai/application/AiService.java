package ir.platform.ai.application;

import ir.platform.ai.contracts.dto.AdContentRequest;
import ir.platform.ai.contracts.dto.AdContentResponse;
import ir.platform.ai.contracts.dto.AiStatusResponse;
import ir.platform.ai.contracts.dto.CandidateProduct;
import ir.platform.ai.contracts.dto.ChatRequest;
import ir.platform.ai.contracts.dto.ChatResponse;
import ir.platform.ai.contracts.dto.GenerateDescriptionRequest;
import ir.platform.ai.contracts.dto.OutfitItem;
import ir.platform.ai.contracts.dto.OutfitRequest;
import ir.platform.ai.contracts.dto.OutfitResponse;
import ir.platform.ai.contracts.dto.ProductSearchRequest;
import ir.platform.ai.contracts.dto.ProductSearchResponse;
import ir.platform.ai.contracts.dto.RecommendRequest;
import ir.platform.ai.contracts.dto.RecommendResponse;
import ir.platform.ai.contracts.dto.SimilarProductsRequest;
import ir.platform.ai.contracts.dto.SimilarProductsResponse;
import ir.platform.ai.contracts.dto.SizeSuggestionRequest;
import ir.platform.ai.contracts.dto.SizeSuggestionResponse;
import ir.platform.ai.contracts.dto.SummarizeReviewsRequest;
import ir.platform.ai.contracts.dto.StyleSet;
import ir.platform.ai.contracts.dto.StyleSetItem;
import ir.platform.ai.contracts.dto.StyleSetRequest;
import ir.platform.ai.contracts.dto.StyleSetResponse;
import ir.platform.ai.contracts.dto.WeatherOutfitRequest;
import ir.platform.ai.contracts.dto.WeatherOutfitResponse;
import ir.platform.ai.contracts.dto.TextResponse;
import ir.platform.ai.contracts.dto.TryOnRequest;
import ir.platform.ai.contracts.dto.TryOnResponse;
import ir.platform.catalog.contracts.dto.ProductSummary;
import ir.platform.catalog.contracts.port.CatalogSearchPort;
import ir.platform.shared.kernel.i18n.Messages;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AiService {

    private static final java.util.Set<String> STOP_WORDS = java.util.Set.of(
            "از", "به", "با", "در", "که", "را", "برای", "آیا", "دارید", "دارم", "داره", "هست", "هستید",
            "می‌شود", "میشه", "چه", "چطور", "چگونه", "من", "تو", "شما", "این", "آن", "یک", "تا", "هم",
            "یا", "ولی", "و", "است", "بود", "کرد", "کن", "کنید", "می‌خواهم", "میخوام", "لطفا", "سلام",
            "ممنون", "خیلی", "چند", "کدام", "کجا", "چرا", "کی", "الان", "الآن", "همین", "دیگر", "بهترین",
            "ارزان", "گران", "قیمت", "چقدر", "هزینه");

    private final OllamaClient ollamaClient;
    private final LlmChatClient llmChatClient;
    private final ImageGenerationClient imageGenerationClient;
    private final CatalogSearchPort catalogSearchPort;
    private final RerankClient rerankClient;

    public AiService(OllamaClient ollamaClient,
                     LlmChatClient llmChatClient,
                     ImageGenerationClient imageGenerationClient,
                     CatalogSearchPort catalogSearchPort,
                     RerankClient rerankClient) {
        this.ollamaClient = ollamaClient;
        this.llmChatClient = llmChatClient;
        this.imageGenerationClient = imageGenerationClient;
        this.catalogSearchPort = catalogSearchPort;
        this.rerankClient = rerankClient;
    }

    public AiStatusResponse status() {
        boolean llm = llmChatClient.isConfigured();
        boolean local = ollamaClient.isReachable();
        boolean image = imageGenerationClient.isConfigured();
        boolean rerank = rerankClient.isConfigured();
        String model = llm ? llmChatClient.getModel() : ollamaClient.getModel();
        String mode = llm ? "cloud" : (local ? "local" : "fallback");
        return new AiStatusResponse(llm, image, local, rerank, model, rerankClient.getModel(), mode);
    }

    public TextResponse generateDescription(GenerateDescriptionRequest request) {
        String attributes = request.attributes() == null ? "" :
                request.attributes().entrySet().stream()
                        .map(entry -> entry.getKey() + ": " + entry.getValue())
                        .collect(Collectors.joining(", "));
        String tone = request.tone() == null ? Messages.get("ai.description.tone.default") : request.tone();
        String prompt = Messages.get("ai.description.prompt", tone, request.productTitle(), attributes);
        String generated = ollamaClient.generate(prompt);
        if (generated == null || generated.isBlank()) {
            generated = Messages.get("ai.description.fallback", request.productTitle(), attributes);
        }
        return new TextResponse(generated);
    }

    public TextResponse summarizeReviews(SummarizeReviewsRequest request) {
        String joined = String.join("\n- ", request.reviews());
        String prompt = Messages.get("ai.summarize.prompt", joined);
        String generated = ollamaClient.generate(prompt);
        if (generated == null || generated.isBlank()) {
            generated = Messages.get("ai.summarize.fallback", request.reviews().size());
        }
        return new TextResponse(generated);
    }

    public RecommendResponse recommend(RecommendRequest request) {
        String viewed = request.viewedSkus() == null ? "" : String.join(", ", request.viewedSkus());
        String category = request.category() == null ? Messages.get("ai.recommend.category.default") : request.category();
        String prompt = Messages.get("ai.recommend.prompt", viewed, category);
        String generated = ollamaClient.generate(prompt);
        List<String> suggestions = request.viewedSkus() == null ? List.of() : request.viewedSkus();
        String rationale = generated == null || generated.isBlank()
                ? Messages.get("ai.recommend.rationale")
                : generated;
        return new RecommendResponse(suggestions, rationale);
    }

    public SizeSuggestionResponse suggestSize(SizeSuggestionRequest request) {
        String size = estimateSize(request);
        String prompt = Messages.get("ai.size.prompt", request.heightCm(), request.weightKg(),
                request.chestCm(), request.waistCm(), request.brand());
        String generated = ollamaClient.generate(prompt);
        return new SizeSuggestionResponse(size, 0.7,
                generated == null || generated.isBlank()
                        ? Messages.get("ai.size.rationale")
                        : generated);
    }

    public ChatResponse chat(ChatRequest request) {
        String llmAnswer = llmChatClient.chat(buildAssistantSystem(request) + storeKnowledge() + productContext(request),
                buildConversation(request));
        if (llmAnswer != null && !llmAnswer.isBlank()) {
            return new ChatResponse(llmAnswer);
        }
        String question = request.question() == null ? "" : request.question().trim();
        String product = request.productTitle() == null ? Messages.get("ai.chat.product.default") : request.productTitle();
        String description = request.productDescription() == null ? "" : request.productDescription();
        String history = request.history() == null || request.history().isEmpty()
                ? ""
                : String.join("\n", request.history());
        String prompt = Messages.get("ai.chat.prompt", product, description)
                + (history.isBlank() ? "" : Messages.get("ai.chat.history", history))
                + Messages.get("ai.chat.question", question);
        String generated = ollamaClient.isReachable() ? ollamaClient.generate(prompt) : null;
        if (generated == null || generated.isBlank()) {
            boolean hasProduct = request.productTitle() != null && !request.productTitle().isBlank();
            generated = hasProduct
                    ? fallbackChat(question, product, description)
                    : welcomeAnswer(question);
            generated = generated + productSuggestions(question);
        }
        return new ChatResponse(generated);
    }

    public OutfitResponse suggestOutfit(OutfitRequest request) {
        String gender = request.gender() == null ? Messages.get("ai.outfit.gender.default") : request.gender();
        String occasion = request.occasion() == null ? Messages.get("ai.outfit.occasion.default") : request.occasion();
        String colors = request.preferredColors() == null || request.preferredColors().isEmpty()
                ? Messages.get("ai.outfit.colors.default")
                : String.join("، ", request.preferredColors());
        String budget = request.budgetToman() == null
                ? Messages.get("ai.outfit.budget.default")
                : Messages.get("ai.outfit.budget.amount", request.budgetToman());
        String prompt = Messages.get("ai.outfit.prompt", gender, occasion, budget, colors);
        String generated = ollamaClient.generate(prompt);
        List<OutfitItem> items = fallbackOutfitItems(request);
        String rationale = generated == null || generated.isBlank()
                ? Messages.get("ai.outfit.rationale")
                : generated;
        return new OutfitResponse(items, rationale);
    }

    public AdContentResponse generateAdContent(AdContentRequest request) {
        String product = request.productTitle() == null ? Messages.get("ai.ad.product.default") : request.productTitle();
        String channel = request.channel() == null ? Messages.get("ai.ad.channel.default") : request.channel();
        String tone = request.tone() == null ? Messages.get("ai.ad.tone.default") : request.tone();
        String prompt = Messages.get("ai.ad.prompt", product, channel, tone);
        String generated = ollamaClient.generate(prompt);
        if (generated == null || generated.isBlank()) {
            return new AdContentResponse(
                    Messages.get("ai.ad.fallback.headline", product),
                    Messages.get("ai.ad.fallback.body", product),
                    List.of(Messages.get("ai.ad.hashtag.general"), Messages.get("ai.ad.hashtag.iranian"),
                            "#" + channel.replaceAll("\\s+", "_"), Messages.get("ai.ad.hashtag.online")));
        }
        String headline = Messages.get("ai.ad.headline", product);
        return new AdContentResponse(headline, generated,
                List.of(Messages.get("ai.ad.hashtag.general"), Messages.get("ai.ad.hashtag.iranian"),
                        "#" + channel.replaceAll("\\s+", "_")));
    }

    public StyleSetResponse styleSet(StyleSetRequest request) {
        String occasion = request == null || request.occasion() == null || request.occasion().isBlank()
                ? Messages.get("ai.outfit.occasion.default")
                : request.occasion().trim();
        String gender = request == null || request.gender() == null ? "" : request.gender().trim();
        List<ProductSummary> items = catalog(9).stream()
                .filter(product -> matchesGender(product, gender))
                .toList();
        if (items.isEmpty()) {
            return new StyleSetResponse(Messages.get("ai.styleset.empty"), List.of());
        }
        String[] names = {
                Messages.get("ai.styleset.name.0"),
                Messages.get("ai.styleset.name.1"),
                Messages.get("ai.styleset.name.2")
        };
        String[] descriptions = {
                Messages.get("ai.styleset.desc.0"),
                Messages.get("ai.styleset.desc.1"),
                Messages.get("ai.styleset.desc.2")
        };
        List<List<StyleSetItem>> groups = new ArrayList<>();
        for (int index = 0; index < names.length; index++) {
            groups.add(new ArrayList<>());
        }
        for (int index = 0; index < items.size(); index++) {
            ProductSummary product = items.get(index);
            int group = index % names.length;
            groups.get(group).add(new StyleSetItem(
                    product.slug(),
                    product.title(),
                    styleReason(group)));
        }
        List<StyleSet> sets = new ArrayList<>();
        for (int index = 0; index < names.length; index++) {
            sets.add(new StyleSet(names[index], descriptions[index], groups.get(index)));
        }
        return new StyleSetResponse(Messages.get("ai.styleset.summary", occasion), sets);
    }

    public WeatherOutfitResponse weatherOutfit(WeatherOutfitRequest request) {
        int temperature = request == null ? 22 : request.temperatureC();
        String condition = request == null || request.condition() == null || request.condition().isBlank()
                ? Messages.get("ai.weather.condition.default")
                : request.condition().trim();
        String summary;
        if (temperature <= 10) {
            summary = Messages.get("ai.weather.summary.cold");
        } else if (temperature <= 22) {
            summary = Messages.get("ai.weather.summary.mild");
        } else if (temperature <= 32) {
            summary = Messages.get("ai.weather.summary.warm");
        } else {
            summary = Messages.get("ai.weather.summary.hot");
        }
        String gender = request == null || request.gender() == null ? "" : request.gender().trim();
        List<StyleSetItem> items = catalog(9).stream()
                .filter(product -> matchesGender(product, gender))
                .limit(4)
                .map(product -> new StyleSetItem(product.slug(), product.title(), wearReason(temperature)))
                .toList();
        return new WeatherOutfitResponse(summary + " " + Messages.get("ai.weather.condition.suffix", condition), items);
    }

    public ProductSearchResponse searchProducts(ProductSearchRequest request) {
        String query = request == null || request.query() == null ? "" : request.query().trim();
        String gender = request == null || request.gender() == null ? "" : request.gender().trim();
        if (query.isBlank()) {
            List<ProductSummary> items = catalog(24).stream()
                    .filter(product -> matchesGender(product, gender))
                    .limit(8)
                    .toList();
            return new ProductSearchResponse(items, Messages.get("ai.search.rationale.popular"));
        }
        List<ProductSummary> candidates = new ArrayList<>();
        java.util.Set<UUID> seen = new java.util.HashSet<>();
        try {
            for (ProductSummary product : catalogSearchPort.search(query, null, null, 0, 24)) {
                if (seen.add(product.id())) {
                    candidates.add(product);
                }
            }
            if (candidates.isEmpty()) {
                for (String token : query.split("[^\\p{L}\\p{N}]+")) {
                    String word = token.trim();
                    if (word.length() < 2) {
                        continue;
                    }
                    for (ProductSummary product : catalogSearchPort.search(word, null, null, 0, 8)) {
                        if (seen.add(product.id())) {
                            candidates.add(product);
                        }
                    }
                }
            }
        } catch (Exception ignored) {
            candidates = new ArrayList<>();
        }
        List<ProductSummary> filtered = candidates.stream()
                .filter(product -> matchesGender(product, gender))
                .limit(8)
                .toList();
        if (filtered.isEmpty()) {
            filtered = candidates.stream().limit(8).toList();
        }
        String rationale = filtered.isEmpty()
                ? Messages.get("ai.search.rationale.empty")
                : Messages.get("ai.search.rationale.found", query);
        return new ProductSearchResponse(filtered, rationale);
    }

    private List<ProductSummary> catalog(int size) {
        try {
            return catalogSearchPort.search(null, null, null, 0, size);
        } catch (Exception e) {
            return List.of();
        }
    }

    private static boolean matchesGender(ProductSummary product, String gender) {
        if (gender == null || gender.isBlank() || gender.contains("همه")) {
            return true;
        }
        String slug = product.slug() == null ? "" : product.slug();
        if (gender.contains("مرد")) {
            return slug.startsWith("men");
        }
        if (gender.contains("زن")) {
            return slug.startsWith("womens");
        }
        if (gender.contains("بچ") || gender.contains("کودک")) {
            return slug.startsWith("kids");
        }
        return true;
    }

    private static String styleReason(int group) {
        return switch (group) {
            case 0 -> Messages.get("ai.styleset.reason.0");
            case 1 -> Messages.get("ai.styleset.reason.1");
            default -> Messages.get("ai.styleset.reason.2");
        };
    }

    private static String wearReason(int temperature) {
        if (temperature <= 10) {
            return Messages.get("ai.weather.wear.cold");
        }
        if (temperature <= 22) {
            return Messages.get("ai.weather.wear.mild");
        }
        return Messages.get("ai.weather.wear.hot");
    }

    public SimilarProductsResponse similarProducts(SimilarProductsRequest request) {
        List<CandidateProduct> candidates = request.candidates() == null ? List.of() : request.candidates();
        String category = request.category() == null ? "" : request.category().trim();
        String title = request.title() == null ? "" : request.title();

        List<String> similar = candidates.stream()
                .filter(candidate -> candidate.sku() != null && !candidate.sku().equals(request.sku()))
                .filter(candidate -> sameCategory(candidate.category(), category))
                .map(CandidateProduct::sku)
                .limit(4)
                .toList();

        List<String> complementary = candidates.stream()
                .filter(candidate -> candidate.sku() != null && !candidate.sku().equals(request.sku()))
                .filter(candidate -> !sameCategory(candidate.category(), category))
                .filter(candidate -> complementaryPair(title, candidate.title()))
                .map(CandidateProduct::sku)
                .limit(4)
                .toList();

        String rationale = similar.isEmpty() && complementary.isEmpty()
                ? Messages.get("ai.similar.rationale.empty")
                : Messages.get("ai.similar.rationale.found");
        return new SimilarProductsResponse(similar, complementary, rationale);
    }

    private static boolean sameCategory(String left, String right) {
        return left != null && right != null && !right.isBlank()
                && left.trim().equalsIgnoreCase(right.trim());
    }

    private static boolean complementaryPair(String base, String candidate) {
        if (candidate == null) {
            return false;
        }
        String lowerBase = base.toLowerCase(Locale.ROOT);
        String lowerCandidate = candidate.toLowerCase(Locale.ROOT);
        boolean baseIsTop = lowerBase.contains("تی‌شرت") || lowerBase.contains("پیراهن") || lowerBase.contains("شومیز")
                || lowerBase.contains("بلوز") || lowerBase.contains("کاپشن");
        boolean candidateIsBottom = lowerCandidate.contains("شلوار") || lowerCandidate.contains("جین")
                || lowerCandidate.contains("دامن") || lowerCandidate.contains("شورت");
        boolean candidateIsAccessory = lowerCandidate.contains("کفش") || lowerCandidate.contains("کیف")
                || lowerCandidate.contains("شال") || lowerCandidate.contains("کلاه");
        return (baseIsTop && candidateIsBottom) || candidateIsAccessory || candidateIsBottom;
    }

    private static String fallbackChat(String question, String product, String description) {
        String lower = question.toLowerCase(Locale.ROOT);
        if (lower.contains("سایز") || lower.contains("اندازه")) {
            return Messages.get("ai.chat.fallback.size", product);
        }
        if (lower.contains("جنس") || lower.contains("پارچه")) {
            return Messages.get("ai.chat.fallback.material", product, description);
        }
        if (lower.contains("ارسال") || lower.contains("پست")) {
            return Messages.get("ai.chat.fallback.shipping");
        }
        if (lower.contains("مرجوع") || lower.contains("بازگشت")) {
            return Messages.get("ai.chat.fallback.return");
        }
        String body = description.isBlank()
                ? Messages.get("ai.chat.fallback.default.description")
                : description;
        return Messages.get("ai.chat.fallback.default", product, body);
    }

    private static List<OutfitItem> fallbackOutfitItems(OutfitRequest request) {
        List<OutfitItem> items = new ArrayList<>();
        String gender = request.gender() == null ? "" : request.gender();
        boolean female = gender.contains("زن") || gender.contains("خانم");
        boolean kid = gender.contains("بچه") || gender.contains("کودک");
        if (kid) {
            items.add(outfitItem("kid", 0));
            items.add(outfitItem("kid", 1));
            items.add(outfitItem("kid", 2));
        } else if (female) {
            items.add(outfitItem("female", 0));
            items.add(outfitItem("female", 1));
            items.add(outfitItem("female", 2));
        } else {
            items.add(outfitItem("male", 0));
            items.add(outfitItem("male", 1));
            items.add(outfitItem("male", 2));
        }
        return items;
    }

    private static OutfitItem outfitItem(String group, int index) {
        String prefix = "ai.outfit.fallback." + group + "." + index;
        return new OutfitItem(
                Messages.get(prefix + ".name"),
                Messages.get(prefix + ".part"),
                Messages.get(prefix + ".reason"));
    }

    private static String estimateSize(SizeSuggestionRequest request) {
        Double chest = request.chestCm();
        if (chest == null) {
            return "M";
        }
        if (chest < 90) {
            return "S";
        }
        if (chest < 98) {
            return "M";
        }
        if (chest < 106) {
            return "L";
        }
        if (chest < 114) {
            return "XL";
        }
        return "XXL";
    }

    public TryOnResponse tryOn(TryOnRequest request) {
        if (!imageGenerationClient.isConfigured()) {
            return new TryOnResponse(null, false, "none", Messages.get("ai.tryon.not.configured"));
        }
        String gender = request.gender() == null ? "" : request.gender();
        String prompt = "Photorealistic full-body fashion photo of the person in the reference image ("
                + request.userPhotoUrl() + ") wearing the clothing item from (" + request.productImageUrl()
                + "). Preserve the person's face, hair and identity. Professional studio lighting, clean neutral "
                + "background, high detail, natural body proportions"
                + (gender.isBlank() ? "" : ", " + gender + " model") + ".";
        String image = imageGenerationClient.generate(prompt);
        if (image == null || image.isBlank()) {
            return new TryOnResponse(null, false, "image-api", Messages.get("ai.tryon.failed"));
        }
        return new TryOnResponse(image, true, "image-api", Messages.get("ai.tryon.success"));
    }

    private static String storeKnowledge() {
        return " " + Messages.get("ai.chat.store.knowledge");
    }

    private static String welcomeAnswer(String question) {
        String lower = question == null ? "" : question.toLowerCase(Locale.ROOT);
        if (lower.contains("سایز") || lower.contains("اندازه")) {
            return Messages.get("ai.chat.welcome.size");
        }
        if (lower.contains("ارسال") || lower.contains("پست") || lower.contains("تحویل")) {
            return Messages.get("ai.chat.welcome.shipping");
        }
        if (lower.contains("مرجوع") || lower.contains("بازگشت") || lower.contains("تعویض")) {
            return Messages.get("ai.chat.welcome.return");
        }
        if (lower.contains("پرداخت") || lower.contains("قسط") || lower.contains("کیف پول")) {
            return Messages.get("ai.chat.welcome.payment");
        }
        if (lower.contains("سفارش") || lower.contains("رهگیری") || lower.contains("پیگیری") || lower.contains("کجاست")) {
            return Messages.get("ai.chat.welcome.order");
        }
        if (lower.contains("موجود") || lower.contains("انبار") || lower.contains("تمام شده")) {
            return Messages.get("ai.chat.welcome.stock");
        }
        return Messages.get("ai.chat.welcome.default");
    }

    private List<ProductSummary> relatedProducts(String question) {
        if (question == null || question.isBlank()) {
            return topProducts();
        }
        try {
            List<ProductSummary> direct = catalogSearchPort.search(question, null, null, 0, 5);
            if (!direct.isEmpty()) {
                return rerank(question, direct);
            }
            List<ProductSummary> merged = new ArrayList<>();
            java.util.Set<UUID> seen = new java.util.HashSet<>();
            for (String token : question.split("[^\\p{L}\\p{N}]+")) {
                String word = token.trim();
                if (word.length() < 3 || STOP_WORDS.contains(word)) {
                    continue;
                }
                for (ProductSummary product : catalogSearchPort.search(word, null, null, 0, 5)) {
                    if (seen.add(product.id())) {
                        merged.add(product);
                    }
                }
                if (merged.size() >= 5) {
                    break;
                }
            }
            if (merged.isEmpty()) {
                return topProducts();
            }
            return rerank(question, merged.stream().limit(12).toList());
        } catch (Exception e) {
            return topProducts();
        }
    }

    private List<ProductSummary> rerank(String question, List<ProductSummary> candidates) {
        if (candidates.size() <= 1 || !rerankClient.isConfigured()) {
            return candidates.stream().limit(5).toList();
        }
        List<String> documents = candidates.stream()
                .map(product -> product.title() == null ? "" : product.title())
                .toList();
        List<Integer> order = rerankClient.rank(question, documents, 5);
        if (order.isEmpty()) {
            return candidates.stream().limit(5).toList();
        }
        List<ProductSummary> ranked = new ArrayList<>();
        java.util.Set<Integer> used = new java.util.HashSet<>();
        for (Integer index : order) {
            if (index != null && index >= 0 && index < candidates.size() && used.add(index)) {
                ranked.add(candidates.get(index));
            }
        }
        for (int i = 0; i < candidates.size() && ranked.size() < 5; i++) {
            if (used.add(i)) {
                ranked.add(candidates.get(i));
            }
        }
        return ranked.stream().limit(5).toList();
    }

    private List<ProductSummary> topProducts() {
        try {
            return catalogSearchPort.search(null, null, null, 0, 5);
        } catch (Exception e) {
            return List.of();
        }
    }

    private String productContext(ChatRequest request) {
        List<ProductSummary> related = relatedProducts(request.question());
        if (related.isEmpty()) {
            return "";
        }
        String list = related.stream()
                .map(AiService::priceLabel)
                .collect(Collectors.joining("، "));
        return " " + Messages.get("ai.chat.product.context", list);
    }

    private String productSuggestions(String question) {
        List<ProductSummary> related = relatedProducts(question);
        if (related.isEmpty()) {
            return "";
        }
        String list = related.stream()
                .limit(3)
                .map(AiService::priceLabel)
                .collect(Collectors.joining("، "));
        return " " + Messages.get("ai.chat.product.suggestions", list);
    }

    private static String priceLabel(ProductSummary product) {
        String price = product.minPriceAmount() == null
                ? Messages.get("ai.chat.price.unknown")
                : product.minPriceAmount() + " " + product.currency();
        return product.title() + " (" + price + ")";
    }

    private static String buildAssistantSystem(ChatRequest request) {
        String base = Messages.get("ai.chat.system.base");
        if (request.productTitle() == null || request.productTitle().isBlank()) {
            return base;
        }
        String description = request.productDescription() == null ? "" : request.productDescription();
        return base + " " + Messages.get("ai.chat.system.product", request.productTitle(), description);
    }

    private static List<String> buildConversation(ChatRequest request) {
        List<String> turns = new ArrayList<>();
        if (request.history() != null) {
            for (String turn : request.history()) {
                if (turn != null && !turn.isBlank()) {
                    turns.add(turn);
                }
            }
        }
        String question = request.question() == null ? "" : request.question().trim();
        if (!question.isBlank()) {
            turns.add(question);
        }
        return turns;
    }
}