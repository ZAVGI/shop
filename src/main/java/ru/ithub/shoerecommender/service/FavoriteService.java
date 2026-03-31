package ru.ithub.shoerecommender.service;

import ru.ithub.shoerecommender.model.Favorite;
import ru.ithub.shoerecommender.model.Shoe;
import ru.ithub.shoerecommender.model.User;

import java.util.List;

public interface FavoriteService {

    void addToFavorites(User user, Shoe shoe);

    void removeFromFavorites(User user, Shoe shoe);

    List<Favorite> getFavorites(User user);

    boolean isFavorite(User user, Shoe shoe);
}
