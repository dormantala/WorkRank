package ru.workrank.model;

import java.util.UUID;

/** A single submitted work, including the location and view direction of its screenshot. */
public final class WorkEntry {
    public String id;
    public String nickname;
    public String screenshot;
    public String dimension = "";
    public double x;
    public double y;
    public double z;
    public float yaw;
    public float pitch;
    public boolean hasLocation;

    public WorkEntry() {}

    public WorkEntry(String nickname, String screenshot) {
        this.id = UUID.randomUUID().toString();
        this.nickname = nickname == null ? "" : nickname.trim();
        this.screenshot = screenshot == null ? "" : screenshot;
    }
}
