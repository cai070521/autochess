package com.autochess.autochessclient.service;

import com.autochess.autochessclient.model.ApiResult;
import com.autochess.autochessclient.model.PlayerAsset;

import java.util.function.Consumer;

public interface AssetService {

    ApiResult<PlayerAsset> fetch(String token);

    /** 订阅资产变化（回调可能来自任意线程）。 */
    void subscribe(Consumer<PlayerAsset> listener);
}