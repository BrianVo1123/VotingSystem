import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;

public class MVTest {

    private List<Candidate> candidates;
    private List<Ballot> ballots;
    private MV mv;

    @Before
    public void setUp() {
        candidates = new ArrayList<>();
        candidates.add(new Candidate(0, "Green", "Shana"));
        candidates.add(new Candidate(1, "Republican", "Jody"));
        candidates.add(new Candidate(2, "Independent", "Ahmed"));
        candidates.add(new Candidate(3, "Democrat", "Mai"));
        candidates.add(new Candidate(4, "Socialist", "Joe"));
        candidates.add(new Candidate(5, "New Socialists", "Alex"));

        ballots = new ArrayList<>();
        ballots.add(new Ballot(Arrays.asList(1, 1, 1, 0, 0, 0)));
        ballots.add(new Ballot(Arrays.asList(1, 0, 0, 1, 0, 1)));
        ballots.add(new Ballot(Arrays.asList(0, 1, 0, 0, 1, 0)));
        ballots.add(new Ballot(Arrays.asList(0, 0, 1, 0, 1, 0)));
        ballots.add(new Ballot(Arrays.asList(0, 0, 0, 0, 0, 1)));
        ballots.add(new Ballot(Arrays.asList(1, 0, 0, 1, 1, 0)));
        ballots.add(new Ballot(Arrays.asList(0, 0, 1, 1, 0, 0)));
        ballots.add(new Ballot(Arrays.asList(1, 0, 1, 1, 0, 0)));
        ballots.add(new Ballot(Arrays.asList(0, 1, 0, 0, 1, 1)));
    }

    @Test
    public void testVoteAccuracy() {
        mv = new MV(candidates, ballots, 3, 1);
        mv.countBallot();
        assertEquals(4, candidates.get(0).getVoteCount());
        assertEquals(3, candidates.get(1).getVoteCount());
        assertEquals(4, candidates.get(2).getVoteCount());
        assertEquals(4, candidates.get(3).getVoteCount());
        assertEquals(4, candidates.get(4).getVoteCount());
        assertEquals(3, candidates.get(5).getVoteCount());
        assertEquals(22, mv.getVote());
    }

    @Test
    public void testThreeWinners() {
        mv = new MV(candidates, ballots, 3, 1);
        mv.runElection();
        List<Candidate> winners = mv.getElectedList();
        assertEquals(3, winners.size());
        boolean isShanaWinner = false, isMaiWinner = false, isAhmedWinner = false;
        for (Candidate c : winners) {
            if (c.getName().equals("Shana")) isShanaWinner = true;
            if (c.getName().equals("Mai")) isMaiWinner = true;
            if (c.getName().equals("Ahmed")) isAhmedWinner = true;
        }
        assertTrue(isShanaWinner);
        assertTrue(isMaiWinner);
        assertTrue(isAhmedWinner);
    }

    @Test
    public void testSortCandidatesOrder() {
        mv = new MV(candidates, ballots, 3, 1);
        mv.countBallot();
        List<Candidate> sorted = mv.sortCandidates();
        int lastVoteCount = Integer.MAX_VALUE;
        for (Candidate c : sorted) {
            assertTrue(c.getVoteCount() <= lastVoteCount);
            lastVoteCount = c.getVoteCount();
        }
    }

    @Test
    public void testEmptyBallotIgnored() {
        ballots.add(new Ballot(Arrays.asList(0, 0, 0, 0, 0, 0)));
        mv = new MV(candidates, ballots, 3, 1);
        mv.countBallot();
        assertEquals(4, candidates.get(0).getVoteCount());
        assertEquals(22, mv.getVote());
    }
}