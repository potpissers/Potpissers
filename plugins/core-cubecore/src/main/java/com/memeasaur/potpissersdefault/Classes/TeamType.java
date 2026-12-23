package com.memeasaur.potpissersdefault.Classes;

import net.kyori.adventure.text.format.NamedTextColor;

public enum TeamType {
    TEAMMATE(NamedTextColor.GREEN, NamedTextColor.DARK_GREEN),
    ALLY(NamedTextColor.AQUA, NamedTextColor.DARK_AQUA),
    ENEMY(NamedTextColor.RED, NamedTextColor.DARK_RED),
    NEUTRAL(NamedTextColor.YELLOW, NamedTextColor.GOLD),
    FOCUS(NamedTextColor.LIGHT_PURPLE, NamedTextColor.DARK_PURPLE),
    SOLO(NamedTextColor.WHITE, NamedTextColor.GRAY);
    public final NamedTextColor color;
    public final NamedTextColor taggedColor;
    public final String taggedTeamName = this.name() + "_TAGGED";
    TeamType(NamedTextColor color, NamedTextColor taggedColor) {
        this.color = color;
        this.taggedColor = taggedColor;
    }
}
