import java.util.*;

/**
 * The code.MV class implements the Municipal Voting (code.MV) election algorithm.
 * 
 * Municipal Voting is a non-ranked, multi-winner election system where each voter
 * may cast a vote (marked as a "1" in the ballot) for up to the number of available seats.
 * Each "1" represents one approval vote for the corresponding candidate. A ballot may contain
 * multiple "1"s, meaning the voter selected multiple candidates.
 *
 * code.MV determines winners based on simple plurality: the candidates with the highest number of
 * total votes (number of "1"s received) win the available seats. 
 */
public class MV extends Election {

    /** 
     * Total number of votes cast across all ballots.
     * This equals the total number of "1"s found in the CSV ballot data.
     */
    private int total_votes;

    /**
     * Constructs a Municipal Voting (code.MV) election.
     *
     * @param candidates the list of candidate objects participating in the election
     * @param ballots    the list of ballots read from input files
     * @param numSeats   the number of seats available in this election
     * @param fileNum    number of files used
     */
    public MV(List<Candidate> candidates, List<Ballot> ballots, int numSeats, int fileNum) { 
        super(candidates, ballots, numSeats, false, "code.MV", fileNum);
        total_votes = 0;
    }

    /**
     * Counts all votes in the election by examining each ballot.
     * 
     * code.MV ballots consist of a list of integers where a value of 1 means
     * that the voter selected the corresponding candidate. Each "1" counts 
     * as one vote for that candidate. A ballot may contain multiple "1"s.
     * 
     * This method iterates through every ballot and:
     *   - Adds a vote to each candidate with a "1" in their corresponding column
     *   - Tracks the total number of votes cast
     */
   public void countBallot() {
    for (Ballot ballot : ballots) {
        List<Integer> approvedCandidates = ballot.getRankings(); // Contains ALL approved candidates
        
        for (int candidateIndex : approvedCandidates) {
            if (candidateIndex < candidates.size()) {
                Candidate candidate = candidates.get(candidateIndex);
                candidate.addBallot(ballot);
                candidate.incrementVoteCount();
                total_votes++; // Count EACH approval
            }
        }
    }
}

    /**
     * Sorts all candidates in descending order according to their vote counts.
     *
     * @return the list of candidates sorted by votes received
     */
    public List<Candidate> sortCandidates() { 
        candidates.sort((c1, c2) -> Integer.compare(c2.getVoteCount(), c1.getVoteCount()));
        return candidates;
    }

    /**
     * Returns the total number of votes cast in the election.
     * This equals the total number of "1"s found across all ballots.
     *
     * @return the total vote count
     */
    public int getVote() { 
        return total_votes; //Get total vote
    }

    /**
     *  Display:
     *   - Total number of ballots
     *   - Number of candidates
     *   - Number of seats
     *   - Total number of votes (total number of 1s)
     *   - List of elected candidates and their vote counts
     *   - All candidates sorted by vote totals, along with the percentage
     *     of total votes they received
     */
    @Override
    public void displayResults() { 
        //Display results
        System.out.println("Type of code.Election: code.MV (Municipal Voting)");
        System.out.println("Number of Seats: " + numSeats);
        System.out.println("Number of Files: " + fileNum);
        System.out.println("Total Number of ballots: " + ballots.size());
        System.out.println("Number of Candidates: " + candidates.size());
        System.out.println("Number of votes cast: " + total_votes);
        
        System.out.print("List of Elected: ");
        for (Candidate c : electedList) {
            System.out.print(c.getName() + " (" + c.getVoteCount() + " votes) ");
        }

        System.out.println(); 
        System.out.println("Candidates sorted by number of votes:");
        printBallots();
    }

    /**
     * Prints each candidate’s vote statistics, including:
     *   - code.Candidate name
     *   - Total votes received
     *   - Percentage of all votes cast
     */
    public void printBallots() { 
        for (Candidate c : candidates) { 
            double per = total_votes == 0 ? 0 : (100.0 * c.getVoteCount() / total_votes);
            System.out.println(c.getName() + " " + c.getVoteCount() + " (" + per + "% of votes)");
        }
    }

    /**
     * Runs the full code.MV election process:
     *   1. Count all votes using code.MV ballot rules.
     *   2. Sort candidates in descending order by vote count.
     *   3. Select winners until all seats are filled:
     *        - If the next candidate has a unique vote count, they are elected.
     *        - If multiple candidates tie for remaining seats, a tie-breaking
     *          mechanism is invoked to select winners randomly and fairly.
     */
    @Override
    public void runElection() {
        countBallot();
        candidates = sortCandidates();
        electedList.clear();
        nonElectedList.clear();
        
        boolean[] alreadyElected = new boolean[candidates.size()];
        
        for (int i = 0; i < candidates.size() && electedList.size() < numSeats; i++) {
            if (alreadyElected[i]) continue;
            
            Candidate current = candidates.get(i);
            List<Candidate> ties = new ArrayList<>();
            ties.add(current);
            
            // Find all candidates tied with current
            for (int j = i + 1; j < candidates.size(); j++) {
                if (alreadyElected[j]) continue;
                
                Candidate other = candidates.get(j);
                if (other.getVoteCount() == current.getVoteCount()) {
                    ties.add(other);
                }
            }
            
            if (ties.size() == 1) {
                electedList.add(current);
                alreadyElected[i] = true;
            } else {
                // Handle tie
                TieBreaker tieBreaker = new TieBreaker();
                List<Candidate> tieWinners = tieBreaker.pluralityTieDecider(
                    ties, Math.min(numSeats - electedList.size(), ties.size())
                );
                
                for (Candidate winner : tieWinners) {
                    if (electedList.size() < numSeats) {
                        electedList.add(winner);
                        int winnerIndex = candidates.indexOf(winner);
                        if (winnerIndex >= 0) alreadyElected[winnerIndex] = true;
                    }
                }
            }
        }
        nonElectedList.addAll(candidates);
        nonElectedList.removeAll(electedList);
    }
}
