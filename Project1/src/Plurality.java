import java.util.*;
/**
 * @brief Plurality voting system implementation
 */
public class Plurality extends Election { 
    
    /**
     * @brief Constructor
     * @param candidates List of candidates
     * @param ballots List of ballots
     * @param numSeats Number of seats available
     */
    public Plurality(List<Candidate> candidates, List<Ballot> ballots, int numSeats) { 
        super(candidates, ballots, numSeats);
    }
     
    /**
     * @brief Count votes for each candidate
     */
    public void countBallot(){ 
        for(Ballot ballot : ballots){ 
            int index = ballot.getRankings().indexOf(1); //It would only take the value 1.
            if(index != - 1){
                Candidate candidate = candidates.get(ballot.getCurrentPreferenceIndex());
                candidate.addBallot(ballot);
            }
        }
    }
    
    /**
     * @brief Sort candidates list based on the ballot size
     */
    public List<Candidate> SortedCandidate(){ 
        
    }

    /**
     * @brief Display election results
     */
    public void displayResult(){ 
        // Print result
    }

    /**
     * @brief Run the plurality election
     */
    @Override
    public void runElection() {
        countBallot();
        candidates = SortedCandidate();
        
        for(int i = 0; i < candidates.size(); i++){ 
            Candidate candidate = candidates.get(i); 
            List<Candidate> tiesList = new ArrayList<>();
            tiesList.add(candidate);

            for(int j = i + 1; j < candidates.size(); j++){ 
                Candidate other = candidates.get(j);

                if(candidate.equal(other)){ 
                    tiesList.add(other);
                }
            }
            
            if (tiesList.size() == 1){  
                electedCandidates.add(candidate);
            } else { 
                ties = tieBreaker(tiesList);
                electedCandidates.add(tiesList.get(0));
            }
            
            if(electedCandidates.size() == numSeats){ 
                break;
            } 
        }
    }
}