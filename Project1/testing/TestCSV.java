import java.util.List;

public class TestCSV {
    public static void main(String[] args) {
        String csvPath = "Project1/test_stv.csv";
        if (args.length > 0) csvPath = args[0];

        CSVProcessor p = new CSVProcessor();
        p.addFile(csvPath);
        p.processFiles();

        System.out.println("Candidates parsed: " + p.getCandidates().size());
        for (int i = 0; i < p.getCandidates().size(); i++) {
            Candidate c = p.getCandidates().get(i);
            System.out.println(i + ": " + c.getName() + " (" + c.getParty() + ")");
        }

        System.out.println("Ballots parsed: " + p.getBallotList().size());
        for (int i = 0; i < p.getBallotList().size(); i++) {
            Ballot b = p.getBallotList().get(i);
            List<Integer> ranks = b.getRankings();
            System.out.println("Ballot " + i + " rankings (candidate indices in preference order): " + ranks);
        }
    }
}
