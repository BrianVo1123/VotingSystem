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

    private static class TesterElection extends Election {
        public TesterElection(List<Candidate> candidates, List<Ballot> ballots, int numSeats, boolean shuffleEnabled, String electionType, int fileNum) {
            super(candidates, ballots, numSeats, shuffleEnabled, electionType, fileNum);
        }

        @Override
        public void runElection() {
            electedList.clear();
            nonElectedList.clear();

            int seatsToFill = Math.min(numSeats, candidates.size());
            electedList.addAll(candidates.subList(0, seatsToFill));
            if (candidates.size() > seatsToFill) {
                nonElectedList.addAll(candidates.subList(seatsToFill, candidates.size()));
            }
        }
    }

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

        election = new TesterElection(candidates, ballots, 2, true, "Fake", 0);
    }

    @Test
    public void testingGetters() {
        assertEquals("code.Candidate list size should be 4", 4, election.getCandidates().size());
        assertEquals("code.Ballot list size should be 3", 3, election.getBallots().size());
        assertEquals("Number of seats should be 2", 2, election.getNumSeats());
        assertTrue("Shuffle should be enabled", election.isShuffleEnabled());
        assertEquals("code.Election type should be Fake", "Fake", election.getElectionType());
    }
    
    @Test
    public void testElectionListSizes() {
        election.runElection();
        assertEquals("Number of seats and number of elected candidates should be the same", election.getNumSeats(), election.getElectedList().size());
        assertEquals("The total amount of candidates should be equal to the amount of candidates on the two lists",
                election.getCandidates().size(),
                election.getElectedList().size() + election.getNonElectedList().size());
    }


    @Test
    public void testAfterRunElectionLists() {
        election.runElection();

        List<Candidate> elected = election.getElectedList();
        List<Candidate> nonElected = election.getNonElectedList();

        assertTrue("The elected list should contain Shana", elected.contains(candidates.get(0)));
        assertTrue("The dlected list should contain Jody", elected.contains(candidates.get(1)));
        assertTrue("The non-elected list should contain Ahmed", nonElected.contains(candidates.get(2)));
        assertTrue("The non-elected list should contain Mark", nonElected.contains(candidates.get(3)));
    }
    
}
