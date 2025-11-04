import java.util.*;

public class Ballot {

    private List<Integer> rankings; 
    private int ballotID;
    private int shuffleID;
    private int currentPreferenceIndex; 

    private static int count = 0;
     /**
     * @brief Construction.
     * @param rankings The list of candidate rankings associated with this ballot.
     */
    public Ballot(List<Integer> rankings) { 
        this.ballotID = count;
        this.shuffleID = ballotID;
        count++;
        this.rankings = rankings;
        this.currentPreferenceIndex = -1;        
    }
  
     /**
     * @brief Get ranking list.
     * @return The list of rankings for this ballot.
     */
    public List<Integer> getRankings() { 
        return rankings;
    }
  
     /**
     * @brief Set the new rankings lists. 
     * @return The new list of rankings for this ballot.
     */
    public void setRankings(List<Integer>  rankings){
        this.rankings = rankings;
    }
  
     /**
     * @brief Get BallotID.
     * @return The ballot ID.
     */
    public int getBallotID() {
        return ballotID;
    }
  
     /**
     * @brief Get ShuffleID.
     * @return The shuffle ID.
     */
    public int getShuffleID() { 
        return shuffleID;
    }
  
    /**
     * @brief Get the current preference index.
     * @return The current preference index. 
     */
    public int getCurrentPreferenceIndex(){ 
        return currentPreferenceIndex;
    }
  
     /**
     * @brief Set the current preference index 
     * @param currentPreferenceIndes The new current preference index to set.
     */
    public void setCurrentPreferenceIndex(int currentPreferenceIndex){ 
        this.currentPreferenceIndex = currentPreferenceIndex;
    }

     /**
     * @brief Moves the current preference index to the next ranking in the list
     */

    public void nextPreferenceIndex(){ 
        // This method finds the next preference rankings in the list
        int i = rankings.get(currentPreferenceIndex);
        if(rankings.contains(i + 1)){
            currentPreferenceIndex = rankings.indexOf(i + 1);
        }
    }
  
    /**
     * @brief Reset the ID when it done
     */

    public static void resetCount(){ 
        count = 0;
    }

    /**
     * 
     *For Testing Purposes only 
     */
    public void setBallotID(int ballotID) {
        this.ballotID = ballotID;
    }
}