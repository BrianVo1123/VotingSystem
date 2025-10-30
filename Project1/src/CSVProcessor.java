public class CSVProcessor {
    protected ArrayList<Ballot> ballots;
    protected ArrayList<Candidate> candidates;
    protected ArrayList<String> fileNames;

    public CSVProcessor() {
        this.ballots = new ArrayList<>();
        this.candidates = new ArrayList<>();
        this.fileNames = new ArrayList<>();
    }

    public ArrayList<Ballot> getBallotList() {
        return ballots;
    }

    public ArrayList<Candidate> getCandidates() {
        return candidates;
    }

    public void clearFiles() {
        fileNames.clear();
    }

    public void addFile(String fileName) {
        fileNames.add(fileName);
    }

    public void processFiles() {
        for (String fileName : fileNames) {
            readCSV(fileName);
        }
    }
}