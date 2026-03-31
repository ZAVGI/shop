package ru.ithub.shoerecommender.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.ithub.shoerecommender.model.Brand;
import ru.ithub.shoerecommender.repository.BrandRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BrandServiceImpl implements BrandService {

    private final BrandRepository brandRepository;

    @Override
    public List<Brand> findAll() {
        return brandRepository.findAll();
    }
}
