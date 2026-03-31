package ru.ithub.shoerecommender.init;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.ithub.shoerecommender.enums.Gender;
import ru.ithub.shoerecommender.enums.UserRole;
import ru.ithub.shoerecommender.model.*;
import ru.ithub.shoerecommender.repository.*;

import java.text.Normalizer;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final ShoeRepository shoeRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        createUsers();

        if (shoeRepository.count() > 0) {
            int updated = syncShoeImageUrls();
            log.info("Данные уже инициализированы, обновлено URL изображений: {}", updated);
            return;
        }

        log.info("Инициализация начальных данных...");

        Map<String, Category> categories = createCategories();
        Map<String, Brand> brands = createBrands();
        createShoes(categories, brands);
        syncShoeImageUrls();

        log.info("Инициализация завершена: {} моделей обуви", shoeRepository.count());
    }

    private void createUsers() {
        if (userRepository.existsByEmail("admin@shoe.ru")) {
            return;
        }

        User admin = new User();
        admin.setName("Админ");
        admin.setSurname("Системный");
        admin.setEmail("admin@shoe.ru");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRole(UserRole.ADMIN);
        userRepository.save(admin);

        User user = new User();
        user.setName("Иван");
        user.setSurname("Петров");
        user.setEmail("user@shoe.ru");
        user.setPassword(passwordEncoder.encode("user1234"));
        user.setRole(UserRole.USER);
        userRepository.save(user);
    }

    private Map<String, Category> createCategories() {
        Map<String, Category> map = new HashMap<>();
        String[][] data = {
                {"Кроссовки", "Спортивная обувь для бега и повседневной носки"},
                {"Ботинки", "Высокая обувь для холодного сезона"},
                {"Туфли", "Классическая обувь для деловых и торжественных мероприятий"},
                {"Сандалии", "Открытая обувь для тёплого времени года"},
                {"Кеды", "Лёгкая спортивная обувь на плоской подошве"},
                {"Сапоги", "Высокая обувь с голенищем для зимы и осени"},
                {"Мокасины", "Мягкая обувь без шнуровки для комфортной носки"},
                {"Слипоны", "Обувь без застёжек для повседневной носки"}
        };
        for (String[] row : data) {
            Category cat = new Category();
            cat.setName(row[0]);
            cat.setDescription(row[1]);
            map.put(row[0], categoryRepository.save(cat));
        }
        return map;
    }

    private Map<String, Brand> createBrands() {
        Map<String, Brand> map = new HashMap<>();
        String[][] data = {
                {"Nike", "США", "Мировой лидер спортивной обуви и одежды"},
                {"Adidas", "Германия", "Немецкий бренд спортивной обуви и экипировки"},
                {"Puma", "Германия", "Спортивная обувь и аксессуары"},
                {"New Balance", "США", "Комфортная спортивная обувь с технологиями амортизации"},
                {"Reebok", "Великобритания", "Обувь для фитнеса и повседневной носки"},
                {"Converse", "США", "Культовые кеды и повседневная обувь"},
                {"Timberland", "США", "Прочные ботинки и обувь для активного отдыха"},
                {"Dr. Martens", "Великобритания", "Ботинки и обувь в стиле гранж"},
                {"Vans", "США", "Скейтерская и повседневная обувь"},
                {"ASICS", "Япония", "Профессиональная беговая обувь"}
        };
        for (String[] row : data) {
            Brand brand = new Brand();
            brand.setName(row[0]);
            brand.setCountry(row[1]);
            brand.setDescription(row[2]);
            map.put(row[0], brandRepository.save(brand));
        }
        return map;
    }

    private void createShoes(Map<String, Category> cats, Map<String, Brand> brands) {
        shoe(cats.get("Кроссовки"), brands.get("Nike"), "Nike Air Max 90", 12990.0, Gender.MALE, "Кожа", "Белый", "Всесезон", "40,41,42,43,44,45", "Легендарные кроссовки с видимой воздушной подушкой Air Max");
        shoe(cats.get("Кроссовки"), brands.get("Nike"), "Nike Air Force 1", 11490.0, Gender.UNISEX, "Кожа", "Белый", "Всесезон", "36,37,38,39,40,41,42,43,44", "Классические кроссовки, ставшие иконой уличного стиля");
        shoe(cats.get("Кроссовки"), brands.get("Nike"), "Nike Revolution 6", 6990.0, Gender.FEMALE, "Текстиль", "Розовый", "Лето", "36,37,38,39,40", "Лёгкие беговые кроссовки для ежедневных тренировок");
        shoe(cats.get("Кроссовки"), brands.get("Nike"), "Nike Dunk Low", 13990.0, Gender.UNISEX, "Кожа", "Чёрный", "Всесезон", "37,38,39,40,41,42,43", "Культовые кроссовки в ретро-стиле");

        shoe(cats.get("Кроссовки"), brands.get("Adidas"), "Adidas Ultraboost 22", 16990.0, Gender.MALE, "Текстиль", "Чёрный", "Всесезон", "40,41,42,43,44,45", "Премиальные беговые кроссовки с технологией Boost");
        shoe(cats.get("Кроссовки"), brands.get("Adidas"), "Adidas Stan Smith", 9990.0, Gender.UNISEX, "Кожа", "Белый", "Всесезон", "36,37,38,39,40,41,42,43,44", "Легендарные кроссовки в минималистичном дизайне");
        shoe(cats.get("Кроссовки"), brands.get("Adidas"), "Adidas Gazelle", 10990.0, Gender.FEMALE, "Замша", "Голубой", "Демисезон", "36,37,38,39,40", "Ретро-кроссовки из натуральной замши");

        shoe(cats.get("Кроссовки"), brands.get("Puma"), "Puma RS-X", 11490.0, Gender.MALE, "Текстиль", "Серый", "Всесезон", "40,41,42,43,44", "Массивные кроссовки в футуристичном дизайне");
        shoe(cats.get("Кроссовки"), brands.get("Puma"), "Puma Cali Star", 8990.0, Gender.FEMALE, "Кожа", "Белый", "Лето", "36,37,38,39,40", "Элегантные кроссовки на платформе");

        shoe(cats.get("Кроссовки"), brands.get("New Balance"), "New Balance 574", 10990.0, Gender.UNISEX, "Замша", "Серый", "Всесезон", "37,38,39,40,41,42,43,44", "Классическая модель с превосходной амортизацией");
        shoe(cats.get("Кроссовки"), brands.get("New Balance"), "New Balance 530", 12490.0, Gender.MALE, "Текстиль", "Белый", "Всесезон", "40,41,42,43,44,45", "Ретро-беговые кроссовки с технологией ABZORB");

        shoe(cats.get("Кроссовки"), brands.get("Reebok"), "Reebok Classic Leather", 8490.0, Gender.UNISEX, "Кожа", "Белый", "Всесезон", "36,37,38,39,40,41,42,43", "Классические кроссовки из натуральной кожи");

        shoe(cats.get("Кроссовки"), brands.get("ASICS"), "ASICS Gel-Kayano 29", 17490.0, Gender.MALE, "Текстиль", "Синий", "Всесезон", "40,41,42,43,44,45", "Профессиональные беговые кроссовки с гелевой амортизацией");
        shoe(cats.get("Кроссовки"), brands.get("ASICS"), "ASICS Gel-Nimbus 25", 15990.0, Gender.FEMALE, "Текстиль", "Фиолетовый", "Всесезон", "36,37,38,39,40", "Максимально комфортные кроссовки для длительного бега");

        shoe(cats.get("Кеды"), brands.get("Converse"), "Converse Chuck Taylor All Star", 6490.0, Gender.UNISEX, "Текстиль", "Чёрный", "Лето", "36,37,38,39,40,41,42,43,44", "Легендарные высокие кеды из канваса");
        shoe(cats.get("Кеды"), brands.get("Converse"), "Converse Chuck 70", 8990.0, Gender.UNISEX, "Текстиль", "Бежевый", "Демисезон", "37,38,39,40,41,42,43", "Премиальная версия классических кедов");
        shoe(cats.get("Кеды"), brands.get("Vans"), "Vans Old Skool", 7490.0, Gender.UNISEX, "Замша", "Чёрный", "Лето", "36,37,38,39,40,41,42,43,44", "Культовые кеды для скейтбординга");
        shoe(cats.get("Кеды"), brands.get("Vans"), "Vans Sk8-Hi", 8490.0, Gender.MALE, "Замша", "Коричневый", "Демисезон", "40,41,42,43,44", "Высокие кеды с поддержкой голеностопа");

        shoe(cats.get("Ботинки"), brands.get("Timberland"), "Timberland 6-Inch Premium", 18990.0, Gender.MALE, "Кожа", "Жёлтый", "Зима", "40,41,42,43,44,45", "Водонепроницаемые ботинки из нубука");
        shoe(cats.get("Ботинки"), brands.get("Timberland"), "Timberland Nellie", 15990.0, Gender.FEMALE, "Кожа", "Розовый", "Зима", "36,37,38,39,40", "Женские ботинки из нубука с утеплением");
        shoe(cats.get("Ботинки"), brands.get("Dr. Martens"), "Dr. Martens 1460", 19990.0, Gender.UNISEX, "Кожа", "Чёрный", "Демисезон", "36,37,38,39,40,41,42,43,44,45", "Культовые 8-луночные ботинки из гладкой кожи");
        shoe(cats.get("Ботинки"), brands.get("Dr. Martens"), "Dr. Martens 1461", 17990.0, Gender.UNISEX, "Кожа", "Бордовый", "Демисезон", "37,38,39,40,41,42,43", "Классические туфли-ботинки на шнуровке");
        shoe(cats.get("Ботинки"), brands.get("Dr. Martens"), "Dr. Martens Jadon", 24990.0, Gender.FEMALE, "Кожа", "Чёрный", "Демисезон", "36,37,38,39,40", "Ботинки на платформе с жёлтой строчкой");

        shoe(cats.get("Туфли"), brands.get("Dr. Martens"), "Dr. Martens Adrian", 18490.0, Gender.MALE, "Кожа", "Чёрный", "Всесезон", "40,41,42,43,44", "Лоферы с фирменной подошвой AirWair");

        shoe(cats.get("Сандалии"), brands.get("Nike"), "Nike Canyon Sandal", 7990.0, Gender.MALE, "Синтетика", "Чёрный", "Лето", "40,41,42,43,44", "Спортивные сандалии с мягкой стелькой");
        shoe(cats.get("Сандалии"), brands.get("Adidas"), "Adidas Adilette", 4490.0, Gender.UNISEX, "Синтетика", "Чёрный", "Лето", "36,37,38,39,40,41,42,43,44", "Классические шлёпанцы для бассейна и пляжа");
        shoe(cats.get("Сандалии"), brands.get("Puma"), "Puma Leadcat 2.0", 3990.0, Gender.FEMALE, "Синтетика", "Розовый", "Лето", "36,37,38,39,40", "Лёгкие шлёпанцы для повседневной носки");

        shoe(cats.get("Сапоги"), brands.get("Timberland"), "Timberland Mount Hope", 21990.0, Gender.FEMALE, "Кожа", "Коричневый", "Зима", "36,37,38,39,40", "Тёплые зимние сапоги с мехом");

        shoe(cats.get("Мокасины"), brands.get("Puma"), "Puma Drift Cat", 7990.0, Gender.MALE, "Кожа", "Чёрный", "Всесезон", "40,41,42,43,44", "Мокасины в стиле автоспорт");
        shoe(cats.get("Мокасины"), brands.get("Reebok"), "Reebok Club C Slip-On", 6990.0, Gender.FEMALE, "Кожа", "Белый", "Лето", "36,37,38,39,40", "Удобные мокасины на каждый день");

        shoe(cats.get("Слипоны"), brands.get("Vans"), "Vans Classic Slip-On", 6490.0, Gender.UNISEX, "Текстиль", "Чёрный", "Лето", "36,37,38,39,40,41,42,43", "Классические слипоны с шахматным узором");
        shoe(cats.get("Слипоны"), brands.get("Nike"), "Nike Court Legacy Slip", 6990.0, Gender.FEMALE, "Текстиль", "Белый", "Лето", "36,37,38,39,40", "Минималистичные слипоны для тёплой погоды");

        shoe(cats.get("Кроссовки"), brands.get("Nike"), "Nike ZoomX Vaporfly", 24990.0, Gender.MALE, "Текстиль", "Зелёный", "Всесезон", "40,41,42,43,44,45", "Соревновательные кроссовки для марафона");
        shoe(cats.get("Кроссовки"), brands.get("Adidas"), "Adidas NMD R1", 14990.0, Gender.UNISEX, "Текстиль", "Чёрный", "Всесезон", "37,38,39,40,41,42,43,44", "Стильные кроссовки с технологией Boost");
        shoe(cats.get("Кроссовки"), brands.get("New Balance"), "New Balance 327", 11990.0, Gender.FEMALE, "Замша", "Зелёный", "Демисезон", "36,37,38,39,40", "Ретро-кроссовки с крупным логотипом N");
        shoe(cats.get("Кеды"), brands.get("Converse"), "Converse One Star", 7490.0, Gender.MALE, "Замша", "Зелёный", "Демисезон", "40,41,42,43,44", "Замшевые кеды со звездой");

        shoe(cats.get("Ботинки"), brands.get("Timberland"), "Timberland Euro Sprint", 16990.0, Gender.MALE, "Кожа", "Чёрный", "Зима", "40,41,42,43,44,45", "Спортивные ботинки для зимних прогулок");
        shoe(cats.get("Сапоги"), brands.get("Dr. Martens"), "Dr. Martens 1914", 22990.0, Gender.UNISEX, "Кожа", "Чёрный", "Зима", "37,38,39,40,41,42,43,44", "Высокие 14-луночные сапоги");

        shoe(cats.get("Туфли"), brands.get("Reebok"), "Reebok Classic Nylon", 5990.0, Gender.MALE, "Текстиль", "Серый", "Всесезон", "40,41,42,43,44", "Лёгкие повседневные туфли в спортивном стиле");
        shoe(cats.get("Кроссовки"), brands.get("Puma"), "Puma Suede Classic", 8490.0, Gender.UNISEX, "Замша", "Синий", "Демисезон", "37,38,39,40,41,42,43", "Культовые замшевые кроссовки");

        shoe(cats.get("Сандалии"), brands.get("New Balance"), "New Balance 750", 5990.0, Gender.MALE, "Синтетика", "Серый", "Лето", "40,41,42,43,44", "Спортивные сандалии для активного отдыха");
    }

    private void shoe(Category category, Brand brand, String name, Double price,
                      Gender gender, String material, String color, String season,
                      String sizes, String description) {
        Shoe shoe = new Shoe();
        shoe.setCategory(category);
        shoe.setBrand(brand);
        shoe.setName(name);
        shoe.setPrice(price);
        shoe.setGender(gender);
        shoe.setMaterial(material);
        shoe.setColor(color);
        shoe.setSeason(season);
        shoe.setSizes(sizes);
        shoe.setImageUrl(resolveImageUrl(name));
        shoe.setDescription(description);
        shoeRepository.save(shoe);
    }

    private int syncShoeImageUrls() {
        List<Shoe> shoes = shoeRepository.findAll();
        int updated = 0;
        for (Shoe shoe : shoes) {
            String resolvedUrl = resolveImageUrl(shoe.getName());
            if (!resolvedUrl.equals(shoe.getImageUrl())) {
                shoe.setImageUrl(resolvedUrl);
                updated++;
            }
        }
        return updated;
    }

    private String resolveImageUrl(String shoeName) {
        return "/images/products/" + slugify(shoeName) + ".jpg";
    }

    private String slugify(String value) {
        String normalized = Normalizer.normalize(value, Normalizer.Form.NFKD)
                .replaceAll("\\p{M}", "");
        return normalized
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
    }
}
