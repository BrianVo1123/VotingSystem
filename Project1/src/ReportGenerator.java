import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

public class ReportGenerator {
    private List<Candidate> winners;
    private List<Candidate> losers;
    private String electionType;
    private int numSeats;
    private final LocalDateTime electionTime = LocalDateTime.now();


    public ReportGenerator(){
        winners = new LinkedList<>();
        losers = new LinkedList<>();
        //TODO: setup class
    }
    /**
     * @brief sends report to file at given path
     * @param path String containing path to designated output file
     * @return boolean, true if report was successfully sent, false otherwise
     */
    public boolean sendReport(String path){
        //TODO: write report to txt file at path
        try {
            File fp = new File(path);
            FileWriter writer = new FileWriter(fp);
            writer.write(this.format());
            writer.flush();
            writer.close();
        } catch (IOException e) {
            return false;
        }
        return true;
    }

    public void addWinners(List<Candidate> winners){
        this.winners = new LinkedList<>(winners);
    }
    public void addLosers(List<Candidate> losers){
        this.losers = new LinkedList<>(losers);
    }
    public void setElectionType(String electionType){
        this.electionType = electionType;
    }

    public LocalDateTime getElectionTime(){
        return electionTime;
    }

    public void setNumSeats(int n){
        this.numSeats = n;
    }

    public String format() {
        StringBuilder res = new StringBuilder();
        res.append(electionType).append(" election\n");
        res.append(electionTime.format(DateTimeFormatter.ISO_LOCAL_DATE))
                .append(" | ")
                .append(electionTime.format(DateTimeFormatter.ISO_LOCAL_TIME))
                .append("\n");

        //add candidates
        List<Candidate> candidates = new LinkedList<>(winners);
        candidates.addAll(losers);
        res.append("Candidates:\n");
        for(int i=0; i<candidates.size()-1; i++){
            res.append(candidates.get(i).toString()).append(", ");
        }
        if(!candidates.isEmpty()){
            res.append(candidates.getLast().toString());
        }
        res.append("\n\n");

        res.append("Number of candidates: ").append(winners.size() + losers.size()).append("\n");
        res.append("Number of seats: ").append(numSeats).append("\n");

        res.append("Elected: ");
        for(int i=0; i<winners.size()-1; i++){
            res.append(winners.get(i).toString()).append(", ");
        }
        if(!winners.isEmpty()){
            res.append(winners.getLast().toString());
        }
        res.append("\n");

        res.append("Non-Elected: ");
        for(int i=0; i<losers.size()-1; i++){
            res.append(losers.get(i).toString()).append(", ");
        }
        if(!losers.isEmpty()){
            res.append(losers.getLast().toString());
        }
        res.append("\n");
        return res.toString();
    }
    public static void main(String[] args){
        ReportGenerator me = new ReportGenerator();
        LinkedList<Candidate> temp = new LinkedList<>();
        temp.add(me.getRandomCandidate());
        me.addWinners(temp);
        temp.clear();
        temp.add(me.getRandomCandidate());
        me.addLosers(temp);
        me.sendReport("out/test.txt");
    }
    private final String[] namesFirst = {"Adam","Brian","Andrei","Najma","Kaden","Brent"};
    private final String[] namesLast = {"Holden","Vo","Halzanov","Mahamud","Awad","Elison","Sohn"};
    private final String[] parties = {"Democratic", "Republican", "Independent", "American", "Freedom"};
    private final Random random = new Random();
    private Candidate getRandomCandidate(){
        return new Candidate(
                parties[random.nextInt(parties.length)],
                namesFirst[random.nextInt(namesFirst.length)] +" "+ namesLast[random.nextInt(namesLast.length)]
        );
    }
}
