package com.mailvela.platform.vo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Spring MVC 默认错误响应中的常用字段，具体字段由服务配置决定")
public record HttpError(Integer status, String error, String path) {}
