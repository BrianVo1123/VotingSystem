import org.junit.Test;
import static org.junit.Assert.*;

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
}