import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class ElectionTest {

    private Election election;
    private List<Candidate> candidates;
    private List<Ballot> ballots;

    @Before
    public void setUp() {
        candidates = new ArrayList<>();
        candidates.add(new Candidate(0, "Green", "Shana"));
        candidates.add(new Candidate(1, "Republican", "Jody"));
        candidates.add(new Candidate(2, "Independent", "Ahmed"));
        candidates.add(new Candidate(3, "Democrat", "Mark"));

        ballots = new ArrayList<>();
        ballots.add(new Ballot(Arrays.asList(0, 1, 2, 3)));
        ballots.add(new Ballot(Arrays.asList(1, 2, 0, 3)));
        ballots.add(new Ballot(Arrays.asList(2, 0, 1, 3)));

        election = new STV(candidates, ballots, 1, false);
    }
    
    @Test
    public void testRunElection() {
        election.runElection();

        List<Candidate> elected = election.getElectedList();
        List<Candidate> nonElected = election.getNonElectedList();

        assertEquals("Number of seats and elected should be the same", election.getNumSeats(), elected.size());
        assertEquals("Number of Candidates should be 4", 4, candidates.size());

        assertEquals("The total amount of candidates should be equal to the candidates in the two lists", candidates.size(), elected.size() + nonElected.size());
    }
    
}
