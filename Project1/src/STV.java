import java.util.List;

/**
 * File Name: STV.java
 * Description: This class is responsible for executing the STV algorithm. 
 * Author: Najma Mahamud
 */
public class STV extends Election{

    /**
     * Constructor - constructs a new Election object
     *
     * @param candidates     A list of the candidates running for election
     * @param ballots        A list of the ballots cast by voters
     * @param numSeats       The number of seats needed to be filled by the election
     * @param shuffleEnabled A toggle for shuffling votes, if True then ballots are
     *                       shuffled, else False
     * @param electionType   The type of election process (either STV or plurality)
     */
    public STV(List<Candidate> candidates, List<Ballot> ballots, int numSeats, boolean shuffleEnabled, String electionType) {
        super(candidates, ballots, numSeats, shuffleEnabled, electionType);
    }

    @Override
    public void runElection() {

    }
}
