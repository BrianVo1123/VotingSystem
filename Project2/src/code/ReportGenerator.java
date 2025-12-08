import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedList;
import java.util.List;

/**
 * File Name: code.ReportGenerator.java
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
    private List<Ballot> invalidBallots = new LinkedList<>();
    private String displayString;

    public ReportGenerator(){
        winners = new LinkedList<>();
        losers = new LinkedList<>();
        //TODO: setup class
    }

    /**
     * Constructor
     * @param winners code.Candidate List, containing winners
     * @param losers code.Candidate List, containing losers
     * @param electionType String, represents election type
     * @param numSeats integer, contains number of seats
     */
    public ReportGenerator(List<Candidate> winners, List<Candidate> losers, String electionType, int numSeats){
        this.winners = winners;
        this.losers = losers;
        this.electionType = electionType;
        this.numSeats = numSeats;
    }

    /**
     * Constructor from election object
     * @param e code.Election object to pull data from
     */
    public ReportGenerator(Election e){
        this.winners = e.getElectedList();
        this.losers = e.getNonElectedList();
        this.electionType = e.getElectionType();
        this.numSeats = e.getNumSeats();
        if (e instanceof STV stvElection) {
            this.distributionReportList = stvElection.getDistributionReport();
            this.invalidBallots = stvElection.getInvalidBallots();
        }
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream newOut = new PrintStream(baos);
        System.setOut(newOut);
        e.displayResults();
        System.setOut(originalOut);
        this.displayString = (baos.toString());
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
            writer.write(this.getOutput());
            writer.flush();
            writer.close();
        } catch (IOException e) {
            return false;
        }
        return true;
    }

    public String getBallots(){
        StringBuilder res = new StringBuilder();
        for (Ballot b : invalidBallots){
            res.append("code.Ballot id: ").append(b.getBallotID()).append(", Rankings: ");
            for(int i = 0; i<b.getRankings().size(); i++){
                res.append(b.getRankings().get(i));
                if(i != b.getRankings().size()-1){
                    res.append(", ");
                }
            }
            res.append("\n");
        }
        return res.toString();
    }

    public boolean sendBallotReport(String path){
        try {
            File fp = new File(path);
            FileWriter writer = new FileWriter(fp);
            String res = getBallots();
            writer.write(res);
            writer.flush();
            writer.close();
        } catch (IOException e) {
            return false;
        }
        return true;
    }

    /**
     * Formats output based on election type
     * @return String containing formatted data
     */
    public String getOutput(){
        String res = this.format();
        if(this.electionType.equals("code.STV")){
            res += this.specialFormat();
        }
        return res;
    }

    /**
     * Sets the winner list
     * @param winners code.Candidate List
     */
    public void setWinners(List<Candidate> winners){
        this.winners = new LinkedList<>(winners);
    }

    /**
     * sets the loser list
     * @param losers code.Candidate List
     */
    public void setLosers(List<Candidate> losers){
        this.losers = new LinkedList<>(losers);
    }

    /**
     * Sets the string representing election type
     * @param electionType String, represents election type (code.STV or code.Plurality)
     */
    public void setElectionType(String electionType){
        this.electionType = electionType;
    }

    /**
     * get the time of the election, used for testing
     * @return LocalDateTime containing time of election
     */
    public LocalDateTime getElectionTime(){
        return electionTime;
    }

    /**
     * Sets number of seats
     * @param n integer, contains number of seats
     */
    public void setNumSeats(int n){
        this.numSeats = n;
    }

    /**
     * Formats data into string for output
     * @return String containing output
     */
    public String format() {
        if(electionType.equals("code.MV")){
            return displayString;
        }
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

    /**
     * Handles special formatting for code.STV only info
     * @return String containing formatted data
     */
    public String specialFormat(){
        if(!this.electionType.equals("code.STV")){
            return "";
        }
        StringBuilder res = new StringBuilder();
        for (String line : this.distributionReportList){
            res.append(line).append("\n");
        }
        if(this.invalidBallots.size() == 1){
            res.append("1 invalid ballot\n");
        } else{
            res.append(this.invalidBallots.size()).append(" invalid ballots\n");
        }
        return res.toString();
    }
}
