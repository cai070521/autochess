package com.autochess.autochessclient.service;

import com.autochess.autochessclient.model.ApiResult;
import com.autochess.autochessclient.model.AuthSession;

public interface AuthService {
    /** 阻塞调用：只能在后台线程跑，不许在 FX 线程调用。 */
    ApiResult<AuthSession> login(String username, String password);
}