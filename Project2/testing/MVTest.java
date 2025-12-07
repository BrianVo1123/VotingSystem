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
        
        
        // Now add candidates
        candidates.add(new Candidate(0, "Green", "Shana"));
        candidates.add(new Candidate(1, "Republican", "Jody"));
        candidates.add(new Candidate(2, "Independent", "Ahmed"));
        candidates.add(new Candidate(3, "Democrat", "Mai"));
        candidates.add(new Candidate(4, "Socialist", "Joe"));
        candidates.add(new Candidate(5, "New Socialists", "Alex"));
        

        ballots = new ArrayList<>();
        ballots.add(new Ballot(Arrays.asList(0, 1, 2)));
        ballots.add(new Ballot(Arrays.asList(0, 3, 5)));
        ballots.add(new Ballot(Arrays.asList(1, 4)));
        ballots.add(new Ballot(Arrays.asList(2, 4)));
        ballots.add(new Ballot(Arrays.asList(5)));
        ballots.add(new Ballot(Arrays.asList(0, 3, 4)));
        ballots.add(new Ballot(Arrays.asList(2, 3)));
        ballots.add(new Ballot(Arrays.asList(0, 2, 3)));
        ballots.add(new Ballot(Arrays.asList(1, 4, 5)));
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
            assertTrue("Candidates should be sorted descending by votes", 
                      c.getVoteCount() <= lastVoteCount);
            lastVoteCount = c.getVoteCount();
        }
    }

    @Test
    public void testEmptyBallotIgnored() {
        ballots.add(new Ballot(Arrays.asList()));
        mv = new MV(candidates, ballots, 3, 1);
        mv.countBallot();
        assertEquals(4, candidates.get(0).getVoteCount());
        assertEquals(22, mv.getVote());
    }
    
}