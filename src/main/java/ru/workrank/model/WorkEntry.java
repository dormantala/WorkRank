package ru.workrank.model;

import java.util.UUID;

/** A single submitted work. The screenshot is stored as a relative PNG path. */
public final class WorkEntry {
    public String id;
    public String nickname;
    public String screenshot;

    public WorkEntry() {}

    public WorkEntry(String nickname, String screenshot) {
        this.id = UUID.randomUUID().toString();
        this.nickname = nickname == null ? "" : nickname.trim();
        this.screenshot = screenshot == null ? "" : screenshot;
    }
}
