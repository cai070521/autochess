package com.autochess.autochessclient.model;

/** 玩家资产（字段和 D1 冻结的 mock/player-assets.json 一致）。 */
public record PlayerAsset(String playerId, String displayName, int gold, int level, int exp, int gems) {

    public PlayerAsset withGold(int newGold) {
        return new PlayerAsset(playerId, displayName, newGold, level, exp, gems);
    }

    public PlayerAsset withLevel(int newLevel) {
        return new PlayerAsset(playerId, displayName, gold, newLevel, exp, gems);
    }
}