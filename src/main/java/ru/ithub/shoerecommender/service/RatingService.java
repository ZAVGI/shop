package ru.ithub.shoerecommender.service;

import ru.ithub.shoerecommender.model.Rating;
import ru.ithub.shoerecommender.model.Shoe;
import ru.ithub.shoerecommender.model.User;

import java.util.List;

public interface RatingService {

    Rating rateShoe(User user, Shoe shoe, Integer stars, String comment);

    List<Rating> getRatingsByShoe(Shoe shoe);

    Double getAverageRating(Long shoeId);

    boolean hasUserRated(User user, Shoe shoe);

    long getRatingsCount(Long shoeId);
}
