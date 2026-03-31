package ru.ithub.shoerecommender.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.ithub.shoerecommender.model.Category;
import ru.ithub.shoerecommender.repository.CategoryRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    @Override
    public List<Category> findAll() {
        return categoryRepository.findAll();
    }
}
