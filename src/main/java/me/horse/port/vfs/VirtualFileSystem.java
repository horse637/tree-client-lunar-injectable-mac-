package me.horse.port.vfs;

public final class VirtualFileSystem {
    public static final VirtualFileSystem INSTANCE = new VirtualFileSystem();
    public static Runnable onDirty = () -> { };
    public boolean loading;

    public void markDirty() {
        onDirty.run();
    }

    public void onSettingChange(Object event) {
        markDirty();
    }
}
