package ru.ithub.shoerecommender.service;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ithub.shoerecommender.model.Favorite;
import ru.ithub.shoerecommender.model.Shoe;
import ru.ithub.shoerecommender.model.User;
import ru.ithub.shoerecommender.repository.FavoriteRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {

    private static final Logger log = LoggerFactory.getLogger(FavoriteServiceImpl.class);

    private final FavoriteRepository favoriteRepository;

    @Override
    @Transactional
    public void addToFavorites(User user, Shoe shoe) {
        if (favoriteRepository.existsByUserAndShoe(user, shoe)) {
            log.warn("Обувь id={} уже в избранном у пользователя id={}", shoe.getId(), user.getId());
            return;
        }
        Favorite favorite = new Favorite();
        favorite.setUser(user);
        favorite.setShoe(shoe);
        favoriteRepository.save(favorite);
    }

    @Override
    @Transactional
    public void removeFromFavorites(User user, Shoe shoe) {
        favoriteRepository.deleteByUserAndShoe(user, shoe);
    }

    @Override
    public List<Favorite> getFavorites(User user) {
        return favoriteRepository.findByUser(user);
    }

    @Override
    public boolean isFavorite(User user, Shoe shoe) {
        return favoriteRepository.existsByUserAndShoe(user, shoe);
    }
}
