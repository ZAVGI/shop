package ru.ithub.shoerecommender.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.ithub.shoerecommender.model.Brand;

@Repository
public interface BrandRepository extends JpaRepository<Brand, Long> {
}
