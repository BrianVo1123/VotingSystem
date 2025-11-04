import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
/**
 * File Name: ReportGenerator.java
 * Desciption: Generate the report as a text file.
 * Author: Adam Holden
 */
public class ReportGenerator {
    private List<Candidate> winners;
    private List<Candidate> losers;
    private String electionType;
    private int numSeats;
    private final LocalDateTime electionTime = LocalDateTime.now();
    private List<String> distributionReportList = new LinkedList<>();

    public ReportGenerator(){
        winners = new LinkedList<>();
        losers = new LinkedList<>();
        //TODO: setup class
    }

    public ReportGenerator(List<Candidate> winners, List<Candidate> losers, String electionType, int numSeats){
        this.winners = winners;
        this.losers = losers;
        this.electionType = electionType;
        this.numSeats = numSeats;
    }

    public ReportGenerator(Election e){
        this.winners = e.getElectedList();
        this.losers = e.getNonElectedList();
        this.electionType = e.getElectionType();
        this.numSeats = e.getNumSeats();
        if (e instanceof STV) {
            STV stvElection = (STV) e;
            this.distributionReportList = stvElection.getDistributionReport();
        }
    }
    /**
     * Sends report to file at given path
     * @param path String containing path to designated output file
     * @return boolean, true if report was successfully sent, false otherwise
     */
    public boolean sendReport(String path){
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
}
