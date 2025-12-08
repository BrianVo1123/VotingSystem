import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TieBreakerTest {

    @Test
    public void testPluralityTieDeciderWithEmptyInput() {
        TieBreaker tb = new TieBreaker();
        List<Candidate> result = tb.pluralityTieDecider(new ArrayList<>(), 1);
        assertTrue("Result should be empty for empty input", result.isEmpty());
    }

    @Test
    public void testPluralityTieDeciderWithZeroWinners() {
        TieBreaker tb = new TieBreaker();
        List<Candidate> candidates = electionCandidates(3);
        List<Candidate> result = tb.pluralityTieDecider(candidates, 0);
        assertTrue("The result should be empty for zero winners requested", result.isEmpty());
    }

    @Test
    public void testPluralityTieDeciderWinners() {
        TieBreaker tb = new TieBreaker();
        List<Candidate> candidates = electionCandidates(5);
        List<Candidate> winners = tb.pluralityTieDecider(candidates, 3);
        assertEquals("It should return expected number of winners", 3, winners.size());
    }

    @Test
    public void testStvTieDeciderEmpty() {
        Candidate result = TieBreaker.stvTieDecider(new ArrayList<>());
        assertNull("The result should be null for empty input", result);
    }

    @Test
    public void testStvTieDeciderEliminatedCandidate() {
        List<Candidate> tiedCandidates = electionCandidates(3);

        Ballot firstBallot = new Ballot(Arrays.asList(0));
        firstBallot.setBallotID(1);
        firstBallot.setCurrentPreferenceIndex(0);
        tiedCandidates.get(0).addBallot(firstBallot);

        Ballot secondBallot = new Ballot(Arrays.asList(1));
        secondBallot.setBallotID(3);
        secondBallot.setCurrentPreferenceIndex(1);
        tiedCandidates.get(1).addBallot(secondBallot);

        Ballot thirdBallot = new Ballot(Arrays.asList(2));
        thirdBallot.setBallotID(2);
        thirdBallot.setCurrentPreferenceIndex(0);
        tiedCandidates.get(2).addBallot(thirdBallot);

        Candidate toEliminate = TieBreaker.stvTieDecider(tiedCandidates);
        assertEquals("Should eliminate candidate who received last ballot", tiedCandidates.get(1), toEliminate);
    }

    private List<Candidate> electionCandidates(int count) {
        List<Candidate> cands = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            cands.add(new Candidate(i, "Party" + i, "code.Candidate" + i));
        }
        return cands;
    }
}
