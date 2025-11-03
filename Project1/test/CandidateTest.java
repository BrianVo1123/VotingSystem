import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;

public class CandidateTest {

    @Test
    public void testConstructorAndGetters() {
        String party = "Green";
        String name = "Shana";
        Candidate candidate = new Candidate(party, name);

        assertEquals("Party should match constructor argument", party, candidate.getParty());
        assertEquals("Name should match constructor argument", name, candidate.getName());
        assertEquals("Initial vote count should be 0", 0, candidate.getVoteCount());
    }

    @Test
    public void testEmptyParty() {
        String party = "";
        String name = "Independent Candidate";
        Candidate candidate = new Candidate(party, name);

        assertEquals("Empty party should be preserved", party, candidate.getParty());
        assertEquals("Name should be set correctly", name, candidate.getName());
    }

    @Test
    public void testPartyWithSpaces() {
        String party = "New Democratic Alliance";
        String name = "Mai";
        Candidate candidate = new Candidate(party, name);

        assertEquals("Party with spaces should be preserved", party, candidate.getParty());
    }

    @Test
    public void testIncrementVoteCountOnce() {
        Candidate candidate = new Candidate("Blue", "Alex");
        candidate.incrementVoteCount();
        assertEquals("Vote count should be 1 after one increment", 1, candidate.getVoteCount());
    }

    @Test
    public void testIncrementVoteCountMultipleTimes() {
        Candidate candidate = new Candidate("Red", "Jordan");
        for (int i = 0; i < 5; i++) {
            candidate.incrementVoteCount();
        }
        assertEquals("Vote count should equal number of increments", 5, candidate.getVoteCount());
    }

    @Test
    public void testAddBallotIncreasesAssignedBallots() {
        Candidate candidate = new Candidate("Green", "Lena");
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
        Candidate candidate = new Candidate("Purple", "Taylor");
        ArrayList<Ballot> ballots = getAssignedBallots(candidate);
        assertTrue("Assigned ballots should start empty", ballots.isEmpty());
    }

    @Test
    public void testVoteCountNeverNegative() {
        Candidate candidate = new Candidate("Orange", "Chris");
        assertTrue("Initial vote count should be non-negative", candidate.getVoteCount() >= 0);
        candidate.incrementVoteCount();
        assertTrue("Vote count should remain non-negative after increment", candidate.getVoteCount() >= 0);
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
