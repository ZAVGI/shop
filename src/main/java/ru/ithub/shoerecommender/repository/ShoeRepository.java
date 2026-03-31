package ru.ithub.shoerecommender.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.ithub.shoerecommender.enums.Gender;
import ru.ithub.shoerecommender.model.Brand;
import ru.ithub.shoerecommender.model.Category;
import ru.ithub.shoerecommender.model.Shoe;

import java.util.List;

@Repository
public interface ShoeRepository extends JpaRepository<Shoe, Long> {

    List<Shoe> findByCategory(Category category);

    List<Shoe> findByCategoryId(Long categoryId);

    List<Shoe> findByBrand(Brand brand);

    List<Shoe> findByBrandId(Long brandId);

    List<Shoe> findByGender(Gender gender);

    List<Shoe> findBySeason(String season);

    @Query("SELECT s FROM Shoe s WHERE s.category = :category AND s.id <> :excludeId")
    List<Shoe> findSimilarByCategory(@Param("category") Category category,
                                     @Param("excludeId") Long excludeId);

    List<Shoe> findTop10ByOrderByCreatedAtDesc();

    @Query("SELECT s FROM Shoe s WHERE "
            + "(:categoryId IS NULL OR s.category.id = :categoryId) "
            + "AND (:brandId IS NULL OR s.brand.id = :brandId) "
            + "AND (:gender IS NULL OR s.gender = :gender) "
            + "AND (:season IS NULL OR s.season = :season)")
    List<Shoe> findFiltered(@Param("categoryId") Long categoryId,
                            @Param("brandId") Long brandId,
                            @Param("gender") Gender gender,
                            @Param("season") String season);
}
