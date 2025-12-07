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
        // Step 1: Create candidates
        candidates = new ArrayList<>();
        candidates.add(new Candidate(0, "Democrat", "James"));
        candidates.add(new Candidate(1, "Republican", "Damian"));
        candidates.add(new Candidate(2, "Forward", "Boo"));
        candidates.add(new Candidate(3, "Green", "Doo"));

        // Step 2: Create ballots
        ballots = new ArrayList<>();
        ballots.add(new Ballot(Arrays.asList(1, 0, 0, 0))); // James
        ballots.add(new Ballot(Arrays.asList(1, 0, 0, 0))); // James
        ballots.add(new Ballot(Arrays.asList(1, 0, 0, 0))); // James
        ballots.add(new Ballot(Arrays.asList(0, 1, 0, 0))); // Damian
        ballots.add(new Ballot(Arrays.asList(0, 1, 0, 0))); // Damian
        ballots.add(new Ballot(Arrays.asList(0, 0, 1, 0))); // Bo
        ballots.add(new Ballot(Arrays.asList(0, 0, 0, 1))); // Doo        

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
        assertEquals("James should win", "James", plurality.getElectedList().get(0).getName());
        assertEquals("Should have 1 winner", 1, plurality.getElectedList().size());
    }

    @Test
    public void runElection2Correct() {
        // Create new election with 2 seats
        plurality = new Plurality(candidates, ballots, 2, 0);
        plurality.runElection();

        assertEquals("There should be exactly 2 winners", 2, plurality.getElectedList().size());
        
        boolean hasJames = false;
        boolean hasDamian = false;
        for (Candidate c : plurality.getElectedList()) {
            if (c.getName().equals("James")) hasJames = true;
            if (c.getName().equals("Damian")) hasDamian = true;
        }
        assertTrue("James should be elected", hasJames);
        assertTrue("Damian should be elected", hasDamian);
    }

    @Test
    public void doesCountVotes() {
        plurality.countBallot();
        assertEquals("James should have 3 votes", 3, candidates.get(0).getVoteCount());
        assertEquals("Damian should have 2 votes", 2, candidates.get(1).getVoteCount());
        assertEquals("Boo should have 1 vote", 1, candidates.get(2).getVoteCount());
    }

    @Test
    public void doesNotCountEmptyBallot() {
        ballots.add(new Ballot(Arrays.asList(0, 0, 0, 0))); // No one votes
        plurality = new Plurality(candidates, ballots, 1, 0);
        plurality.countBallot();

        assertEquals("James should still have 3 votes", 3, candidates.get(0).getVoteCount());
        assertEquals("Damian should still have 2 votes", 2, candidates.get(1).getVoteCount());
        assertEquals("Boo should still have 1 vote", 1, candidates.get(2).getVoteCount());
    }
    
    @Test
    public void testPluralityTieBreaker() { 
        ballots.add(new Ballot(Arrays.asList(0,1,0,0))); // Damian
        
        plurality = new Plurality(candidates, ballots, 1, 0);
        plurality.runElection();
        
        assertEquals("Should elect exactly 1 candidate", 1, plurality.getElectedList().size());
        
        String winnerName = plurality.getElectedList().get(0).getName();
        assertTrue("Winner should be either James or Damian due to tie", 
                winnerName.equals("James") || winnerName.equals("Damian"));
        
        // Verify both tied candidates have same vote count
        assertEquals("James should have 3 votes", 3, candidates.get(0).getVoteCount());
        assertEquals("Damian should have 3 votes", 3, candidates.get(1).getVoteCount());
    }
    
    @Test 
    public void testPluralityTieBreaker2(){
        ballots.add(new Ballot(Arrays.asList(0,1,0,0))); // Damian
        ballots.add(new Ballot(Arrays.asList(0,0,1,0))); // Bo
        ballots.add(new Ballot(Arrays.asList(0,0,1,0))); // Bo

        plurality = new Plurality(candidates, ballots, 2, 0);
        plurality.runElection();
        
        // Check we have exactly 2 winners
        assertEquals("Should elect 2 candidates", 2, plurality.getElectedList().size());
        
        // Get both winners
        String winner1 = plurality.getElectedList().get(0).getName();
        String winner2 = plurality.getElectedList().get(1).getName();
        
        // Check that both winners are from the tied candidates
        List<String> tiedCandidates = Arrays.asList("James", "Damian", "Boo");
        assertTrue("Winner1 should be from tied candidates", tiedCandidates.contains(winner1));
        assertTrue("Winner2 should be from tied candidates", tiedCandidates.contains(winner2));
        
        // Also verify they are different candidates
        assertFalse("Winners should be different candidates", winner1.equals(winner2));
    }
    @Test
   public void testPluralityTieBreakerDisplay() {
        // Create a tied election scenario
        List<Candidate> candidates = Arrays.asList(
            new Candidate(6, "Democrat", "Alice"),
            new Candidate(7, "Republican", "Bob"),
            new Candidate(8, "Independent", "Charlie")
        );
        
        List<Ballot> ballots = Arrays.asList(
            new Ballot(Arrays.asList(1, 2, 3)), // Alice
            new Ballot(Arrays.asList(1, 3, 2)), // Alice  
            new Ballot(Arrays.asList(2, 1, 3)), // Bob
            new Ballot(Arrays.asList(2, 3, 1)), // Bob
            new Ballot(Arrays.asList(3, 1, 2)), // Charlie
            new Ballot(Arrays.asList(3, 2, 1))  // Charlie
        );
        
        // Run election - all have 2 votes, tie breaker should decide
        Plurality plurality = new Plurality(candidates, ballots, 2, 0);
        plurality.runElection();
        
        // Basic assertions
        assertEquals(2, plurality.getElectedList().size());
        assertTrue(plurality.getElectedList().get(0).getVoteCount() == 2);
        
        System.out.println("Testing tie breaker display:");
        plurality.displayResults();
    }
}