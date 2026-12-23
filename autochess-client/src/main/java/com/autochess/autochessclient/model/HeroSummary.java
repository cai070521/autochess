package com.autochess.autochessclient.model;

/** 英雄展示摘要；heroId/theme/heroClass 必须和 B 的 HeroConfig 对齐。 */
public record HeroSummary(String heroId, String name, String theme, String heroClass,
                          int star, int energyMax,
                          String activeSkill, String passiveSkill, String skillSummary) {
}