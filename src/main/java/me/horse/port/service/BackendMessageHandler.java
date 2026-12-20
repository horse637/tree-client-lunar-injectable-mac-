package me.horse.port.service;

public interface BackendMessageHandler {
    void onDisconnect();
    void onConnect();
}
