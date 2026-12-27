package ru.workrank.ranking;

import ru.workrank.model.RankPlace;
import ru.workrank.model.WorkEntry;
import ru.workrank.model.WorkRankProject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Sequential "king of the hill" ranking.
 *
 * Each iteration finds the best remaining entry. The winner is removed from
 * later iterations, so later rounds only compare pairs that have not appeared
 * in earlier rounds. For n entries this uses at most n(n-1)/2 comparisons.
 */
public final class TournamentEngine {
    private final WorkRankProject project;

    public TournamentEngine(WorkRankProject project) {
        this.project = project;
    }

    public void start() {
        if (project.entries.size() < 2) {
            throw new IllegalStateException("At least two works are required");
        }
        project.ranking.clear();
        project.comparedPairs.clear();
        project.currentPlace = 1;
        project.currentPlaceDetermined = true;
        project.active = true;
        project.awaitingNextIteration = false;
        prepareIteration();
    }

    /** Returns the next pair to show, or null when this place is decided. */
    public Comparison currentComparison() {
        requireActive();
        if (project.awaitingNextIteration) return null;

        List<WorkEntry> remaining = remainingEntries();
        WorkEntry champion = find(project.championId);
        while (project.challengerIndex < remaining.size()) {
            WorkEntry challenger = remaining.get(project.challengerIndex);
            String key = PairKey.of(champion.id, challenger.id);
            if (project.comparedPairs.contains(key)) {
                // A previously seen pair cannot be asked again. Keep the
                // provisional ordering but explicitly mark this place grey.
                project.currentPlaceDetermined = false;
                project.challengerIndex++;
                continue;
            }
            return new Comparison(champion, challenger);
        }

        project.ranking.add(new RankPlace(champion.id, project.currentPlace,
                project.currentPlaceDetermined));
        project.awaitingNextIteration = true;
        return null;
    }

    /** winnerId must be one of the two entries in the currently displayed pair. */
    public void chooseWinner(String winnerId) {
        Comparison comparison = currentComparison();
        if (comparison == null) throw new IllegalStateException("No comparison is pending");
        boolean isFirst = comparison.first.id.equals(winnerId);
        boolean isSecond = comparison.second.id.equals(winnerId);
        if (!isFirst && !isSecond) throw new IllegalArgumentException("Winner is not in the current pair");

        project.comparedPairs.add(PairKey.of(comparison.first.id, comparison.second.id));
        if (isSecond) project.championId = comparison.second.id;
        project.challengerIndex++;
        currentComparison(); // Advance skips/finalization immediately for persistence.
    }

    /** Starts the next place after the user presses "Следующая итерация". */
    public void nextIteration() {
        requireActive();
        if (!project.awaitingNextIteration) {
            throw new IllegalStateException("The current iteration is not complete");
        }
        List<WorkEntry> remaining = remainingEntries();
        if (remaining.isEmpty()) {
            project.active = false;
            project.awaitingNextIteration = false;
            return;
        }
        project.currentPlace++;
        project.currentPlaceDetermined = project.ranking.isEmpty()
                || project.ranking.get(project.ranking.size() - 1).determined;
        if (remaining.size() == 1) {
            // The final remaining entry takes the only remaining place by elimination.
            project.ranking.add(new RankPlace(remaining.get(0).id, project.currentPlace, true));
            project.active = false;
            project.awaitingNextIteration = false;
            return;
        }
        prepareIteration();
    }

    /** Final display order; entries without a completed place are grey/undetermined. */
    public List<RankPlace> finish() {
        List<RankPlace> result = new ArrayList<>(project.ranking);
        Set<String> ranked = new HashSet<>();
        for (RankPlace place : result) ranked.add(place.entryId);

        // If the user stops in the middle of a pass, keep the current king
        // at the top of the unfinished group, but mark it and all lower places
        // as uncertain: it has not faced every remaining entry.
        if (project.active && !project.awaitingNextIteration
                && project.championId != null && ranked.add(project.championId)) {
            result.add(new RankPlace(project.championId, result.size() + 1, false));
        }

        for (WorkEntry entry : project.entries) {
            if (ranked.add(entry.id)) {
                result.add(new RankPlace(entry.id, result.size() + 1, false));
            }
        }

        project.ranking = result;
        project.active = false;
        project.awaitingNextIteration = false;
        return result;
    }

    private void prepareIteration() {
        List<WorkEntry> remaining = remainingEntries();
        if (remaining.isEmpty()) {
            project.active = false;
            project.awaitingNextIteration = false;
            return;
        }
        project.championId = remaining.get(0).id;
        project.challengerIndex = 1;
        project.awaitingNextIteration = remaining.size() == 1;
        if (remaining.size() == 1) {
            project.ranking.add(new RankPlace(project.championId, project.currentPlace,
                    project.currentPlaceDetermined));
        }
    }

    private List<WorkEntry> remainingEntries() {
        Set<String> placed = new HashSet<>();
        for (RankPlace place : project.ranking) placed.add(place.entryId);
        List<WorkEntry> result = new ArrayList<>();
        for (WorkEntry entry : project.entries) {
            if (!placed.contains(entry.id)) result.add(entry);
        }
        return result;
    }

    private WorkEntry find(String id) {
        for (WorkEntry entry : project.entries) {
            if (entry.id.equals(id)) return entry;
        }
        throw new IllegalStateException("Tournament entry no longer exists: " + id);
    }

    private void requireActive() {
        if (!project.active) throw new IllegalStateException("Tournament is not active");
    }

    public static final class Comparison {
        public final WorkEntry first;
        public final WorkEntry second;

        public Comparison(WorkEntry first, WorkEntry second) {
            this.first = first;
            this.second = second;
        }
    }
}
