package ru.ithub.shoerecommender.service;

import ru.ithub.shoerecommender.model.Shoe;
import ru.ithub.shoerecommender.model.User;

import java.util.List;

public interface RecommendationService {

    List<Shoe> getRecommendations(User user, int limit);

    List<Shoe> getSimilarShoes(Long shoeId, int limit);
}
