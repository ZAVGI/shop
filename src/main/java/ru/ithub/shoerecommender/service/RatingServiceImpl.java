package ru.ithub.shoerecommender.service;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ithub.shoerecommender.model.Rating;
import ru.ithub.shoerecommender.model.Shoe;
import ru.ithub.shoerecommender.model.User;
import ru.ithub.shoerecommender.repository.RatingRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RatingServiceImpl implements RatingService {

    private static final Logger log = LoggerFactory.getLogger(RatingServiceImpl.class);

    private final RatingRepository ratingRepository;

    @Override
    @Transactional
    public Rating rateShoe(User user, Shoe shoe, Integer stars, String comment) {
        if (ratingRepository.existsByUserAndShoe(user, shoe)) {
            log.warn("Пользователь id={} уже оценил обувь id={}", user.getId(), shoe.getId());
            throw new IllegalArgumentException("Вы уже оценили эту обувь");
        }

        Rating rating = new Rating();
        rating.setUser(user);
        rating.setShoe(shoe);
        rating.setStars(stars);
        rating.setComment(comment);
        return ratingRepository.save(rating);
    }

    @Override
    public List<Rating> getRatingsByShoe(Shoe shoe) {
        return ratingRepository.findByShoe(shoe);
    }

    @Override
    public Double getAverageRating(Long shoeId) {
        Double avg = ratingRepository.avgStarsByShoeId(shoeId);
        return avg != null ? Math.round(avg * 10.0) / 10.0 : null;
    }

    @Override
    public boolean hasUserRated(User user, Shoe shoe) {
        return ratingRepository.existsByUserAndShoe(user, shoe);
    }

    @Override
    public long getRatingsCount(Long shoeId) {
        return ratingRepository.countByShoeId(shoeId);
    }
}
