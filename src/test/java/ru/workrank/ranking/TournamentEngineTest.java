package ru.workrank.ranking;

import org.junit.jupiter.api.Test;
import ru.workrank.model.WorkEntry;
import ru.workrank.model.WorkRankProject;

import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TournamentEngineTest {
    @Test
    void ranksAllEntriesWithoutRepeatingAnyPair() {
        WorkRankProject project = new WorkRankProject();
        project.entries.add(new WorkEntry("Alpha", "a.png"));
        project.entries.add(new WorkEntry("Bravo", "b.png"));
        project.entries.add(new WorkEntry("Charlie", "c.png"));
        project.entries.add(new WorkEntry("Delta", "d.png"));

        TournamentEngine engine = new TournamentEngine(project);
        engine.start();

        while (project.active && !project.awaitingNextIteration) {
            TournamentEngine.Comparison pair = engine.currentComparison();
            assertNotNull(pair);
            engine.chooseWinner(pair.first.id);
        }
        engine.nextIteration();

        while (project.active && !project.awaitingNextIteration) {
            TournamentEngine.Comparison pair = engine.currentComparison();
            assertNotNull(pair);
            engine.chooseWinner(pair.first.id);
        }
        engine.nextIteration();

        while (project.active && !project.awaitingNextIteration) {
            TournamentEngine.Comparison pair = engine.currentComparison();
            assertNotNull(pair);
            engine.chooseWinner(pair.first.id);
        }
        engine.nextIteration(); // The final remaining work takes the last place by elimination.

        List<ru.workrank.model.RankPlace> result = engine.finish();
        assertEquals(4, result.size());
        assertEquals(6, project.comparedPairs.size());
        assertEquals(6, new HashSet<>(project.comparedPairs).size());
        assertTrue(result.stream().allMatch(place -> place.determined));
        assertEquals(1, result.get(0).place);
        assertEquals(2, result.get(1).place);
        assertEquals(3, result.get(2).place);
        assertEquals(4, result.get(3).place);
    }

    @Test
    void finishingMidPassKeepsProvisionalLeaderButMarksUnfinishedPlacesGrey() {
        WorkRankProject project = new WorkRankProject();
        WorkEntry alpha = new WorkEntry("Alpha", "a.png");
        WorkEntry bravo = new WorkEntry("Bravo", "b.png");
        WorkEntry charlie = new WorkEntry("Charlie", "c.png");
        project.entries.add(alpha);
        project.entries.add(bravo);
        project.entries.add(charlie);

        TournamentEngine engine = new TournamentEngine(project);
        engine.start();
        engine.chooseWinner(bravo.id);

        List<ru.workrank.model.RankPlace> result = engine.finish();
        assertEquals(3, result.size());
        assertEquals(bravo.id, result.get(0).entryId);
        assertTrue(result.stream().noneMatch(place -> place.determined));
    }

    @Test
    void pairKeyIsOrderIndependent() {
        assertEquals(PairKey.of("one", "two"), PairKey.of("two", "one"));
        assertThrows(IllegalArgumentException.class, () -> PairKey.of("same", "same"));
    }
}
