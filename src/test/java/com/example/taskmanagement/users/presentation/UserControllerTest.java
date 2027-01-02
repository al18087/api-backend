package com.example.taskmanagement.users.presentation;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.taskmanagement.common.domain.Page;
import com.example.taskmanagement.users.application.UserService;
import com.example.taskmanagement.users.domain.EmailAlreadyUsedException;
import com.example.taskmanagement.users.domain.User;
import com.example.taskmanagement.users.domain.UserNotFoundException;
import java.time.OffsetDateTime;
import java.util.List;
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
        when(userService.createUser("Taro", "taro@example.com")).thenThrow(new EmailAlreadyUsedException());

        mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Taro\",\"email\":\"taro@example.com\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EMAIL_ALREADY_USED"))
                .andExpect(jsonPath("$.details").doesNotExist());
    }

    @Test
    void 作成時に入力が不正だと400と項目名を返す() throws Exception {
        mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Taro\",\"email\":\"invalid\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.details.length()").value(1))
                .andExpect(jsonPath("$.details[0].field").value("email"));

        verifyNoInteractions(userService);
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
                .andExpect(jsonPath("$.code").value("USER_NOT_FOUND"))
                .andExpect(jsonPath("$.details").doesNotExist());
    }

    @Test
    void 更新すると200と更新後のユーザーを返す() throws Exception {
        var createdAt = OffsetDateTime.parse("2026-01-01T00:00:00Z");
        var updatedAt = OffsetDateTime.parse("2026-01-02T00:00:00Z");
        when(userService.updateUser(1, "Jiro", "jiro@example.com"))
                .thenReturn(new User(1, "Jiro", "jiro@example.com", createdAt, updatedAt));

        mockMvc.perform(put("/users/1").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Jiro\",\"email\":\"jiro@example.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Jiro"))
                .andExpect(jsonPath("$.email").value("jiro@example.com"))
                .andExpect(jsonPath("$.createdAt").value("2026-01-01T00:00:00Z"))
                .andExpect(jsonPath("$.updatedAt").value("2026-01-02T00:00:00Z"));
    }

    @Test
    void 更新時に入力が不正だと400と項目名を返す() throws Exception {
        mockMvc.perform(put("/users/1").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"\",\"email\":\"taro@example.com\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.details.length()").value(1))
                .andExpect(jsonPath("$.details[0].field").value("name"));

        verifyNoInteractions(userService);
    }

    @Test
    void 更新時にユーザーIDが数値でないと400とパラメータ名を返す() throws Exception {
        mockMvc.perform(put("/users/abc").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Taro\",\"email\":\"taro@example.com\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"))
                .andExpect(jsonPath("$.message").value("userId の形式が正しくありません"))
                .andExpect(jsonPath("$.details").doesNotExist());

        verifyNoInteractions(userService);
    }

    @Test
    void 更新時にJSONが壊れていると400を返す() throws Exception {
        mockMvc.perform(put("/users/1").contentType(MediaType.APPLICATION_JSON)
                .content("{broken"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST_BODY"))
                .andExpect(jsonPath("$.message").value("リクエストボディの形式が正しくありません"))
                .andExpect(jsonPath("$.details").doesNotExist());

        verifyNoInteractions(userService);
    }

    @Test
    void 存在しないユーザーを更新すると404を返す() throws Exception {
        when(userService.updateUser(99, "Taro", "taro@example.com")).thenThrow(new UserNotFoundException(99));

        mockMvc.perform(put("/users/99").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Taro\",\"email\":\"taro@example.com\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("USER_NOT_FOUND"));
    }

    @Test
    void 更新時にメールアドレスが重複すると409を返す() throws Exception {
        when(userService.updateUser(1, "Taro", "jiro@example.com")).thenThrow(new EmailAlreadyUsedException());

        mockMvc.perform(put("/users/1").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Taro\",\"email\":\"jiro@example.com\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EMAIL_ALREADY_USED"));
    }

    @Test
    void 一覧とページング情報を返す() throws Exception {
        var now = OffsetDateTime.parse("2026-01-01T00:00:00Z");
        when(userService.listUsers(1, 10)).thenReturn(
                new Page<>(List.of(new User(11, "Taro", "taro@example.com", now, now)), 1, 10, 11));

        mockMvc.perform(get("/users").param("page", "1").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].id").value(11))
                .andExpect(jsonPath("$.pageInfo.page").value(1))
                .andExpect(jsonPath("$.pageInfo.size").value(10))
                .andExpect(jsonPath("$.pageInfo.totalElements").value(11))
                .andExpect(jsonPath("$.pageInfo.totalPages").value(2));
    }

    @Test
    void 一覧取得でページを指定しないと先頭ページを20件で取得する() throws Exception {
        when(userService.listUsers(0, 20)).thenReturn(new Page<>(List.of(), 0, 20, 0));

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isEmpty())
                .andExpect(jsonPath("$.pageInfo.page").value(0))
                .andExpect(jsonPath("$.pageInfo.size").value(20))
                .andExpect(jsonPath("$.pageInfo.totalPages").value(0));
    }

    @Test
    void 一覧取得でページが負数だと400とパラメータ名を返す() throws Exception {
        mockMvc.perform(get("/users").param("page", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.details.length()").value(1))
                .andExpect(jsonPath("$.details[0].field").value("page"));

        verifyNoInteractions(userService);
    }

    @Test
    void 未実装の操作は501を返す() throws Exception {
        mockMvc.perform(delete("/users/1")).andExpect(status().isNotImplemented());
    }
}
