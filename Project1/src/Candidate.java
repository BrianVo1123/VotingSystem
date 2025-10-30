public class Candidate {
    private String party;
    private String name;
    private int voteCount;
    private ArrayList<Ballot> assignedBallots;

    public Candidate(String party, String name) {
        this.party = party;
        this.name = name;
        this.voteCount = 0;
        this.assignedBallots = new ArrayList<>();
    }

    public String getParty() {
        return party;
    }

    public String getName() {
        return name;
    }

    public int getVoteCount() {
        return voteCount;
    }
}