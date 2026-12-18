package ir.platform.notification.application;

import ir.platform.shared.kernel.i18n.Messages;

import tools.jackson.databind.ObjectMapper;
import ir.platform.iam.contracts.port.UserContactPort;
import ir.platform.notification.contracts.dto.TelegramLinkStartResponse;
import ir.platform.notification.contracts.port.TelegramPort;
import ir.platform.pricing.contracts.dto.CouponResponse;
import ir.platform.pricing.contracts.port.CouponOffersPort;
import ir.platform.notification.domain.model.TelegramLink;
import ir.platform.notification.infrastructure.persistence.TelegramLinkJpaRepository;
import ir.platform.notification.infrastructure.telegram.TelegramClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class TelegramService implements TelegramPort {

    private static final Logger log = LoggerFactory.getLogger(TelegramService.class);
    private static final String CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int CODE_LENGTH = 6;

    private final TelegramLinkJpaRepository links;
    private final TelegramClient client;
    private final TelegramDevInbox devInbox;
    private final UserContactPort userContact;
    private final CouponOffersPort couponOffers;
    private final ObjectMapper objectMapper;
    private final boolean enabled;
    private final boolean devMode;
    private final String botUsername;
    private final String webhookSecret;
    private final int linkCodeTtlMinutes;
    private final long adminChatId;
    private final SecureRandom random = new SecureRandom();

    public TelegramService(TelegramLinkJpaRepository links,
                           TelegramClient client,
                           TelegramDevInbox devInbox,
                           UserContactPort userContact,
                           CouponOffersPort couponOffers,
                           ObjectMapper objectMapper,
                           @Value("${app.telegram.enabled:true}") boolean enabled,
                           @Value("${app.telegram.dev-mode:false}") boolean devMode,
                           @Value("${app.telegram.bot-username:}") String botUsername,
                           @Value("${app.telegram.webhook-secret:}") String webhookSecret,
                           @Value("${app.telegram.link-code-ttl-minutes:15}") int linkCodeTtlMinutes,
                           @Value("${app.telegram.admin-chat-id:0}") long adminChatId) {
        this.links = links;
        this.client = client;
        this.devInbox = devInbox;
        this.userContact = userContact;
        this.couponOffers = couponOffers;
        this.objectMapper = objectMapper;
        this.enabled = enabled;
        this.devMode = devMode;
        this.botUsername = botUsername == null ? "" : botUsername.trim();
        this.webhookSecret = webhookSecret == null ? "" : webhookSecret.trim();
        this.linkCodeTtlMinutes = linkCodeTtlMinutes;
        this.adminChatId = adminChatId;
    }

    public boolean isWebhookAuthorized(String providedSecret) {
        if (webhookSecret.isBlank() || providedSecret == null) {
            return false;
        }
        return MessageDigest.isEqual(
                webhookSecret.getBytes(StandardCharsets.UTF_8),
                providedSecret.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public boolean isConfigured() {
        return enabled && (client.isConfigured() || devMode);
    }

    public boolean isDevMode() {
        return devMode;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isLinked(String phoneNumber) {
        String phone = normalizePhone(phoneNumber);
        if (phone == null) {
            return false;
        }
        return links.findByPhoneNumberAndDeletedAtIsNull(phone)
                .map(TelegramService::isConfirmed)
                .orElse(false);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean sendToPhone(String phoneNumber, String message) {
        if (!isConfigured()) {
            return false;
        }
        String phone = normalizePhone(phoneNumber);
        if (phone == null) {
            return false;
        }
        return links.findByPhoneNumberAndDeletedAtIsNull(phone)
                .filter(TelegramService::isConfirmed)
                .map(link -> deliver(link, message))
                .orElse(false);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean sendToUser(UUID userId, String message) {
        if (userId == null || !isConfigured()) {
            return false;
        }
        String phone = userContact.phoneOf(userId);
        if (phone == null || phone.isBlank()) {
            return false;
        }
        return sendToPhone(phone, message);
    }

    @Override
    public boolean sendToChatId(long chatId, String message) {
        if (!isConfigured()) {
            return false;
        }
        if (client.isConfigured()) {
            return send(chatId, message);
        }
        devInbox.recordToChat(chatId, message);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public int broadcast(String message) {
        if (!isConfigured() || message == null || message.isBlank()) {
            return 0;
        }
        int sent = 0;
        for (TelegramLink link : links.findByChatIdIsNotNullAndDeletedAtIsNull()) {
            if (isConfirmed(link) && deliver(link, message)) {
                sent++;
            }
        }
        return sent;
    }

    public boolean sendToAdmin(String message) {
        if (!isConfigured() || message == null || message.isBlank() || adminChatId <= 0) {
            return false;
        }
        return send(adminChatId, message);
    }

    @Override
    @Transactional
    public TelegramLinkStartResponse startLink(String phoneNumber) {
        String phone = normalizePhone(phoneNumber);
        if (phone == null || phone.length() < 10) {
            return new TelegramLinkStartResponse(null, null, botUsername, isConfigured());
        }
        TelegramLink link = links.findByPhoneNumberAndDeletedAtIsNull(phone)
                .orElseGet(() -> {
                    TelegramLink created = new TelegramLink();
                    created.setPhoneNumber(phone);
                    return created;
                });
        String code = generateCode();
        link.setLinkCode(code);
        link.setLinkCodeExpiresAt(OffsetDateTime.now().plusMinutes(linkCodeTtlMinutes));
        links.save(link);
        String deepLink;
        if (!botUsername.isBlank()) {
            deepLink = "https://t.me/" + botUsername + "?start=" + code;
        } else if (devMode) {
            deepLink = "/telegram-sim?start=" + code + "&phone=" + phone;
        } else {
            deepLink = null;
        }
        return new TelegramLinkStartResponse(code, deepLink, botUsername, isConfigured());
    }

    @Override
    public boolean handleUpdate(String updateJson) {
        if (updateJson == null || updateJson.isBlank()) {
            return false;
        }
        try {
            Map<?, ?> update = objectMapper.readValue(updateJson, Map.class);
            return handleUpdateMap(update);
        } catch (Exception e) {
            log.warn("Telegram update parsing failed: {}", e.getMessage());
            return false;
        }
    }

    @Transactional
    public boolean handleUpdateMap(Map<?, ?> update) {
        if (update == null) {
            return false;
        }
        Object messageObject = update.get("message");
        if (!(messageObject instanceof Map<?, ?> message)) {
            return false;
        }
        Long chatId = extractChatId(message);
        if (chatId == null) {
            return false;
        }
        Long senderId = extractSenderId(message);
        Object contactObject = message.get("contact");
        if (contactObject instanceof Map<?, ?> contact) {
            return handleContact(chatId, senderId, contact);
        }
        Object textObject = message.get("text");
        if (textObject == null) {
            return false;
        }
        String text = textObject.toString().trim();
        if (text.startsWith("/help")) {
            send(chatId, Messages.get("telegram.help"));
            return true;
        }
        if (text.startsWith("/coupons") || text.startsWith("/offers")) {
            send(chatId, couponsMessage());
            return true;
        }
        if (!text.startsWith("/start")) {
            return false;
        }
        String code = text.length() > 6 ? text.substring(6).trim() : "";
        if (code.isBlank()) {
            send(chatId, Messages.get("telegram.start.help"));
            return true;
        }
        List<TelegramLink> matches = links.findByLinkCodeAndDeletedAtIsNull(code.toUpperCase());
        OffsetDateTime now = OffsetDateTime.now();
        TelegramLink target = matches.stream()
                .filter(link -> link.getLinkCodeExpiresAt() == null || link.getLinkCodeExpiresAt().isAfter(now))
                .findFirst()
                .orElse(null);
        if (target == null) {
            send(chatId, Messages.get("telegram.link.invalid"));
            return true;
        }
        links.findByChatIdAndDeletedAtIsNull(chatId).ifPresent(existing -> {
            if (!existing.getId().equals(target.getId())) {
                existing.setChatId(null);
                existing.setLinkedAt(null);
                links.save(existing);
            }
        });
        target.setChatId(chatId);
        target.setLinkCode(null);
        target.setLinkCodeExpiresAt(null);
        target.setLinkedAt(null);
        links.save(target);
        Map<String, Object> keyboard = Map.of(
                "keyboard", List.of(List.of(Map.of(
                        "text", Messages.get("telegram.contact.button"),
                        "request_contact", true))),
                "resize_keyboard", true,
                "one_time_keyboard", true);
        send(chatId, Messages.get("telegram.contact.prompt", target.getPhoneNumber()),
                keyboard);
        return true;
    }

    private boolean handleContact(long chatId, Long senderId, Map<?, ?> contact) {
        Object userIdObject = contact.get("user_id");
        Long contactUserId = userIdObject instanceof Number value ? value.longValue() : null;
        if (senderId == null || contactUserId == null || !senderId.equals(contactUserId)) {
            send(chatId, Messages.get("telegram.contact.ownOnly"));
            return true;
        }
        String phone = normalizePhone(contact.get("phone_number") == null
                ? null
                : contact.get("phone_number").toString());
        if (phone == null) {
            return false;
        }
        TelegramLink pending = links.findByChatIdAndDeletedAtIsNull(chatId)
                .filter(link -> link.getLinkedAt() == null)
                .orElse(null);
        if (pending == null) {
            send(chatId, Messages.get("telegram.contact.startFirst"));
            return true;
        }
        if (!phone.equals(pending.getPhoneNumber())) {
            send(chatId, Messages.get("telegram.contact.mismatch"));
            return true;
        }
        pending.setLinkedAt(OffsetDateTime.now());
        links.save(pending);
        send(chatId, Messages.get("telegram.contact.linked", phone));
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public int linkedCount() {
        return (int) links.findByChatIdIsNotNullAndDeletedAtIsNull().stream()
                .filter(TelegramService::isConfirmed)
                .count();
    }

    private boolean send(long chatId, String text) {
        return send(chatId, text, null);
    }

    private boolean send(long chatId, String text, Map<String, Object> replyMarkup) {
        if (client.isConfigured()) {
            return client.sendMessage(chatId, text, replyMarkup);
        }
        if (devMode) {
            devInbox.recordToChat(chatId, text);
            return true;
        }
        return false;
    }

    private boolean deliver(TelegramLink link, String message) {
        if (client.isConfigured()) {
            return client.sendMessage(link.getChatId(), message);
        }
        if (devMode) {
            return true;
        }
        return false;
    }

    @Transactional
    public Map<String, Object> devStart(String code) {
        TelegramLink link = findLinkByCode(code);
        if (link == null) {
            return Map.<String, Object>of("ok", false, "message", Messages.get("telegram.link.invalidShort"));
        }
        long chatId = devChatId(link.getPhoneNumber());
        Map<String, Object> update = Map.<String, Object>of(
                "update_id", 1,
                "message", Map.<String, Object>of(
                        "chat", Map.<String, Object>of("id", chatId),
                        "from", Map.<String, Object>of("id", chatId),
                        "text", "/start " + link.getLinkCode()));
        handleUpdateMap(update);
        return Map.<String, Object>of(
                "ok", true,
                "chatId", chatId,
                "messages", devInbox.messagesForChat(chatId));
    }

    @Transactional
    public Map<String, Object> devContact(String code, String phoneNumber) {
        TelegramLink link = resolveDevLink(code, phoneNumber);
        if (link == null) {
            return Map.<String, Object>of("ok", false, "message", Messages.get("telegram.link.invalidShort"));
        }
        long chatId = devChatId(link.getPhoneNumber());
        String phone = phoneNumber == null || phoneNumber.isBlank()
                ? link.getPhoneNumber()
                : phoneNumber.trim();
        Map<String, Object> update = Map.<String, Object>of(
                "update_id", 2,
                "message", Map.<String, Object>of(
                        "chat", Map.<String, Object>of("id", chatId),
                        "from", Map.<String, Object>of("id", chatId),
                        "contact", Map.<String, Object>of("user_id", chatId, "phone_number", phone)));
        handleUpdateMap(update);
        return Map.<String, Object>of(
                "ok", true,
                "linked", isLinked(link.getPhoneNumber()),
                "messages", devInbox.messagesForChat(chatId));
    }

    private String couponsMessage() {
        List<CouponResponse> active = couponOffers.activeCoupons();
        if (active.isEmpty()) {
            return Messages.get("telegram.coupons.empty");
        }
        StringBuilder builder = new StringBuilder(Messages.get("telegram.coupons.header"));
        for (CouponResponse coupon : active) {
            String discount = "PERCENTAGE".equalsIgnoreCase(coupon.discountType())
                    ? Messages.get("telegram.coupons.percent", coupon.discountValue())
                    : Messages.get("telegram.coupons.fixed", coupon.discountValue());
            builder.append("\n").append(Messages.get("telegram.coupons.item", coupon.code(), discount));
        }
        builder.append("\n").append(Messages.get("telegram.coupons.footer"));
        return builder.toString();
    }

    private TelegramLink resolveDevLink(String code, String phoneNumber) {
        if (phoneNumber != null && !phoneNumber.isBlank()) {
            String phone = normalizePhone(phoneNumber);
            if (phone != null) {
                TelegramLink byPhone = links.findByPhoneNumberAndDeletedAtIsNull(phone).orElse(null);
                if (byPhone != null && byPhone.getChatId() != null) {
                    return byPhone;
                }
            }
        }
        return findLinkByCode(code);
    }

    private TelegramLink findLinkByCode(String code) {
        if (code == null || code.isBlank()) {
            return null;
        }
        String normalized = code.trim().toUpperCase();
        OffsetDateTime now = OffsetDateTime.now();
        return links.findByLinkCodeAndDeletedAtIsNull(normalized).stream()
                .filter(link -> link.getLinkCodeExpiresAt() == null || link.getLinkCodeExpiresAt().isAfter(now))
                .findFirst()
                .orElse(null);
    }

    private static long devChatId(String phone) {
        return 1000000000L + Math.abs((long) phone.hashCode());
    }

    public String getBotUsername() {
        return botUsername;
    }

    private static boolean isConfirmed(TelegramLink link) {
        return link.getChatId() != null && link.getLinkedAt() != null;
    }

    private static Long extractChatId(Map<?, ?> message) {
        Object chatObject = message.get("chat");
        if (chatObject instanceof Map<?, ?> chat && chat.get("id") instanceof Number id) {
            return id.longValue();
        }
        return null;
    }

    private static Long extractSenderId(Map<?, ?> message) {
        Object fromObject = message.get("from");
        if (fromObject instanceof Map<?, ?> from && from.get("id") instanceof Number id) {
            return id.longValue();
        }
        return null;
    }

    private String generateCode() {
        StringBuilder builder = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            builder.append(CODE_ALPHABET.charAt(random.nextInt(CODE_ALPHABET.length())));
        }
        return builder.toString();
    }

    public static String normalizePhone(String raw) {
        if (raw == null) {
            return null;
        }
        String digits = raw.replaceAll("[^0-9]", "");
        if (digits.isBlank()) {
            return null;
        }
        if (digits.startsWith("0098")) {
            digits = "0" + digits.substring(4);
        } else if (digits.startsWith("98") && digits.length() == 12) {
            digits = "0" + digits.substring(2);
        } else if (digits.startsWith("9") && digits.length() == 10) {
            digits = "0" + digits;
        }
        return digits;
    }
}
