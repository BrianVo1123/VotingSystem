import java.util.*;
/**
 * File Name: code.Ballot.java
 * Description: Represents a ballot in an election system with candidate rankings.
 * Each ballot maintains its own preferences and current state during vote counting.
 * Author: Brian Vo
 */
public class Ballot {

    private List<Integer> rankings; 
    private int ballotID;
    private int shuffleID;
    private int currentPreferenceIndex; 

    private static int count = 0;
     /**
     * Construction.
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
     * Get ranking list.
     * @return The list of rankings for this ballot.
     */
    public List<Integer> getRankings() { 
        return rankings;
    }
  
     /**
     * Set the new rankings lists. 
     * The new list of rankings for this ballot.
     */
    public void setRankings(List<Integer>  rankings){
        this.rankings = rankings;
    }
  
     /**
     * Get BallotID.
     * @return The ballot ID.
     */
    public int getBallotID() {
        return ballotID;
    }
  
     /**
     * Get ShuffleID.
     * @return The shuffle ID.
     */
    public int getShuffleID() { 
        return shuffleID;
    }
  
    /**
     * Get the current preference index.
     * @return The current preference index. 
     */
    public int getCurrentPreferenceIndex(){ 
        return currentPreferenceIndex;
    }
  
     /**
     * Set the current preference index 
     * @param currentPreferenceIndex The new current preference index to set.
     */
    public void setCurrentPreferenceIndex(int currentPreferenceIndex){ 
        this.currentPreferenceIndex = currentPreferenceIndex;
    }

     /**
     * Moves the current preference index to the next ranking in the list
     */

    public void nextPreferenceIndex(){ 
        // This method finds the next preference rankings in the list
        int i = rankings.get(currentPreferenceIndex);
        if(rankings.contains(i + 1)){
            currentPreferenceIndex = rankings.indexOf(i + 1);
        }
    }
  
    /**
     * Reset the ID when it done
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