/**
 * File Name: TieBreaker.java
 * Description: This class is responsible for executing an electronic "fair coin toss"
 * that will determine a winner in the case of a tie.
 * Author: Najma Mahamud, and Adam Holden
 */

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TieBreaker {
    

    /**
     * Plurality elections' tie breaker.
     * When tie occurs, the system resolves it via electronic random selection.
     * @param tiedCandidates A list of tied candidates
     * @param numWinners The number of winners that should be selected from the tie
     * @return A list of candidates who should be eliminated according to 
     */
    public List<Candidate> pluralityTieDecider(List<Candidate> tiedCandidates, int numWinners) {
        if (tiedCandidates == null || tiedCandidates.isEmpty() || numWinners <= 0) {
            return new ArrayList<>();
        }
        
        List<Candidate> shuffled = new ArrayList<>(tiedCandidates);
        Collections.shuffle(shuffled);
        return shuffled.subList(0, Math.min(numWinners, shuffled.size()));
    }

     /**
     * STV elections' tie breaker.
     * Eliminates candidate who received the last ballot.
     * @param tiedCandidates List of tied candidates
     * @return Candidate who should be eliminated according to last ballot rule
     */
    public static Candidate stvTieDecider(List<Candidate> tiedCandidates) {
        if (tiedCandidates == null || tiedCandidates.isEmpty()) {
            return null;
        }
        
        Candidate candidateToEliminate = null;
        int latestFirstBallotID = -1;

        for (Candidate c : tiedCandidates) {
            int firstBallotID = Integer.MAX_VALUE;
            for (Ballot b : c.getBallots()) {
                if (b.getBallotID() < firstBallotID) {
                firstBallotID = b.getBallotID();
                }
            }

            if (firstBallotID > latestFirstBallotID) {
            latestFirstBallotID = firstBallotID;
            candidateToEliminate = c;
            }
        }
        return candidateToEliminate;
    }


}

