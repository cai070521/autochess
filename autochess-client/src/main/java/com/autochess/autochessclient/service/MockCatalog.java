package com.autochess.autochessclient.service;

import com.autochess.autochessclient.model.HeroSummary;

import java.util.List;

/** Mock 英雄目录（12 条）。heroId/theme/heroClass 以 B 的 HeroConfig 为准。 */
public final class MockCatalog {

    private MockCatalog() {
    }

    public static List<HeroSummary> heroes() {
        return List.of(
                new HeroSummary("HS-01", "马超", "三国", "刺客", 1, 100, "血噬突袭", "嗜血", "低血瞬移；撕咬 4 跳"),
                new HeroSummary("HS-02", "许褚", "三国", "坦克", 1, 100, "裸衣护阵", "虎卫", "替伤 50%（按自身防御）；每回合 2 次"),
                new HeroSummary("HS-03", "甘宁", "三国", "刺客", 1, 100, "锦帆突袭", "劫掠", "50/50 分支；追加攻击"),
                new HeroSummary("HS-04", "夏侯渊", "三国", "射手", 1, 100, "神速连射", "伤害转移", "转移同步、不二次结算"),
                new HeroSummary("HS-05", "红孩儿", "西游", "法师", 1, 100, "三昧火环", "火地", "火环 + 火地持续伤害"),
                new HeroSummary("HS-06", "孙悟空", "西游", "战士", 1, 100, "毫毛分身", "斗战", "分身 80/20；上限 8 秒"),
                new HeroSummary("HS-07", "观音", "西游", "辅助", 1, 100, "甘露", "净化", "甘露叠至 3 层；净化"),
                new HeroSummary("HS-08", "白骨精", "西游", "法师", 1, 100, "白骨伪装", "蚀骨", "伪装：AOE −25%，Boss 无效"),
                new HeroSummary("HS-09", "莫甘娜", "西方", "法师", 1, 100, "暗影仆从", "灵魂领域", "仆从上限 3；领域；击杀护盾"),
                new HeroSummary("HS-10", "炽天使", "西方", "辅助", 1, 100, "圣光复生", "永恒炽焰", "≤10% 血量补满；15 秒延迟死亡"),
                new HeroSummary("HS-11", "艾琳", "西方", "射手", 1, 100, "三箭陷阱", "猎手本能", "陷阱 3 次重生；三箭齐发"),
                new HeroSummary("HS-12", "罗兰", "西方", "战士", 1, 100, "圣盾", "伤口", "伤口叠加；圣盾叠加")
        );
    }
}
