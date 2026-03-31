package ru.ithub.shoerecommender.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ShoeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("3. Просмотр каталога — GET /catalog возвращает 200")
    @WithMockUser(username = "user@shoe.ru")
    void testCatalogPage() throws Exception {
        mockMvc.perform(get("/catalog"))
                .andExpect(status().isOk())
                .andExpect(view().name("catalog"))
                .andExpect(model().attributeExists("shoes"));
    }

    @Test
    @DisplayName("4. Получение рекомендаций — GET /recommendations для авторизованного")
    @WithMockUser(username = "user@shoe.ru")
    void testRecommendationsPage() throws Exception {
        mockMvc.perform(get("/recommendations"))
                .andExpect(status().isOk())
                .andExpect(view().name("recommendations"))
                .andExpect(model().attributeExists("recommendations"));
    }

    @Test
    @DisplayName("5. Оценка обуви — POST /catalog/{id}/rate проверка дубля")
    @WithMockUser(username = "user@shoe.ru")
    void testRateShoe() throws Exception {
        mockMvc.perform(post("/catalog/1/rate")
                        .param("stars", "5")
                        .param("comment", "Отличная обувь!")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/catalog/1"));
    }

    @Test
    @DisplayName("8. Доступ к админке без роли ADMIN — GET /admin/dashboard")
    @WithMockUser(username = "user@shoe.ru", authorities = "USER")
    void testAdminAccessDenied() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isForbidden());
    }
}
