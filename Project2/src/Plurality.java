import java.util.*;
/**
 *  File Name: Plurality.java
 *  Description: This class executing plurality algorithm.
 *  Author : Brian Vo 
 *  
 */
public class Plurality extends Election { 
    
    /**
     * Constructs a new Plurality election
     * @param candidates List of candidates
     * @param ballots List of ballots
     * @param numSeats Number of seats available
     */
    public Plurality(List<Candidate> candidates, List<Ballot> ballots, int numSeats, int fileNum) { 
        super(candidates, ballots, numSeats, false, "Plurality", fileNum);
    }
    /**
     *  Counts the votes for each candidate based on the first preference on each ballot.
     */
    public void countBallot() {
    for (Ballot ballot : ballots) {
        List<Integer> preferences = ballot.getRankings();
        if (!preferences.isEmpty()) {
            int candidateIndex = preferences.get(0); 
            if (candidateIndex < candidates.size()) {
                Candidate candidate = candidates.get(candidateIndex);
                candidate.addBallot(ballot);
                candidate.incrementVoteCount();
            }
        }
    }
}
    
    /**
     *  Sorts the candidate list in descending order based on their vote count.
     * @return A list of candidates sorted by number from high to low votes
     */
    public List<Candidate> SortedCandidate() { 
        candidates.sort((c1, c2) -> Integer.compare(c2.getVoteCount(), c1.getVoteCount()));
        return candidates;
}

    /**
     *  Display election results
     */
    @Override
     public void displayResults() {
        System.out.println("Election Type: " + electionType);
        System.out.println("Number of Candidates: " + candidates.size());
        System.out.println("Number of Ballots: " + ballots.size());
        System.out.println("Number of Seats: " + numSeats);
        System.out.println("Elected Candidates:");
        for (Candidate c : electedList) {
            System.out.println(c.getName() + " [" + c.getParty() + "]");
        }
    }

    /**
     *  Run the plurality election
     */
    @Override
    public void runElection() {
        electedList.clear();

        countBallot();
        candidates = SortedCandidate();
        
        boolean[] alreadyElected = new boolean[candidates.size()];
        for(int i = 0; i < candidates.size(); i++){ 
            if(alreadyElected[i]) continue;
            Candidate candidate = candidates.get(i); 
            if(electedList.contains(candidate)){
                continue;
            }
            List<Candidate> tiesList = new ArrayList<>();
            tiesList.add(candidate);
            alreadyElected[i] = true;

            for(int j = i + 1; j < candidates.size(); j++){ 
                Candidate other = candidates.get(j);

                if(candidate.getVoteCount() == other.getVoteCount()){ 
                    tiesList.add(other);
                    alreadyElected[j] = true;
                }
            }
            
            if (tiesList.size() == 1){  
                electedList.add(candidate);
                
            } else { 
                TieBreaker tieBreaker = new TieBreaker();
                List<Candidate> tieWinners = tieBreaker.pluralityTieDecider(tiesList, numSeats - electedList.size());
                for(Candidate tieWinner : tieWinners){ 
                    if(electedList.size() < numSeats){
                        electedList.add(tieWinner);
                    }
                }
            }
            
            if(electedList.size() == numSeats){ 
                break;
            }
        }
    }
}