package ru.ithub.shoerecommender.service;

import ru.ithub.shoerecommender.enums.Gender;
import ru.ithub.shoerecommender.model.Shoe;

import java.util.List;
import java.util.Optional;

public interface ShoeService {

    List<Shoe> findAll();

    Optional<Shoe> findById(Long id);

    List<Shoe> findFiltered(Long categoryId, Long brandId, Gender gender, String season);

    List<Shoe> findLatest();

    Shoe save(Shoe shoe);

    Shoe update(Long id, Shoe shoe);

    void delete(Long id);
}
