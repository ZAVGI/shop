package ru.ithub.shoerecommender.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ithub.shoerecommender.enums.Gender;
import ru.ithub.shoerecommender.model.Shoe;
import ru.ithub.shoerecommender.repository.ShoeRepository;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ShoeServiceImpl implements ShoeService {

    private static final Logger log = LoggerFactory.getLogger(ShoeServiceImpl.class);

    private final ShoeRepository shoeRepository;

    @Override
    public List<Shoe> findAll() {
        return shoeRepository.findAll();
    }

    @Override
    public Optional<Shoe> findById(Long id) {
        return shoeRepository.findById(id);
    }

    @Override
    public List<Shoe> findFiltered(Long categoryId, Long brandId, Gender gender, String season) {
        return shoeRepository.findFiltered(categoryId, brandId, gender, season);
    }

    @Override
    public List<Shoe> findLatest() {
        return shoeRepository.findTop10ByOrderByCreatedAtDesc();
    }

    @Override
    @Transactional
    public Shoe save(Shoe shoe) {
        Shoe saved = shoeRepository.save(shoe);
        log.info("Создана обувь: id={}, name={}", saved.getId(), saved.getName());
        return saved;
    }

    @Override
    @Transactional
    public Shoe update(Long id, Shoe shoe) {
        Shoe existing = shoeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Обувь не найдена: id=" + id));

        existing.setName(shoe.getName());
        existing.setBrand(shoe.getBrand());
        existing.setCategory(shoe.getCategory());
        existing.setPrice(shoe.getPrice());
        existing.setGender(shoe.getGender());
        existing.setMaterial(shoe.getMaterial());
        existing.setColor(shoe.getColor());
        existing.setSeason(shoe.getSeason());
        existing.setSizes(shoe.getSizes());
        existing.setImageUrl(shoe.getImageUrl());
        existing.setDescription(shoe.getDescription());

        return shoeRepository.save(existing);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        shoeRepository.deleteById(id);
        log.info("Удалена обувь: id={}", id);
    }
}
