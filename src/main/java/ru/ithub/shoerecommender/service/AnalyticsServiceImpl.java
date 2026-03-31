package ru.ithub.shoerecommender.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ithub.shoerecommender.model.Shoe;
import ru.ithub.shoerecommender.repository.*;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final ShoeRepository shoeRepository;
    private final UserRepository userRepository;
    private final RatingRepository ratingRepository;
    private final ViewHistoryRepository viewHistoryRepository;

    @Override
    public long getTotalShoes() {
        return shoeRepository.count();
    }

    @Override
    public long getTotalUsers() {
        return userRepository.count();
    }

    @Override
    public long getTotalRatings() {
        return ratingRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public Double getAverageRating() {
        List<Double> all = ratingRepository.findAll().stream()
                .map(r -> r.getStars().doubleValue())
                .collect(Collectors.toList());
        if (all.isEmpty()) return null;
        return Math.round(all.stream().mapToDouble(d -> d).average().orElse(0) * 10.0) / 10.0;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Shoe> getTopRatedShoes(int limit) {
        Map<Shoe, Double> avgMap = new HashMap<>();
        ratingRepository.findAll().forEach(r ->
                avgMap.merge(r.getShoe(), r.getStars().doubleValue(), (a, b) -> (a + b) / 2));

        return avgMap.entrySet().stream()
                .sorted(Map.Entry.<Shoe, Double>comparingByValue().reversed())
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Shoe> getMostViewedShoes(int limit) {
        Map<Shoe, Long> viewCount = new HashMap<>();
        viewHistoryRepository.findAll().forEach(v ->
                viewCount.merge(v.getShoe(), 1L, Long::sum));

        return viewCount.entrySet().stream()
                .sorted(Map.Entry.<Shoe, Long>comparingByValue().reversed())
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }
}
