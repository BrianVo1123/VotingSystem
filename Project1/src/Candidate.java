import java.util.LinkedList;
import java.util.List;

/**
 * note: implementing Comparable allows for Collections.sort() usage
 */
public class Candidate implements Comparable<Candidate>{
    private List<Ballot> ballots;
    private int id;
    private String name;
    private String party;
    private static int counter=0;

    /**
     * @brief  constructor :)
     * @param name, contains candidate name
     * @param party, contains party name
     */
    public Candidate(String name, String party){
        this.id = counter++;
        this.name = name;
        this.party = party;
        this.ballots = new LinkedList<>();
        IdentityTracker.addCandidate(this);
    }

    /**
     * @brief constructor :)
     * @param name, contains candidate name
     * @param party, contains party name
     * @param ballots, contains list of ballots, should probably be a deep copy of the list
     */
    public Candidate(String name, String party, List<Ballot> ballots){
        this.id = counter++;
        this.name = name;
        this.party = party;
        this.ballots = ballots;
        IdentityTracker.addCandidate(this);
    }

    /**
     * @brief compares a candidate to another
     * @param other, other candidate to compare against
     * @return returns integer, positive if this candidate has more ballots, negative if other candidate has more, 0 if tied
     * (returns difference in size)
     */
    public int compareTo(Candidate other){
        return ballots.size() - other.getBallots().size();
    }

    public void addBallot(Ballot b){ //probably good for building candidates 1st round
        this.ballots.add(b);
    }
    public void addBallots(List<Ballot> b){ //probably good for combining candidates in later STV rounds
        this.ballots.addAll(b);
    }
    public List<Ballot> getBallots(){
        return this.ballots;
    }
    public void clearBallots(){ //maybe useful in STV processing
        this.ballots.clear();
    }
    public String getName(){
        return  name;
    }
    public String getParty(){
        return party;
    }
    public int getId(){
        return id;
    }
}
