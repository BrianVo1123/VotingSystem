import java.util.ArrayList;
import java.util.List;


/**
 * Represents a candidate in an election.
 * Stores the candidate's name, party, current vote count and ballots assigned
 * to the candidate.
 */
public class Candidate {
    /** The candidate's party or affiliation. */
    private String party;
    /** The candidate's full/display name. */
    private String name;
    /** Current vote count for plurality-style tallies. */
    private int voteCount;
    /** Ballots assigned to this candidate. */
    private ArrayList<Ballot> assignedBallots;

    /**
     * Construct a Candidate.
     *
     * @param party party or affiliation (may be empty)
     * @param name candidate display name
     */
    public Candidate(String party, String name) {
        this.party = party;
        this.name = name;
        this.voteCount = 0;
        this.assignedBallots = new ArrayList<>();
    }

    /**
     * Get the candidate's party.
     * @return party string (may be empty)
     */
    public String getParty() {
        return party;
    }

    /**
     * Get the candidate's name.
     * @return candidate name
     */
    public String getName() {
        return name;
    }

    /**
     * Get the current vote count for this candidate.
     * @return vote count (non-negative)
     */
    public int getVoteCount() {
        return voteCount;
    }

    /**
     * Get the ballot that assigned to this candidate
     * @return List of ballots assigned to this candidate
     */
     public List<Ballot> getBallots() {
        return assignedBallots;
    }


    /**
     * Add a ballot to this candidate's assigned ballots.
     * @param b Ballot to assign
     */
    public void addBallot(Ballot b) {
        assignedBallots.add(b);
    }

    /**
     * Increment the candidate's vote count by one.
     */
    public void incrementVoteCount() {
        voteCount++;
    }

    public String toString(){
        return String.format("[%s, %s]", this.name, this.party);
    }
}