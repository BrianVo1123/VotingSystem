import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;

public class BallotTest {

    @Before
    public void resetBallotCounter() {
        Ballot.resetCount(); // ensure ballot IDs start from 0 for each test
    }
    
    @Test
    public void resetBallotCount(){ 
        List<Integer> rankings = Arrays.asList(1,0,0);
        Ballot ballot = new Ballot(rankings);
        Ballot.resetCount();
        assertEquals("code.Ballot ID should be 0 after reset", 0, ballot.getBallotID());
    }

    @Test
    public void testBallotConstructorAndGetters() {
        List<Integer> rankings = Arrays.asList(1, 0, 0);
        Ballot ballot = new Ballot(rankings);

        assertEquals("code.Ballot rankings should match input", rankings, ballot.getRankings());
        assertEquals("First ballot ID should be 0", 0, ballot.getBallotID());
        assertEquals("First shuffle ID should match ballot ID", 0, ballot.getShuffleID());
        assertEquals("Initial current preference index should be -1", -1, ballot.getCurrentPreferenceIndex());
    }

    @Test
    public void testSetAndGetRankings() {
        Ballot ballot = new Ballot(Arrays.asList(1, 0, 0));
        List<Integer> newRankings = Arrays.asList(0, 1, 0);
        ballot.setRankings(newRankings);
        assertEquals("Updated rankings should be returned by getRankings", newRankings, ballot.getRankings());
    }

    @Test
    public void testSetAndGetCurrentPreferenceIndex() {
        Ballot ballot = new Ballot(Arrays.asList(1, 0, 0));
        ballot.setCurrentPreferenceIndex(0);
        assertEquals("Current preference index should be updated", 0, ballot.getCurrentPreferenceIndex());
    }

    @Test
    public void testNextPreferenceIndex() {
        Ballot ballot = new Ballot(Arrays.asList(1, 2, 3));
        ballot.setCurrentPreferenceIndex(0); // start at first ranking

        ballot.nextPreferenceIndex();
        assertEquals("Next preference index should move to 1", 1, ballot.getCurrentPreferenceIndex());

        ballot.nextPreferenceIndex();
        assertEquals("Next preference index should move to 2", 2, ballot.getCurrentPreferenceIndex());

        ballot.nextPreferenceIndex();
        // Already at last ranking; index should stay at 2
        assertEquals("Next preference index should not go past last ranking", 2, ballot.getCurrentPreferenceIndex());
    }

    @Test
    public void testBallotIDIncrementAndReset() {
        Ballot b1 = new Ballot(Arrays.asList(1, 0, 0));
        Ballot b2 = new Ballot(Arrays.asList(0, 1, 0));

        assertEquals("First ballot ID should be 0", 0, b1.getBallotID());
        assertEquals("Second ballot ID should be 1", 1, b2.getBallotID());

        Ballot.resetCount();

        Ballot b3 = new Ballot(Arrays.asList(0, 0, 1));
        assertEquals("After reset, ballot ID should start at 0 again", 0, b3.getBallotID());
    }

    @Test
    public void testShuffleIDMatchesBallotID() {
        Ballot ballot = new Ballot(Arrays.asList(1, 0, 0));
        assertEquals("ShuffleID should initially equal ballotID", ballot.getBallotID(), ballot.getShuffleID());
    }

    @Test
    public void displayBallotID() {
        Ballot.resetCount(); // reset first!

        List<Ballot> ballots = new ArrayList<>();

        ballots.add(new Ballot(Arrays.asList(0, 0, 0, 1))); // example
        ballots.add(new Ballot(Arrays.asList(0, 0, 0, 1))); // example
        ballots.add(new Ballot(Arrays.asList(0, 0, 0, 1))); // example
        ballots.add(new Ballot(Arrays.asList(0, 0, 0, 1))); // example

        assertEquals("Fourth ballot should have ID 3", 3, ballots.get(3).getBallotID());
    }
}