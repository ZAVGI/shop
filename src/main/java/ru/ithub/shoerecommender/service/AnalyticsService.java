package ru.ithub.shoerecommender.service;

import ru.ithub.shoerecommender.model.Shoe;

import java.util.List;

public interface AnalyticsService {

    long getTotalShoes();

    long getTotalUsers();

    long getTotalRatings();

    Double getAverageRating();

    List<Shoe> getTopRatedShoes(int limit);

    List<Shoe> getMostViewedShoes(int limit);
}
