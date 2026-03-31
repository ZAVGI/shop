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
class WebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("1. Регистрация нового пользователя — POST /register")
    void testRegisterNewUser() throws Exception {
        String uniqueEmail = "test_" + System.currentTimeMillis() + "@shoe.ru";

        mockMvc.perform(post("/register")
                        .param("name", "Тест")
                        .param("surname", "Тестовый")
                        .param("email", uniqueEmail)
                        .param("password", "test12345")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("2. Вход в систему — GET /login возвращает страницу")
    void testLoginPage() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));
    }

    @Test
    @DisplayName("6. Доступ без аутентификации — GET /main редиректит на login")
    void testUnauthenticatedAccessRedirectsToLogin() throws Exception {
        mockMvc.perform(get("/main"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @DisplayName("7. Валидация пустых данных при регистрации")
    void testRegisterWithEmptyFieldsReturnsError() throws Exception {
        mockMvc.perform(post("/register")
                        .param("name", "")
                        .param("surname", "")
                        .param("email", "")
                        .param("password", "")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("register"));
    }
}
