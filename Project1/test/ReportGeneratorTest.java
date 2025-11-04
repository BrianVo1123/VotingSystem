import org.junit.Assert;
import org.junit.ComparisonFailure;
import org.junit.Test;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

import java.util.LinkedList;
import java.util.List;

import static org.junit.Assert.*;

public class ReportGeneratorTest {
    private final String[] namesFirst = {"Adam","Brian","Andrei","Najma","Kaden","Brent"};
    private final String[] namesLast = {"Holden","Vo","Halzanov","Mahamud","Awad","Elison","Sohn"};
    private final String[] parties = {"Democratic", "Republican", "Independent", "American", "Freedom"};
    private final Random random = new Random();
    private final String[] types = {"Plurality", "STV"};
    private int nextCandidateID = 0;
    private Candidate getRandomCandidate(){
        return new Candidate(
                nextCandidateID++,
                parties[random.nextInt(parties.length)],
                namesFirst[random.nextInt(namesFirst.length)] +" "+ namesLast[random.nextInt(namesLast.length)]
        );
    }

    private ReportGenerator createRandomRG(int winnerBound, int loserBound){
        ReportGenerator rg = new ReportGenerator();
        List<Candidate> winners = new LinkedList<>();
        int w = random.nextInt(winnerBound);
        for(int i = 0; i<w; i++){
            winners.add(getRandomCandidate());
        }
        int l = random.nextInt(loserBound);
        List<Candidate> losers = new LinkedList<>();
        for(int i = 0; i<l; i++){
            losers.add(getRandomCandidate());
        }
        rg.addWinners(winners);
        rg.addLosers(losers);
        rg.setElectionType(types[random.nextInt(2)]);
        rg.setNumSeats(w);
        return rg;
    }
    @Test
    public void formatTest(){
        ReportGenerator rg = new ReportGenerator();
        String type = types[random.nextInt(2)];
        int numSeats = random.nextInt(200);
        LocalDateTime time = rg.getElectionTime();
        rg.setElectionType(type);
        rg.setNumSeats(numSeats);
        List<Candidate> winners = new LinkedList<>();
        List<String> winnersNames = new LinkedList<>();
        for(int i = 0; i<100; i++){
            winners.add(getRandomCandidate());
            winnersNames.add(winners.getLast().toString());
        }
        List<Candidate> losers = new LinkedList<>();
        List<String> losersNames = new LinkedList<>();
        for(int i = 0; i<100; i++){
            losers.add(getRandomCandidate());
            losersNames.add(losers.getLast().toString());
        }
        rg.addWinners(winners);
        rg.addLosers(losers);
        String winnerString = String.join(", ", winnersNames);
        String loserString = String.join(", ", losersNames);
        String res = String.format(
                """
                %s election
                %s | %s
                Candidates:
                %s

                Number of candidates: %d
                Number of seats: %d
                Elected: %s
                Non-Elected: %s
                """,

                type, time.format(DateTimeFormatter.ISO_LOCAL_DATE), time.format(DateTimeFormatter.ISO_LOCAL_TIME),
                winnerString + ", " + loserString,
                winnersNames.size()+losersNames.size(),
                numSeats,
                winnerString,
                loserString
        );
        System.out.println("expecting:\n" + res);
        System.out.println("got:\n" + rg.format());
        assertEquals(res, rg.format());
    }

    @Test
    public void sendReportTest(){
        ReportGenerator rg = createRandomRG(100,100);

        String TEST_PATH = "Project1/testing/test.txt";
        System.out.println("sending report to: " + TEST_PATH);
        if(!rg.sendReport(TEST_PATH)){
            fail("error sending report");
        }

        try {
            File fp = new File(TEST_PATH);
            FileReader reader = new FileReader(fp);
            char[] buf = new char[rg.format().length()];
            reader.read(buf);
            System.out.println("from file:\n"+new String(buf));
            System.out.println("expecting:\n"+rg.format());
            reader.close();
            assertEquals(rg.format(), new String(buf));
        } catch (IOException e) {
            fail("IOException: " + e);
        }
    }

    public void sendReportTest(int n){
        ReportGenerator rg = createRandomRG(n,n);

        String TEST_PATH = "out/test.txt";
        System.out.println("sending report to: " + TEST_PATH);
        if(!rg.sendReport(TEST_PATH)){
            fail("error sending report");
        }

        try {
            File fp = new File(TEST_PATH);
            FileReader reader = new FileReader(fp);
            char[] buf = new char[rg.format().length()];
            reader.read(buf);
            System.out.println("from file:\n"+new String(buf));
            System.out.println("expecting:\n"+rg.format());
            reader.close();
            assertEquals(rg.format(), new String(buf));
        } catch (IOException e) {
            fail("IOException: " + e);
        }
    }

    @Test
    public void testManyFormats(){
        for(int j=1; j<100; j++){
            ReportGenerator rg = new ReportGenerator();
            String type = types[random.nextInt(2)];
            int w = random.nextInt(j);
            int l = random.nextInt(j);
            int numSeats = w;
            LocalDateTime time = rg.getElectionTime();
            rg.setElectionType(type);
            rg.setNumSeats(numSeats);
            List<Candidate> winners = new LinkedList<>();
            List<String> winnersNames = new LinkedList<>();
            for(int i = 0; i<w; i++){
                winners.add(getRandomCandidate());
                winnersNames.add(winners.getLast().toString());
            }
            List<Candidate> losers = new LinkedList<>();
            List<String> losersNames = new LinkedList<>();
            for(int i = 0; i<l; i++){
                losers.add(getRandomCandidate());
                losersNames.add(losers.getLast().toString());
            }
            rg.addWinners(winners);
            rg.addLosers(losers);
            String winnerString = String.join(", ", winnersNames);
            String loserString = String.join(", ", losersNames);
            String res = String.format(
                    """
                    %s election
                    %s | %s
                    Candidates:
                    %s
    
                    Number of candidates: %d
                    Number of seats: %d
                    Elected: %s
                    Non-Elected: %s
                    """,

                    type, time.format(DateTimeFormatter.ISO_LOCAL_DATE), time.format(DateTimeFormatter.ISO_LOCAL_TIME),
                    winnerString + ((!winnerString.isEmpty() && !loserString.isEmpty()) ? ", " : "") + loserString,
                    winnersNames.size()+losersNames.size(),
                    numSeats,
                    winnerString,
                    loserString
            );
            System.out.println("expecting:\n" + res);
            System.out.println("got:\n" + rg.format());
            assertEquals(res, rg.format());
        }
    }

    @Test
    public void testManySends(){
        for(int i=1; i<100; i++){
            sendReportTest(i);
        }
    }

}
