package com.wafferha.Service;

import com.wafferha.Api.ApiException;
import com.wafferha.DTO.Out.CardRecommendationOutDTO;
import com.wafferha.DTO.Out.CardSavingOutDTO;
import com.wafferha.DTO.Out.CardTypeOutDTO;
import com.wafferha.Model.BehaviorEvent;
import com.wafferha.Model.CardType;
import com.wafferha.Model.User;
import com.wafferha.Repository.BehaviorEventRepository;
import com.wafferha.Repository.CardTypeRepository;
import com.wafferha.Repository.UserRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;



@Service
@RequiredArgsConstructor
public class CardRecommendationService {

    private static final String CARD_INSTRUCTIONS = """
            You recommend ONE cashback bank card to a user AND you explain WHY using their real
            numbers. You are given the spending category, how much they SPENT in it, the card's
            cashback rate, and the EXACT amount they WOULD HAVE SAVED (already calculated - never
            change any number). Write ONE or TWO short, friendly sentences: say how much they
            spent in that category, name the card to use, and how much they would have saved with
            it. Use PLAIN words, no jargon, amounts in SAR. Do not invent numbers. Return only
            JSON matching the schema.
            """;

    private final UserRepository userRepository;
    private final BehaviorEventRepository behaviorEventRepository;
    private final CardTypeRepository cardTypeRepository;
    private final AiTaskService aiTaskService;

    
    public List<CardTypeOutDTO> getAllCards() {
        return cardTypeRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    



    public CardRecommendationOutDTO recommend(Integer userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException("User was not found"));

        List<BehaviorEvent> events = behaviorEventRepository.findByUserId(user.getId());
        if (events == null || events.isEmpty()) {
            throw new ApiException("No spending data yet. Connect your bank (open banking) first - "
                    + "the card recommendation is built from your real transactions.");
        }

        
        Map<String, Double> spendByRaw = new LinkedHashMap<>();
        for (BehaviorEvent e : events) {
            if (!"OUT".equalsIgnoreCase(e.getDirection())) {
                continue;
            }
            String raw = StringUtils.hasText(e.getCategory()) ? e.getCategory().trim() : "Other";
            double amount = e.getValue() == null ? 0.0 : e.getValue().doubleValue();
            if (amount <= 0) {
                continue;
            }
            spendByRaw.merge(raw, amount, Double::sum);
        }

        List<CardType> cards = cardTypeRepository.findAll();
        if (cards.isEmpty()) {
            throw new ApiException("No cashback cards are configured yet.");
        }
        List<String> cardCategories = cards.stream()
                .map(CardType::getCategory).filter(StringUtils::hasText).distinct().collect(Collectors.toList());

        
        Map<String, String> aiClassified = aiTaskService.classifyTransactionCategories(
                new ArrayList<>(spendByRaw.keySet()), cardCategories);
        Map<String, String> aiNormalised = new LinkedHashMap<>();
        for (Map.Entry<String, String> en : aiClassified.entrySet()) {
            aiNormalised.put(en.getKey().toLowerCase().trim(), en.getValue());
        }
        boolean usedAi = !aiClassified.isEmpty();

        
        Map<String, Double> spendByCategory = new LinkedHashMap<>();
        for (Map.Entry<String, Double> entry : spendByRaw.entrySet()) {
            String mapped = aiNormalised.get(entry.getKey().toLowerCase().trim());
            String category = canonicalCardCategory(mapped, cardCategories);
            if (category == null) {
                category = keywordCategory(entry.getKey(), cardCategories);
            }
            if (category != null) {
                spendByCategory.merge(category, entry.getValue(), Double::sum);
            }
        }

        
        List<CardSavingOutDTO> options = new ArrayList<>();
        for (CardType card : cards) {
            double categorySpend = spendByCategory.getOrDefault(card.getCategory(), 0.0);
            double rate = card.getCashbackRatePct() == null ? 0.0 : card.getCashbackRatePct();
            double saved = Math.round(categorySpend * (rate / 100.0) * 100.0) / 100.0;
            double spendRounded = Math.round(categorySpend * 100.0) / 100.0;
            options.add(new CardSavingOutDTO(card.getName(), card.getCategory(), rate, spendRounded, saved));
        }
        options.sort((a, b) -> Double.compare(b.getWouldHaveSaved(), a.getWouldHaveSaved()));
        CardSavingOutDTO best = options.get(0);

        
        String input = "Spending category: " + best.getCategory()
                + ". Amount spent in it: " + String.format("%.2f", best.getCategorySpend()) + " SAR"
                + ". Card: " + best.getCardName()
                + " (" + best.getCashbackRatePct() + "% cashback)"
                + ". Would have saved: " + String.format("%.2f", best.getWouldHaveSaved()) + " SAR.";
        String aiMessage = aiTaskService.aiText(CARD_INSTRUCTIONS, input);
        boolean genuineAi = StringUtils.hasText(aiMessage);
        String message = genuineAi ? aiMessage
                : "You spent " + String.format("%.2f", best.getCategorySpend()) + " SAR on "
                        + best.getCategory() + " this period. With the " + best.getCardName()
                        + " (" + best.getCashbackRatePct() + "% cashback) you would have saved "
                        + String.format("%.2f", best.getWouldHaveSaved()) + " SAR.";

        CardRecommendationOutDTO dto = new CardRecommendationOutDTO();
        dto.setUserId(user.getId());
        dto.setRecommendedCard(best.getCardName());
        dto.setCategory(best.getCategory());
        dto.setCashbackRatePct(best.getCashbackRatePct());
        dto.setCategorySpend(best.getCategorySpend());
        dto.setWouldHaveSaved(best.getWouldHaveSaved());
        dto.setMessage(message);
        dto.setModelVersion(genuineAi ? aiTaskService.aiModel()
                : (usedAi ? aiTaskService.aiModel() : "deterministic-fallback"));
        dto.setOptions(options);
        return dto;
    }

    
    private String canonicalCardCategory(String candidate, List<String> cardCategories) {
        if (!StringUtils.hasText(candidate)) {
            return null;
        }
        for (String c : cardCategories) {
            if (c.equalsIgnoreCase(candidate.trim())) {
                return c;
            }
        }
        return null;
    }

    
    private String keywordCategory(String rawDescription, List<String> cardCategories) {
        if (!StringUtils.hasText(rawDescription)) {
            return null;
        }
        String d = rawDescription.toLowerCase();
        String guess = null;
        if (containsAny(d, "supermarket", "hypermarket", "grocery", "groceries", "carrefour",
                "panda", "tamimi", "lulu", "danube", "bakala", "market")) {
            guess = "Groceries";
        } else if (containsAny(d, "petrol", "fuel", "gas station", "aldrees", "sasco", "petromin", "station")) {
            guess = "Fuel";
        } else if (containsAny(d, "coffee", "starbucks", "barns", "dose", "cafe")) {
            guess = "Coffee";
        } else if (containsAny(d, "restaurant", "dining", "food", "talabat", "hungerstation",
                "mcdonald", "kfc", "burger", "pizza")) {
            guess = "Dining";
        } else if (containsAny(d, "flight", "airline", "airways", "travel", "hotel", "booking",
                "airport", "saudia", "flynas", "resort", "beach", "lagoon")) {
            guess = "Travel";
        } else if (containsAny(d, "game", "gaming", "steam", "playstation", "xbox", "nintendo")) {
            guess = "Gaming";
        } else if (containsAny(d, "amazon", "noon", "aliexpress", "online", "debenhams", "aramex",
                "mall", "centre", "shopping", "store")) {
            guess = "Online Shopping";
        }
        return canonicalCardCategory(guess, cardCategories);
    }

    private boolean containsAny(String haystack, String... needles) {
        for (String n : needles) {
            if (haystack.contains(n)) {
                return true;
            }
        }
        return false;
    }

    private CardTypeOutDTO toDto(CardType c) {
        return new CardTypeOutDTO(c.getId(), c.getName(), c.getCategory(),
                c.getCashbackRatePct(), c.getDescription());
    }
}
