package com.mailvela.platform.vo;

import java.io.Serializable;

public record CurrentUser(long id, String username) implements Serializable {}
