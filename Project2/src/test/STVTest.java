import org.junit.Before;
import org.junit.Test;
import org.junit.internal.runners.statements.Fail;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

public class STVTest {

    private List<Candidate> candidates;
    private List<Ballot> ballots;
    private STV stv;

    @Before
    public void setUp() {
        candidates = new ArrayList<>();
        candidates.add(new Candidate(0, "Green", "Shana"));
        candidates.add(new Candidate(1, "Republican", "Jody"));
        candidates.add(new Candidate(2, "Independent", "Ahmed"));
        candidates.add(new Candidate(3, "Socialist", "Joe"));

        ballots = new ArrayList<>();
        ballots.add(new Ballot(Arrays.asList(0, 2, 1)));
        ballots.add(new Ballot(Arrays.asList(1, 3, 2, 0)));
        ballots.add(new Ballot(Arrays.asList(2, 0, 1)));
        ballots.add(new Ballot(Arrays.asList(0)));

        stv = new STV(candidates, ballots, 2, false, 0);
    }

    @Test
    public void testCalculateDroop() {
        int ballotsNum = 3;
        int numSeats = 2;
        int calculatedDroop = stv.calculateDroop(ballotsNum, numSeats);
        int expected = (ballotsNum / (numSeats + 1)) + 1;
        assertEquals("Droop quota should be calculated correctly", expected, calculatedDroop);
    }

    @Test
    public void testRunElection() {
        stv.runElection();
        List<Candidate> elected = stv.getElectedList();
        List<Candidate> notElected = stv.getNonElectedList();

        assertFalse("Elected list should not be empty", elected.isEmpty());
        assertFalse("Non-elected list should not be empty", notElected.isEmpty());

        assertEquals("All candidates have been put into either the elected or non-elected list",
            candidates.size(), elected.size() + notElected.size());
        assertEquals("Number of elected candidates should be equal to seats", 2, elected.size());

        assertTrue("code.Candidate Shana should be on the elected list", elected.stream().anyMatch(c -> c.getName().equals("Shana")));
        assertTrue("code.Candidate Jody should be on the elected list", elected.stream().anyMatch(c -> c.getName().equals("Jody")));
        assertTrue("code.Candidate Ahmed should be on the non-elected list", notElected.stream().anyMatch(c -> c.getName().equals("Ahmed")));
        assertTrue("code.Candidate Joe should be on the non-elected list", notElected.stream().anyMatch(c -> c.getName().equals("Joe")));
    }

    private List<Ballot> getRandomBallots(int n, int numCandidates){
        List<Ballot> res = new LinkedList<>();
        int amt;
        Random r = new Random();
        List<Integer> tempList = new LinkedList<>();
        for(int i =0; i<n; i++){
            tempList.clear();
            amt = r.nextInt(0,numCandidates+1);
            for (int j = 0; j<amt; j++){
                tempList.add(j);
            }
            res.add(new Ballot(new LinkedList<>(tempList)));

        }
        return res;
    }

    @Test
    public void testBallotValidation(){
        List<Ballot> ballots = getRandomBallots(100, 4);
        STV s = new STV(candidates, ballots, 2, false, 0);
        s.runElection();
        for(Candidate c : candidates){
            ballots = c.getBallots();
            for (Ballot b : ballots){
                System.out.println("code.Ballot: " + b.toString() + ", num ranked: " + b.getRankings().size() + ((b.getRankings().size() < candidates.size() * 0.6) ? " Invalid!" : " Valid!"));
                assertFalse(b.getRankings().size() < (candidates.size() * 0.6));
            }
        }
    }
    //testFilterBallot is the ballot filter test that has been used in the testing log.
    @Test
    public void testFilterBallots() {
        stv.runElection();
        List<Ballot> invalid = stv.getInvalidBallots();
        assertEquals("The invalid ballot list should contain one invalid ballot", 1, invalid.size());
    }
}