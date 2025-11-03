import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


/**
 * File Name: TieBreaker.java
 * Description: This class is responsible for executing an electronic "fair coin toss"
 * that will determine a winner in the case of a tie.
 * Author: Najma Mahamud
 */


public class TieBreaker {
    
    public List<Candidate> pluralityTieDecider(List<Candidate> tiedCandidates, int numWinners) {
        if (tiedCandidates == null || tiedCandidates.isEmpty() || numWinners <= 0) {
            return new ArrayList<>();
        }
        
        List<Candidate> shuffled = new ArrayList<>(tiedCandidates);
        Collections.shuffle(shuffled);
        return shuffled.subList(0, Math.min(numWinners, shuffled.size()));
    }
}
