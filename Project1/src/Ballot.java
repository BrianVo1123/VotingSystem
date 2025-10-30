import java.util.List;
public class Ballot {

    private List<Integer> rankings; 
    private int ballotID;
    private int shuffleID;
    private int currentPreferenceIndex; 
    private int count;
     /**
     * @brief Construction
     */
    public Ballot(List<Integer> rankings) { 
        this.ballotID = count;
        this.shuffleID = ballotID;
        count++;
        this.rankings = rankings;
        this.currentPreferenceIndex = -1;        
    }
     /**
     * @brief Get ranking list
     */
    public List<Integer>  getRankings() { 
        return rankings;
    }
     /**
     * @brief Set the new rankings lists. 
     */
    public void setRankings(List<Integer>  rankings){
        this.rankings = rankings;
    }
     /**
     * @brief Get BallotID
     */
    public int getBallotID() {
        return ballotID;
    }
     /**
     * @brief Get ShuffleID
     */
    public int getShuffleID() { 
        return shuffleID;
    }
    /**
     * @brief Get the current preference index
     */
    public int getCurrentPreferenceIndex(){ 
        return currentPreferenceIndex;
    }
     /**
     * @brief Set the current preference index 
     * @param currentPreferenceIndes The current preference index
     */
    public void setCurrentPreferenceIndex(int currentPreferenceIndex){ 
        this.currentPreferenceIndex = currentPreferenceIndex;
    }

     /**
     * @brief Get the next preference index at the current index
     */

    public void nextPreferenceIndex(){ 
        // This method finds the next preference rankings in the list
        int i = rankings.get(currentPreferenceIndex);
        if(rankings.contains(i + 1)){
            currentPreferenceIndex = rankings.indexOf(i + 1);
        }
        return;
    }
    /**
     * @brief Reset the ID when it done
     */
    public void resetCount(){ 
        count = 0;
    }
}