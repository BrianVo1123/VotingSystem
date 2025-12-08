import java.util.ArrayList;
import java.util.List;

/**
 * File Name: code.Candidate.java
 * Description: Represents a candidate in an election.
 * Stores the candidate's name, party, current vote count and ballots assigned
 * to the candidate.
 * Author: Andrei Halzanov
 */
public class Candidate {
    /** The candidate's party or affiliation. */
    private String party;
    /** The candidate's full/display name. */
    private String name;
    /** Current vote count for plurality-style tallies. */
    private int voteCount;
    /** The candidate's assigned Id number */
    private final int candidateID;
    /** Ballots assigned to this candidate. */
    private ArrayList<Ballot> assignedBallots;

    /**
     * Construct a code.Candidate.
     * @param candidateID unique number for this candidate
     * @param party party or affiliation (may be empty)
     * @param name candidate display name
     */
    public Candidate(int candidateID, String party, String name) {
        this.candidateID = candidateID;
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
    * Get the candidate's Id number
    * @return candidate's Id number
    */
    public int getCandidateID() {
        return candidateID;
    }

    /**
     * Get the current vote count for this candidate.
     * @return vote count (non-negative)
     */
    public int getVoteCount() {
        return voteCount;
    }

    /**
     * Add a ballot to this candidate's assigned ballots.
     * @param b code.Ballot to assign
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

    /**
     * Reset the candidate's vote count to zero.
     */
    public void resetVotes() {
        voteCount = 0;
    }

    /**
     * Get the list of ballots assigned to the candidate.
     * @return A list of the candidate's assigned ballots
     */
     public List<Ballot> getBallots() {
        return assignedBallots;
    }

    /**
     * This method clears all ballots assigned to the candidate.
     */
    public void clearBallots() {
        assignedBallots.clear();
    }


    public String toString(){
        return String.format("[%s, %s]", this.name, this.party);
    }
}