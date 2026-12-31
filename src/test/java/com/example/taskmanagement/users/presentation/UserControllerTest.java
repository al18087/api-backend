package com.example.taskmanagement.users.presentation;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.taskmanagement.users.application.UserService;
import com.example.taskmanagement.users.domain.EmailAlreadyUsedException;
import com.example.taskmanagement.users.domain.User;
import com.example.taskmanagement.users.domain.UserNotFoundException;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void 作成すると201とLocationを返す() throws Exception {
        var now = OffsetDateTime.parse("2026-01-01T00:00:00Z");
        when(userService.createUser("Taro", "taro@example.com"))
                .thenReturn(new User(1, "Taro", "taro@example.com", now, now));

        mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Taro\",\"email\":\"taro@example.com\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/users/1"))
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void メールアドレスが重複すると409を返す() throws Exception {
        when(userService.createUser("Taro", "taro@example.com")).thenThrow(new EmailAlreadyUsedException("taro@example.com"));

        mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Taro\",\"email\":\"taro@example.com\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EMAIL_ALREADY_USED"));
    }

    @Test
    void ユーザーを返す() throws Exception {
        var now = OffsetDateTime.parse("2026-01-01T00:00:00Z");
        when(userService.getUser(1)).thenReturn(new User(1, "Taro", "taro@example.com", now, now));

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("taro@example.com"))
                .andExpect(jsonPath("$.createdAt").value("2026-01-01T00:00:00Z"));
    }

    @Test
    void 存在しないユーザーは404とエラーコードを返す() throws Exception {
        when(userService.getUser(99)).thenThrow(new UserNotFoundException(99));

        mockMvc.perform(get("/users/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("USER_NOT_FOUND"));
    }

    @Test
    void 未実装の操作は501を返す() throws Exception {
        mockMvc.perform(get("/users")).andExpect(status().isNotImplemented());
    }
}
