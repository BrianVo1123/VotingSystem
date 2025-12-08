import java.util.List;
import java.util.ArrayList;

/**
 * File Name: code.Election.java
 * Description: This class manages the election data and declares methods
 * that some subclasses will use to run the election processes. After the
 * election process finishes, this class can display the final results.
 * Author: Najma Mahamud
 */
public abstract class Election {
    protected List<Candidate> candidates;
    protected List<Ballot> ballots;
    protected int numSeats;
    protected boolean shuffleEnabled; 
    protected List<Candidate> electedList;     
    protected List<Candidate> nonElectedList;  
    protected String electionType;
    protected int fileNum;


    /**
     * Constructor - constructs a new code.Election object
     * @param candidates A list of the candidates running for election
     * @param ballots A list of the ballots cast by voters
     * @param numSeats The number of seats needed to be filled by the election
     * @param shuffleEnabled A toggle for shuffling votes, if True then ballots are
     *  shuffled, else False
     * @param electionType The type of election process (either code.STV or plurality)
     */
    public Election(List<Candidate> candidates, List<Ballot> ballots, int numSeats, boolean shuffleEnabled, String electionType, int fileNum) {
        this.candidates = candidates;
        this.ballots = ballots;
        this.numSeats = numSeats;
        this.shuffleEnabled = shuffleEnabled;
        this.electionType = electionType;
        this.electedList = new ArrayList<>();
        this.nonElectedList = new ArrayList<>();
        this.fileNum = fileNum;
    }

    /**
     * This is an abstract method that is about running an election algorithm
     */
    public abstract void runElection();

    /**
     * This method displays the election summary results on screen.
     */
    public void displayResults() {
        System.out.println("code.Election Type: " + electionType);
        System.out.println("Number of Candidates: " + candidates.size());
        System.out.println("Number of Ballots: " + ballots.size());
        System.out.println("Number of Seats: " + numSeats);
        System.out.println("Elected Candidates:");
        for (Candidate c : electedList) {
            System.out.println(c.getName() + " [" + c.getParty() + "]");
        }
        System.out.println("Non-Elected Candidates:");
        for (Candidate c : nonElectedList) {
            System.out.println(c.getName() + " [" + c.getParty() + "]");
        }
    }

    
    /**
     * Get the list of elected candidates.
     * @return electedList A list of elected candidates
     */
    public List<Candidate> getElectedList() {
        return electedList;
    }

    /**
     * Get the list of non-elected candidates.
     * @return nonElectedList A list of non-elected candidates
     */
    public List<Candidate> getNonElectedList() {
        return nonElectedList;
    }

    /**
     * Get the number of seats to be filled by the election.
     * @return numSeats The number of seats
     */
    public int getNumSeats() {
        return numSeats;
    }

    public int getFileNum(){ 
        return fileNum;
    }

    /**
     * Get the list of candidates running for election.
     * @return candidates A list of candidates
     */
    public List<Candidate> getCandidates() {
        return candidates;
    }

    /**
     * Get the list of the ballots cast by voters for the election.
     * @return ballots A list of the ballots
     */
    public List<Ballot> getBallots() {
        return ballots;
    }

    /**
     * Returns whether the election has ballot shuffling enabled.
     * @return shuffleEnabled True, if shuffled else False
     */
    public boolean isShuffleEnabled() {
        return shuffleEnabled;
    }

    /**
     * Get the chosen type of election process
     * @return electionType The election type could either be "code.STV" or "plurality"
     */
    public String getElectionType() {
        return electionType;
    }
}
