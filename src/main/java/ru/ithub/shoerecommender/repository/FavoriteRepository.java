package ru.ithub.shoerecommender.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.ithub.shoerecommender.model.Favorite;
import ru.ithub.shoerecommender.model.Shoe;
import ru.ithub.shoerecommender.model.User;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    List<Favorite> findByUser(User user);

    Optional<Favorite> findByUserAndShoe(User user, Shoe shoe);

    boolean existsByUserAndShoe(User user, Shoe shoe);

    void deleteByUserAndShoe(User user, Shoe shoe);
}
