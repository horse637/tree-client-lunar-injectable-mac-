package me.horse.port.event;

public final class SettingChangeEvent extends Event {
    public me.horse.port.setting.Setting<?> setting;
    public Object value;

    public SettingChangeEvent(me.horse.port.setting.Setting<?> setting, Object value) {
        this.setting = setting;
        this.value = value;
    }
}
