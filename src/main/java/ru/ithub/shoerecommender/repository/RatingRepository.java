package ru.ithub.shoerecommender.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.ithub.shoerecommender.model.Rating;
import ru.ithub.shoerecommender.model.Shoe;
import ru.ithub.shoerecommender.model.User;

import java.util.List;
import java.util.Optional;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {

    List<Rating> findByShoe(Shoe shoe);

    List<Rating> findByShoeId(Long shoeId);

    Optional<Rating> findByUserAndShoe(User user, Shoe shoe);

    boolean existsByUserAndShoe(User user, Shoe shoe);

    @Query("SELECT AVG(r.stars) FROM Rating r WHERE r.shoe = :shoe")
    Double avgStarsByShoe(@Param("shoe") Shoe shoe);

    @Query("SELECT AVG(r.stars) FROM Rating r WHERE r.shoe.id = :shoeId")
    Double avgStarsByShoeId(@Param("shoeId") Long shoeId);

    long countByShoeId(Long shoeId);
}
