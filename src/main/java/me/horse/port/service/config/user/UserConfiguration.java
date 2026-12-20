package me.horse.port.service.config.user;

public final class UserConfiguration {
    public static final UserConfiguration INSTANCE = new UserConfiguration();
    public long timestamp;

    public static boolean isUserSetting(Object setting) {
        return false;
    }
}
