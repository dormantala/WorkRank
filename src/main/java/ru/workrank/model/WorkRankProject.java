package ru.workrank.model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Persisted project and tournament progress. */
public final class WorkRankProject {
    public String name = "Новый список";
    /** Last useful screen, restored when the menu is reopened. */
    public String lastScreen = "project";
    public int rankingScrollOffset = 0;
    public List<WorkEntry> entries = new ArrayList<>();
    public List<RankPlace> ranking = new ArrayList<>();
    /** Canonical unordered UUID pairs, so A-vs-B equals B-vs-A. */
    public Set<String> comparedPairs = new HashSet<>();

    public boolean active;
    public boolean awaitingNextIteration;
    public int currentPlace = 1;
    public int challengerIndex = 1;
    public String championId;
    public boolean currentPlaceDetermined = true;

    public void clear() {
        entries.clear();
        ranking.clear();
        comparedPairs.clear();
        active = false;
        awaitingNextIteration = false;
        currentPlace = 1;
        challengerIndex = 1;
        championId = null;
        currentPlaceDetermined = true;
    }
}
