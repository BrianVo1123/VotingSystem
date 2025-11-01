package com.example.testing;

import com.example.Ballot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;


import static org.junit.jupiter.api.Assertions.*;

public class BallotTest {

    @BeforeEach
    public void resetBallotCounter() {
        Ballot.resetCount(); // ensure ballot IDs start from 0 for each test
    }

    @Test
    public void testBallotConstructorAndGetters() {
        List<Integer> rankings = Arrays.asList(1, 0, 0);
        Ballot ballot = new Ballot(rankings);

        assertEquals(rankings, ballot.getRankings(), "Ballot rankings should match input");
        assertEquals(0, ballot.getBallotID(), "First ballot ID should be 0");
        assertEquals(0, ballot.getShuffleID(), "First shuffle ID should match ballot ID");
        assertEquals(-1, ballot.getCurrentPreferenceIndex(), "Initial current preference index should be -1");
    }

    @Test
    public void testSetAndGetRankings() {
        Ballot ballot = new Ballot(Arrays.asList(1, 0, 0));
        List<Integer> newRankings = Arrays.asList(0, 1, 0);
        ballot.setRankings(newRankings);
        assertEquals(newRankings, ballot.getRankings(), "Updated rankings should be returned by getRankings");
    }

    @Test
    public void testSetAndGetCurrentPreferenceIndex() {
        Ballot ballot = new Ballot(Arrays.asList(1, 0, 0));
        ballot.setCurrentPreferenceIndex(0);
        assertEquals(0, ballot.getCurrentPreferenceIndex(), "Current preference index should be updated");
    }

    @Test
    public void testNextPreferenceIndex() {
        Ballot ballot = new Ballot(Arrays.asList(1, 2, 3));
        ballot.setCurrentPreferenceIndex(0); // start at first ranking

        ballot.nextPreferenceIndex();
        assertEquals(1, ballot.getCurrentPreferenceIndex(), "Next preference index should move to 1");

        ballot.nextPreferenceIndex();
        assertEquals(2, ballot.getCurrentPreferenceIndex(), "Next preference index should move to 2");

        ballot.nextPreferenceIndex();
        // Already at last ranking; index should stay at 2
        assertEquals(2, ballot.getCurrentPreferenceIndex(), "Next preference index should not go past last ranking");
    }

    @Test
    public void testBallotIDIncrementAndReset() {
        Ballot b1 = new Ballot(Arrays.asList(1, 0, 0));
        Ballot b2 = new Ballot(Arrays.asList(0, 1, 0));

        assertEquals(0, b1.getBallotID(), "First ballot ID should be 0");
        assertEquals(1, b2.getBallotID(), "Second ballot ID should be 1");

        Ballot.resetCount();

        Ballot b3 = new Ballot(Arrays.asList(0, 0, 1));
        assertEquals(0, b3.getBallotID(), "After reset, ballot ID should start at 0 again");
    }

    @Test
    public void testShuffleIDMatchesBallotID() {
        Ballot ballot = new Ballot(Arrays.asList(1, 0, 0));
        assertEquals(ballot.getBallotID(), ballot.getShuffleID(), "ShuffleID should initially equal ballotID");
    }

     @Test
    public void displayBallotID() {
        Ballot.resetCount(); // reset first!

        List<Ballot> ballots = new ArrayList<>();

        ballots.add(new Ballot(Arrays.asList(0, 0, 0, 1))); // example
        ballots.add(new Ballot(Arrays.asList(0, 0, 0, 1))); // example
        ballots.add(new Ballot(Arrays.asList(0, 0, 0, 1))); // example
        ballots.add(new Ballot(Arrays.asList(0, 0, 0, 1))); // example




        assertEquals(3, ballots.get(3).getBallotID());
    }
}
