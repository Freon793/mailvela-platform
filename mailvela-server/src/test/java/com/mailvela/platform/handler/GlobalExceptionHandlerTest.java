package com.mailvela.platform.handler;

import com.mailvela.platform.dto.AdminCreateUserRequest;
import com.mailvela.platform.enums.ErrorCode;
import com.mailvela.platform.exception.BusinessException;
import com.mailvela.platform.vo.ApiError;
import jakarta.validation.Valid;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler globalExceptionHandler = new GlobalExceptionHandler();

    @ParameterizedTest
    @CsvSource({
            "USERNAME_ALREADY_EXISTS, 用户名已被使用",
            "EMAIL_ALREADY_EXISTS, 邮箱已被注册"
    })
    void shouldReturnConflictForDuplicateField(ErrorCode errorCode, String expectedMessage) {
        BusinessException exception = new BusinessException(errorCode);

        ResponseEntity<ApiError> response = globalExceptionHandler.handleBusinessException(exception);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(expectedMessage, response.getBody().message());
    }

    @Test
    void shouldPreserveOriginalException() {
        RuntimeException cause = new RuntimeException("原始异常信息");
        BusinessException exception = new BusinessException(ErrorCode.ACCOUNT_ALREADY_EXISTS, cause);

        assertSame(cause, exception.getCause());
        assertEquals("账号已存在", exception.getMessage());
    }

    @Test
    void shouldReturnPublicMessageForConflict() throws Exception {
        mockMvc().perform(post("/test/users").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"member01","email":"member01@example.com"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("账号已存在"))
                .andExpect(jsonPath("$.cause").doesNotExist());
    }

    @Test
    void shouldReturnFieldValidationMessage() throws Exception {
        mockMvc().perform(post("/test/users").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"member01","email":"invalid"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("邮箱格式不正确"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "{", "[]"})
    void shouldReturnJsonForUnreadableBody(String body) throws Exception {
        mockMvc().perform(post("/test/users").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("请求体缺失或格式错误"));
    }

    private MockMvc mockMvc() {
        return MockMvcBuilders.standaloneSetup(new TestController())
                .setControllerAdvice(globalExceptionHandler)
                .build();
    }

    // 只在测试中模拟业务冲突，验证 MVC 参数绑定、校验和异常映射。
    @TestComponent
    @RestController
    static class TestController {
        @PostMapping("/test/users")
        void create(@Valid @RequestBody AdminCreateUserRequest request) {
            throw new BusinessException(ErrorCode.ACCOUNT_ALREADY_EXISTS, new RuntimeException("内部错误详情"));
        }
    }
}
