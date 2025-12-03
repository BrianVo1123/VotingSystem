import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PluralityTest {

    private List<Candidate> candidates;
    private List<Ballot> ballots;
    private Plurality plurality;

    @Before
    public void setUp() {
        candidates = new ArrayList<>();
        candidates.add(new Candidate(0, "Democrat", "James"));
        candidates.add(new Candidate(1, "Republican", "Damian"));
        candidates.add(new Candidate(2, "Forward", "Boo"));
        candidates.add(new Candidate(3, "Green", "Doo"));

    
        ballots = new ArrayList<>();
        ballots.add(new Ballot(Arrays.asList(0))); // James votes for himself (candidate 0)
        ballots.add(new Ballot(Arrays.asList(0))); // James
        ballots.add(new Ballot(Arrays.asList(0))); // James
        ballots.add(new Ballot(Arrays.asList(1))); // Damian votes for himself (candidate 1)
        ballots.add(new Ballot(Arrays.asList(1))); // Damian
        ballots.add(new Ballot(Arrays.asList(2))); // Boo votes for himself (candidate 2)
        ballots.add(new Ballot(Arrays.asList(3))); // Doo votes for himself (candidate 3)

        plurality = new Plurality(candidates, ballots, 1, 0);
    }

    @Test
    public void doesRunElection() {
        plurality.runElection();
        plurality.displayResults();
    }

    @Test
    public void runElectionCorrect() {
        plurality.runElection();
        assertEquals("James should win with 3 votes", "James", plurality.getElectedList().get(0).getName());
        assertEquals("Should have 1 winner", 1, plurality.getElectedList().size());
    }

    @Test
    public void runElection2Correct() {
        plurality = new Plurality(candidates, ballots, 2, 0);
        plurality.runElection();

        assertEquals("There should be exactly 2 winners", 2, plurality.getElectedList().size());
        
        boolean hasJames = false;
        boolean hasDamian = false;
        for (Candidate c : plurality.getElectedList()) {
            if (c.getName().equals("James")) hasJames = true;
            if (c.getName().equals("Damian")) hasDamian = true;
        }
        assertTrue("James should be elected (3 votes)", hasJames);
        assertTrue("Damian should be elected (2 votes)", hasDamian);
    }

    @Test
    public void doesCountVotes() {
        plurality.countBallot();
        assertEquals("James should have 3 votes", 3, candidates.get(0).getVoteCount());
        assertEquals("Damian should have 2 votes", 2, candidates.get(1).getVoteCount());
        assertEquals("Boo should have 1 vote", 1, candidates.get(2).getVoteCount());
        assertEquals("Doo should have 1 vote", 1, candidates.get(3).getVoteCount());
    }

    @Test
    public void doesNotCountEmptyBallot() {
        ballots.add(new Ballot(new ArrayList<Integer>())); // Empty ballot
        plurality = new Plurality(candidates, ballots, 1, 0);
        plurality.countBallot();

        assertEquals("James should still have 3 votes", 3, candidates.get(0).getVoteCount());
        assertEquals("Damian should still have 2 votes", 2, candidates.get(1).getVoteCount());
        assertEquals("Boo should still have 1 vote", 1, candidates.get(2).getVoteCount());
        assertEquals("Doo should still have 1 vote", 1, candidates.get(3).getVoteCount());
    }
    
    @Test
    public void testPluralityTieBreaker() { 
        ballots.add(new Ballot(Arrays.asList(1))); 
        
        plurality = new Plurality(candidates, ballots, 1, 0);
        plurality.runElection();
        
        assertEquals("Should elect exactly 1 candidate", 1, plurality.getElectedList().size());
        
        String winnerName = plurality.getElectedList().get(0).getName();
        assertTrue("Winner should be either James or Damian due to tie", 
                winnerName.equals("James") || winnerName.equals("Damian"));
        
        assertEquals("James should have 3 votes", 3, candidates.get(0).getVoteCount());
        assertEquals("Damian should have 3 votes", 3, candidates.get(1).getVoteCount());
    }
    
    @Test 
    public void testPluralityTieBreaker2(){
        ballots.add(new Ballot(Arrays.asList(1))); // Damian gets 3rd vote
        ballots.add(new Ballot(Arrays.asList(2))); // Boo gets 2nd vote
        ballots.add(new Ballot(Arrays.asList(2))); // Boo gets 3rd vote

        plurality = new Plurality(candidates, ballots, 2, 0);
        plurality.runElection();
        
        assertEquals("Should elect 2 candidates", 2, plurality.getElectedList().size());
        
        String winner1 = plurality.getElectedList().get(0).getName();
        String winner2 = plurality.getElectedList().get(1).getName();
        List<String> tiedCandidates = Arrays.asList("James", "Damian", "Boo");
        assertTrue("Winner1 should be from tied candidates", tiedCandidates.contains(winner1));
        assertTrue("Winner2 should be from tied candidates", tiedCandidates.contains(winner2));
        assertFalse("Winners should be different candidates", winner1.equals(winner2));
    }
    
    @Test
    public void testPluralityTieBreakerDisplay() {
        // Create a tied election scenario 
        List<Candidate> candidates = Arrays.asList(
            new Candidate(0, "Democrat", "Alice"),
            new Candidate(1, "Republican", "Bob"),
            new Candidate(2, "Independent", "Charlie")
        );
        
        List<Ballot> ballots = Arrays.asList(
            new Ballot(Arrays.asList(0)), // Alice
            new Ballot(Arrays.asList(0)), // Alice  
            new Ballot(Arrays.asList(1)), // Bob
            new Ballot(Arrays.asList(1)), // Bob
            new Ballot(Arrays.asList(2)), // Charlie
            new Ballot(Arrays.asList(2))  // Charlie
        );
        
        // Run election - all have 2 votes, tie breaker should decide
        Plurality plurality = new Plurality(candidates, ballots, 2, 0);
        plurality.runElection();
        
        assertEquals(2, plurality.getElectedList().size());
        assertEquals(2, plurality.getElectedList().get(0).getVoteCount());
        
        System.out.println("Testing tie breaker display:");
        plurality.displayResults();
    }
}