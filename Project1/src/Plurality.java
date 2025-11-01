import java.util.*;
/**
 * @brief Plurality voting system implementation
 */
public class Plurality extends Election { 
    
    /**
     * @brief Constructs a new Plurality election
     * @param candidates List of candidates
     * @param ballots List of ballots
     * @param numSeats Number of seats available
     */
    public Plurality(List<Candidate> candidates, List<Ballot> ballots, int numSeats) { 
        super(candidates, ballots, numSeats);
    }
     
    /**
     * @brief Counts the votes for each candidate based on the first preference on each ballot.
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
     * @brief Sorts the candidate list in descending order based on their vote count.
     * @return A list of candidates sorted by number from high to low votes
     */
    public List<Candidate> SortedCandidate(){ 
        Collections.sort(candidate, Collections.reverseOrder()); 
        return candidate;

    }

    /**
     * @brief Display election results
     */
    public void displayResult(){ 
        // Print result
        System.out.println("Total Number of ballots: " + ballots.size());
        System.out.println("Number of Candidates: " + candidates.size());
        System.out.println("Number of Seats: " + seats);
        System.out.print("List of Elected: ");
        for (Candidate c : electedCandidates) {
            System.out.print(c.getName() + " (" + c.getVoteCount().size() + " votes) ");
        }
    }

    /**
     * @brief Run the plurality election
     */
    @Override
    public void runElection() {
        electedCandidates.clear();
        nonelectedCandidates.clear();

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