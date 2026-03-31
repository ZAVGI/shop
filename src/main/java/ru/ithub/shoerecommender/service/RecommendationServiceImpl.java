package ru.ithub.shoerecommender.service;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ithub.shoerecommender.model.Rating;
import ru.ithub.shoerecommender.model.Shoe;
import ru.ithub.shoerecommender.model.User;
import ru.ithub.shoerecommender.model.ViewHistory;
import ru.ithub.shoerecommender.repository.RatingRepository;
import ru.ithub.shoerecommender.repository.ShoeRepository;
import ru.ithub.shoerecommender.repository.ViewHistoryRepository;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecommendationServiceImpl implements RecommendationService {

    private static final Logger log = LoggerFactory.getLogger(RecommendationServiceImpl.class);

    private static final double WEIGHT_VIEW = 1.0;
    private static final double WEIGHT_RATE_5 = 3.0;
    private static final double WEIGHT_RATE_4 = 2.0;
    private static final double WEIGHT_RATE_3 = 1.0;
    private static final double WEIGHT_RATE_2 = -1.0;
    private static final double WEIGHT_RATE_1 = -2.0;

    private final ShoeRepository shoeRepository;
    private final ViewHistoryRepository viewHistoryRepository;
    private final RatingRepository ratingRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Shoe> getRecommendations(User user, int limit) {
        List<ViewHistory> history = viewHistoryRepository.findByUser(user);
        List<Rating> ratings = ratingRepository.findAll().stream()
                .filter(r -> r.getUser().getId().equals(user.getId()))
                .collect(Collectors.toList());

        Map<String, Double> userProfile = buildUserProfile(history, ratings);

        if (userProfile.isEmpty()) {
            log.warn("Профиль пользователя id={} пустой (нет истории), возвращаем популярные", user.getId());
            return shoeRepository.findTop10ByOrderByCreatedAtDesc().stream()
                    .limit(limit)
                    .collect(Collectors.toList());
        }

        Set<Long> viewedIds = history.stream()
                .map(v -> v.getShoe().getId())
                .collect(Collectors.toSet());

        return shoeRepository.findAll().stream()
                .filter(shoe -> !viewedIds.contains(shoe.getId()))
                .sorted((a, b) -> Double.compare(
                        calculateSimilarity(b, userProfile),
                        calculateSimilarity(a, userProfile)))
                .limit(limit)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Shoe> getSimilarShoes(Long shoeId, int limit) {
        Shoe target = shoeRepository.findById(shoeId).orElse(null);
        if (target == null) {
            return Collections.emptyList();
        }

        Map<String, Double> shoeProfile = buildShoeProfile(target);

        return shoeRepository.findAll().stream()
                .filter(s -> !s.getId().equals(shoeId))
                .sorted((a, b) -> Double.compare(
                        calculateSimilarity(b, shoeProfile),
                        calculateSimilarity(a, shoeProfile)))
                .limit(limit)
                .collect(Collectors.toList());
    }

    private Map<String, Double> buildUserProfile(List<ViewHistory> history, List<Rating> ratings) {
        Map<String, Double> profile = new HashMap<>();

        for (ViewHistory view : history) {
            Shoe shoe = view.getShoe();
            addToProfile(profile, shoe, WEIGHT_VIEW);
        }

        for (Rating rating : ratings) {
            Shoe shoe = rating.getShoe();
            double weight = switch (rating.getStars()) {
                case 5 -> WEIGHT_RATE_5;
                case 4 -> WEIGHT_RATE_4;
                case 3 -> WEIGHT_RATE_3;
                case 2 -> WEIGHT_RATE_2;
                case 1 -> WEIGHT_RATE_1;
                default -> 0.0;
            };
            addToProfile(profile, shoe, weight);
        }

        return profile;
    }

    private void addToProfile(Map<String, Double> profile, Shoe shoe, double weight) {
        if (shoe.getCategory() != null) {
            profile.merge("cat:" + shoe.getCategory().getName(), weight, Double::sum);
        }
        if (shoe.getBrand() != null) {
            profile.merge("brand:" + shoe.getBrand().getName(), weight, Double::sum);
        }
        if (shoe.getMaterial() != null) {
            profile.merge("mat:" + shoe.getMaterial(), weight, Double::sum);
        }
        if (shoe.getColor() != null) {
            profile.merge("color:" + shoe.getColor(), weight, Double::sum);
        }
        if (shoe.getSeason() != null) {
            profile.merge("season:" + shoe.getSeason(), weight, Double::sum);
        }
        if (shoe.getGender() != null) {
            profile.merge("gender:" + shoe.getGender().name(), weight, Double::sum);
        }
        if (shoe.getPrice() != null) {
            String priceRange = getPriceRange(shoe.getPrice());
            profile.merge("price:" + priceRange, weight, Double::sum);
        }
    }

    private Map<String, Double> buildShoeProfile(Shoe shoe) {
        Map<String, Double> profile = new HashMap<>();
        addToProfile(profile, shoe, 1.0);
        return profile;
    }

    private double calculateSimilarity(Shoe shoe, Map<String, Double> userProfile) {
        Map<String, Double> shoeProfile = buildShoeProfile(shoe);

        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        Set<String> allKeys = new HashSet<>();
        allKeys.addAll(userProfile.keySet());
        allKeys.addAll(shoeProfile.keySet());

        for (String key : allKeys) {
            double a = userProfile.getOrDefault(key, 0.0);
            double b = shoeProfile.getOrDefault(key, 0.0);
            dotProduct += a * b;
            normA += a * a;
            normB += b * b;
        }

        if (normA == 0 || normB == 0) {
            return 0.0;
        }

        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    private String getPriceRange(Double price) {
        if (price < 5000) return "budget";
        if (price < 10000) return "mid";
        if (price < 15000) return "premium";
        return "luxury";
    }
}
