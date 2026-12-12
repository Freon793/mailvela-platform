package com.mailvela.platform.controller.user;

import com.mailvela.platform.constant.SessionKeys;
import com.mailvela.platform.dto.LoginRequest;
import com.mailvela.platform.service.LoginService;
import com.mailvela.platform.vo.CurrentUser;
import com.mailvela.platform.vo.ApiError;
import com.mailvela.platform.vo.HttpError;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Tag(name = "会话")
@ApiResponse(responseCode = "500", description = "服务内部错误",
        content = @Content(mediaType = "application/json", schema = @Schema(implementation = HttpError.class)))
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final LoginService loginService;

    public AuthController(LoginService loginService) {
        this.loginService = loginService;
    }

    @Operation(operationId = "login", summary = "用户名密码登录", responses = {
            @ApiResponse(responseCode = "200", description = "认证成功并建立会话", headers = @Header(name = "Set-Cookie",
                    description = "JSESSIONID 会话 Cookie，HttpOnly、SameSite=Strict", schema = @Schema(type = "string")),
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CurrentUser.class))),
            @ApiResponse(responseCode = "400", description = "输入无效或 JSON 无法解析",
                    content = @Content(mediaType = "application/json", schema = @Schema(anyOf = {ApiError.class, HttpError.class}))),
            @ApiResponse(responseCode = "401", description = "用户名或密码错误",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "415", description = "需要 application/json",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = HttpError.class)))
    })
    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> login(@RequestBody LoginRequest input, HttpServletRequest request) {
        if (input.username() == null || input.username().isBlank() || input.username().length() > 64
                || input.password() == null || input.password().isEmpty()
                || input.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            return ResponseEntity.badRequest().body(new ApiError("请输入有效的用户名和密码"));
        }

        Optional<CurrentUser> user = loginService.authenticate(input.username().strip(), input.password());
        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiError("用户名或密码错误"));
        }

        HttpSession session = request.getSession();
        request.changeSessionId();
        session.setAttribute(SessionKeys.CURRENT_USER, user.get());
        return ResponseEntity.ok(user.get());
    }

    @Operation(operationId = "getCurrentUser", summary = "读取当前用户",
            security = @SecurityRequirement(name = "sessionCookie"), responses = {
            @ApiResponse(responseCode = "200", description = "当前会话用户",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CurrentUser.class))),
            @ApiResponse(responseCode = "401", description = "请先登录",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    @GetMapping("/me")
    public ResponseEntity<?> currentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(SessionKeys.CURRENT_USER) instanceof CurrentUser user) {
            return ResponseEntity.ok(user);
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiError("请先登录"));
    }

    @Operation(operationId = "logout", summary = "退出当前会话",
            description = "会话已失效时同样返回 204。客户端以 application/json 提交空对象。",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
            responses = {
            @ApiResponse(responseCode = "204", description = "会话已结束，无响应体",
                    content = @Content),
            @ApiResponse(responseCode = "415", description = "需要 application/json",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = HttpError.class)))
    })
    @PostMapping(value = "/logout", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ResponseEntity.noContent().build();
    }
}
