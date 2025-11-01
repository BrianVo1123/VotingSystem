package com.example.testing;

import com.example.Ballot;
import com.example.Candidate;
import com.example.Plurality;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PluralityTest {

    private List<Candidate> candidates;
    private List<Ballot> ballots;
    private Plurality plurality;

    @BeforeEach
    public void setUp() {
        // Step 1: Create candidates
        candidates = new ArrayList<>();
        candidates.add(new Candidate("Democrat", "Trump"));
        candidates.add(new Candidate("Republican", "Biden"));
        candidates.add(new Candidate("Forward", "Boo"));
        candidates.add(new Candidate("Green", "Doo"));

        // Step 2: Create ballots
        ballots = new ArrayList<>();
        ballots.add(new Ballot(Arrays.asList(1, 0, 0, 0))); // Trump
        ballots.add(new Ballot(Arrays.asList(1, 0, 0, 0))); // Trump
        ballots.add(new Ballot(Arrays.asList(1, 0, 0, 0))); // Trump
        ballots.add(new Ballot(Arrays.asList(0, 1, 0, 0))); // Biden
        ballots.add(new Ballot(Arrays.asList(0, 1, 0, 0))); // Biden
        ballots.add(new Ballot(Arrays.asList(0, 0, 1, 0))); // Bo
        ballots.add(new Ballot(Arrays.asList(0, 0, 0, 1))); // Doo        
        

        plurality = new Plurality(candidates, ballots, 1);

    }

    

    @Test
    void doesRunElection() {
        plurality.runElection();
        plurality.displayResults();
    }

    @Test
    public void runElectionCorrect() {
        plurality.runElection();
        assertEquals("Trump", plurality.getElectedList().get(0).getName());
        assertEquals(1, plurality.getElectedList().size());
    }

    @Test
    public void runElection2Correct() {
        // Create new election with 2 seats
        plurality = new Plurality(candidates, ballots, 2);
        plurality.runElection();

        assertEquals(2, plurality.getElectedList().size(), "There should be exactly 2 winners");
        assertTrue(plurality.getElectedList().stream().anyMatch(c -> c.getName().equals("Trump")));
        assertTrue(plurality.getElectedList().stream().anyMatch(c -> c.getName().equals("Biden")));
    }

    @Test
    public void doesCountVotes() {
        plurality.countBallot();
        assertEquals(3, candidates.get(0).getBallots().size(), "Trump should have 3 votes");
        assertEquals(2, candidates.get(1).getBallots().size(), "Biden should have 2 votes");
        assertEquals(1, candidates.get(2).getBallots().size(), "Boo should have 1 vote");
    }

    @Test
    public void doesNotCountEmptyBallot() {
        ballots.add(new Ballot(Arrays.asList(0, 0, 0, 0))); // No one votes
        plurality = new Plurality(candidates, ballots, 1);
        plurality.countBallot();

        assertEquals(3, candidates.get(0).getBallots().size());
        assertEquals(2, candidates.get(1).getBallots().size());
        assertEquals(1, candidates.get(2).getBallots().size());
    }
    
}
