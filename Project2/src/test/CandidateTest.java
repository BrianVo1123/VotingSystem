import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;

public class CandidateTest {

    @Test
    public void testConstructorAndGetters() {
        String party = "Green";
        String name = "Shana";
        int candidateID = 0;
        Candidate candidate = new Candidate(candidateID, party, name);

        assertEquals("Party should match constructor argument", party, candidate.getParty());
        assertEquals("Name should match constructor argument", name, candidate.getName());
        assertEquals("Initial vote count should be 0", 0, candidate.getVoteCount());
        assertEquals("CandidateID should match constructor argument", candidateID, candidate.getCandidateID());

    }

    @Test
    public void testEmptyParty() {
        String party = "";
        String name = "Independent code.Candidate";
        int candidateID = 1;
        Candidate candidate = new Candidate(candidateID, party, name);

        assertEquals("Empty party should be preserved", party, candidate.getParty());
        assertEquals("Name should be set correctly", name, candidate.getName());
    }

    @Test
    public void testPartyWithSpaces() {
        String party = "New Democratic Alliance";
        String name = "Mai";
        int candidateID = 2;
        Candidate candidate = new Candidate(candidateID, party, name);

        assertEquals("Party with spaces should be preserved", party, candidate.getParty());
    }

    @Test
    public void testIncrementVoteCountOnce() {
        Candidate candidate = new Candidate(3, "Blue", "Alex");
        candidate.incrementVoteCount();
        assertEquals("Vote count should be 1 after one increment", 1, candidate.getVoteCount());
    }

    @Test
    public void testIncrementVoteCountMultipleTimes() {
        Candidate candidate = new Candidate(4, "Red", "Jordan");
        for (int i = 0; i < 5; i++) {
            candidate.incrementVoteCount();
        }
        assertEquals("Vote count should equal number of increments", 5, candidate.getVoteCount());
    }

    @Test
    public void testAddBallotIncreasesAssignedBallots() {
        Candidate candidate = new Candidate(5, "Green", "Lena");
        Ballot b1 = new Ballot(Arrays.asList(0, 1, 0)); 
        Ballot b2 = new Ballot(Arrays.asList(1, 0, 0));

        candidate.addBallot(b1);
        candidate.addBallot(b2);

        ArrayList<Ballot> ballots = getAssignedBallots(candidate);

        assertEquals("Two ballots should be assigned", 2, ballots.size());
        assertTrue("Assigned ballots should contain b1", ballots.contains(b1));
        assertTrue("Assigned ballots should contain b2", ballots.contains(b2));
    }

    @Test
    public void testAssignedBallotsInitiallyEmpty() {
        Candidate candidate = new Candidate(6, "Purple", "Taylor");
        ArrayList<Ballot> ballots = getAssignedBallots(candidate);
        assertTrue("Assigned ballots should start empty", ballots.isEmpty());
    }

    @Test
    public void testVoteCountNeverNegative() {
        Candidate candidate = new Candidate(7, "Orange", "Chris");
        assertTrue("Initial vote count should be non-negative", candidate.getVoteCount() >= 0);
        candidate.incrementVoteCount();
        assertTrue("Vote count should remain non-negative after increment", candidate.getVoteCount() >= 0);
    }

     @Test
    public void testClearBallots() {
        Candidate candidate = new Candidate(8, "Socialist", "Joe");
        Ballot b1 = new Ballot(Arrays.asList(0));
        candidate.addBallot(b1);
        ArrayList<Ballot> ballotsList = getAssignedBallots(candidate);
        assertFalse("Assigned ballots should not be empty before clear", ballotsList.isEmpty());

        candidate.clearBallots();
        ArrayList<Ballot> ballotsListUpdated = getAssignedBallots(candidate);
        assertTrue("Assigned ballots should be empty after clear", ballotsListUpdated.isEmpty());
    }

    @Test
    public void testResetVotes() {
        Candidate candidate = new Candidate(9, "Democrat", "Ahmed");
        for (int i = 0; i < 6; i++) {
            candidate.incrementVoteCount();
        }
        assertEquals("Vote count should be 6 before reset", 6, candidate.getVoteCount());
        candidate.resetVotes();
        assertEquals("Vote count should be 0 after reset", 0, candidate.getVoteCount());
    }



    /**
     * Helper method to access the private 'assignedBallots' list via reflection.
     * This is only for testing, since no public getter is provided.
     */
    @SuppressWarnings("unchecked")
    private ArrayList<Ballot> getAssignedBallots(Candidate candidate) {
        try {
            java.lang.reflect.Field field = Candidate.class.getDeclaredField("assignedBallots");
            field.setAccessible(true);
            return (ArrayList<Ballot>) field.get(candidate);
        } catch (Exception e) {
            throw new RuntimeException("Could not access assignedBallots via reflection", e);
        }
    }
}