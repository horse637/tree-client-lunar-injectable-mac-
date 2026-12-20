package me.horse.ui.render;

import me.horse.module.Category;

// lucide codepoints, see assets/tree/fonts/LICENSE-lucide.txt
public final class Icons {
    public static final char SEARCH = '\ue151';
    public static final char SWORDS = '\ue2b4';
    public static final char FOOTPRINTS = '\ue3b9';
    public static final char USER = '\ue19f';
    public static final char EYE = '\ue0ba';
    public static final char EYE_OFF = '\ue0bb';
    public static final char LAYERS = '\ue529';
    public static final char FOLDER = '\ue0d7';
    public static final char PALETTE = '\ue1dd';
    public static final char SETTINGS = '\ue154';
    public static final char CHEVRON_RIGHT = '\ue06f';
    public static final char CHEVRON_DOWN = '\ue06d';
    public static final char MORE = '\ue0b7';
    public static final char KEYBOARD = '\ue284';
    public static final char CHECK = '\ue06c';
    public static final char PLUS = '\ue13d';
    public static final char TRASH = '\ue18e';
    public static final char SAVE = '\ue14d';
    public static final char LOAD = '\ue0b2';
    public static final char CLOSE = '\ue1b2';
    public static final char INBOX = '\ue0f7';
    public static final char SLIDERS = '\ue29a';
    public static final char ZAP = '\ue1b4';
    public static final char CROSSHAIR = '\ue0ac';
    public static final char MOVE = '\ue121';

    static final String ALL = new String(new char[]{
            SEARCH, SWORDS, FOOTPRINTS, USER, EYE, EYE_OFF, LAYERS, FOLDER, PALETTE, SETTINGS,
            CHEVRON_RIGHT, CHEVRON_DOWN, MORE, KEYBOARD, CHECK, PLUS, TRASH, SAVE, LOAD, CLOSE,
            INBOX, SLIDERS, ZAP, CROSSHAIR, MOVE
    });

    private Icons() {
    }

    public static char of(Category category) {
        switch (category) {
            case COMBAT: return SWORDS;
            case MOVEMENT: return FOOTPRINTS;
            case PLAYER: return USER;
            case RENDER: return EYE;
            default: return LAYERS;
        }
    }
}
