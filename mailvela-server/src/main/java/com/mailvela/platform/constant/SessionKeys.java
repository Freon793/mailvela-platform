package com.mailvela.platform.constant;

/**
 * 登录控制器与权限拦截器共用的会话属性键。
 */
public final class SessionKeys {

    /**
     * 登录成功后写入的 {@link com.mailvela.platform.vo.CurrentUser}。
     */
    public static final String CURRENT_USER = "currentUser";

    private SessionKeys() {
    }
}
