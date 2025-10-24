public class Ballot{
    static int count=0;
    public int[] rankings;
    public int id;
    public Ballot(int[] rankings){
        this.id = count;
        count++;
        this.rankings = rankings;
    }
    public void setRankings(int[] rankings){ //allows re-organization
        this.rankings = rankings;
    }
    public int[] getRankings(){
        return rankings;
    }
    public static void resetCount(){
        count = 0;
    }
}
