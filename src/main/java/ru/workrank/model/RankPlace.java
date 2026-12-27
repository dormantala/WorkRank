package ru.workrank.model;

public final class RankPlace {
    public String entryId;
    public int place;
    /** False means the place was produced with at least one unresolved comparison. */
    public boolean determined;

    public RankPlace() {}

    public RankPlace(String entryId, int place, boolean determined) {
        this.entryId = entryId;
        this.place = place;
        this.determined = determined;
    }
}
