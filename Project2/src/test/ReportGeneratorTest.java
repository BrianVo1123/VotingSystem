import org.junit.Test;

import java.io.*;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static org.junit.Assert.*;

public class ReportGeneratorTest {
    private final String[] namesFirst = {"Adam","Brian","Andrei","Najma","Kaden","Brent"};
    private final String[] namesLast = {"Holden","Vo","Halzanov","Mahamud","Awad","Elison","Sohn"};
    private final String[] parties = {"Democratic", "Republican", "Independent", "American", "Freedom"};
    private final Random random = new Random();
    private final String[] types = {"code.Plurality", "code.STV", "code.MV"};
    private int nextCandidateID = 0;
    private Candidate getRandomCandidate(){
        return new Candidate(
                nextCandidateID++,
                parties[random.nextInt(parties.length)],
                namesFirst[random.nextInt(namesFirst.length)] +" "+ namesLast[random.nextInt(namesLast.length)]
        );
    }

    private Ballot getRandomBallot(List<Candidate> candidates, String etype){
        Ballot res;
        int ranked = random.nextInt(candidates.size());
        if(etype.equals("code.STV")){
            Set<Integer> chosen = new HashSet<>();
            while(chosen.size() < ranked && chosen.size() < candidates.size()){
                chosen.add(random.nextInt(candidates.size()));
            }
            res = new Ballot(new LinkedList<>(chosen));
        } else if (etype.equals("code.MV")) {
            Set<Integer> chosen = new HashSet<>();
            while(chosen.size() < 3 && chosen.size() < candidates.size()){
                chosen.add(random.nextInt(candidates.size()));
            }
            res = new Ballot(new LinkedList<>(chosen));
        } else if (etype.equals("code.Plurality")){
            res = new Ballot(List.of(ranked));
        } else { //invalid type
            return null;
        }
        return res;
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
        rg.setWinners(winners);
        rg.setLosers(losers);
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
        rg.setWinners(winners);
        rg.setLosers(losers);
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

        String TEST_PATH = "testing/test.txt";
        System.out.println("sending report to: " + Path.of(TEST_PATH).toAbsolutePath().toString());
        if(!rg.sendReport(TEST_PATH)){
            fail("error sending report");
        }

        try {
            File fp = new File(TEST_PATH);
            FileReader reader = new FileReader(fp);
            char[] buf = new char[rg.getOutput().length()];
            reader.read(buf);
            System.out.println("from file:\n"+new String(buf));
            System.out.println("expecting:\n"+rg.getOutput());
            reader.close();
            assertEquals(rg.getOutput(), new String(buf));
        } catch (IOException e) {
            fail("IOException: " + e);
        }
    }

    @Test
    public void sendBallotsTest(){
        ReportGenerator rg = createRandomRG(100,100);

        String TEST_PATH = "testing/test.txt";
        System.out.println("sending report to: " + Path.of(TEST_PATH).toAbsolutePath().toString());
        if(!rg.sendBallotReport(TEST_PATH)){
            fail("error sending report");
        }

        try {
            File fp = new File(TEST_PATH);
            FileReader reader = new FileReader(fp);
            char[] buf = new char[rg.getBallots().length()];
            reader.read(buf);
            System.out.println("from file:\n"+new String(buf));
            System.out.println("expecting:\n"+rg.getBallots());
            reader.close();
            assertEquals(rg.getBallots(), new String(buf));
        } catch (IOException e) {
            fail("IOException: " + e);
        }
    }

    public void sendReportTest(int n){
        ReportGenerator rg = createRandomRG(n,n);

        String TEST_PATH = "testing/test.txt";
        System.out.println("sending report to: " + Path.of(TEST_PATH).toAbsolutePath().toString());
        if(!rg.sendReport(TEST_PATH)){
            fail("error sending report");
        }

        try {
            File fp = new File(TEST_PATH);
            FileReader reader = new FileReader(fp);
            char[] buf = new char[rg.getOutput().length()];
            reader.read(buf);
            System.out.println("from file:\n"+new String(buf));
            System.out.println("expecting:\n"+rg.getOutput());
            reader.close();
            assertEquals(rg.getOutput(), new String(buf));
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
            rg.setWinners(winners);
            rg.setLosers(losers);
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

    @Test
    public void testSpecialFormat(){
        List<Candidate> candidates = new LinkedList<>();
        List<Ballot> ballots = new LinkedList<>();
        for(int i=random.nextInt(10); i>=0; i--){
            candidates.add(getRandomCandidate());
        }
        for(int i=random.nextInt(100); i>=0; i--){
            ballots.add(getRandomBallot(candidates, "code.STV"));
        }
        int numseats = random.nextInt(candidates.size());
        STV e = new STV(
                candidates,
                ballots,
                numseats,
                false,
                0
        );
        e.runElection();
        int num_invalid = e.getInvalidBallots().size();
        String cString = String.join("\n", e.getDistributionReport());
        if (!cString.isEmpty()) cString += "\n";
        ReportGenerator rg = new ReportGenerator(e);
        String expected = String.format(
                "%s%d invalid ballot%s\n", cString, num_invalid, (num_invalid == 1)? "" : "s"
        );
        assertEquals(expected, rg.specialFormat());
    }


    private boolean testSpecialFormat(int c, int b){
        List<Candidate> candidates = new LinkedList<>();
        List<Ballot> ballots = new LinkedList<>();
        for(int i=c; i>=0; i--){
            candidates.add(getRandomCandidate());
        }
        for(int i=b; i>=0; i--){
            ballots.add(getRandomBallot(candidates, "code.STV"));
        }
        int numseats = random.nextInt(candidates.size());
        STV e = new STV(
                candidates,
                ballots,
                numseats,
                false,
                0
        );
        e.runElection();
        int num_invalid = e.getInvalidBallots().size();
        String cString = String.join("\n", e.getDistributionReport());
        if(!cString.isEmpty()) cString += "\n";
        ReportGenerator rg = new ReportGenerator(e);
        String expected = String.format(
                "%s%d invalid ballot%s\n", cString, num_invalid, (num_invalid == 1)? "" : "s"
        );
        assertEquals(expected, rg.specialFormat());
        return (expected.equals(rg.specialFormat()));
    }

    @Test
    public void testManySpecialFormat(){
        boolean pass = true;
        for(int i=0; i<10; i++){
            for(int j=0; j<100; j++){
                pass &= (testSpecialFormat(i,j));
            }
        }
        assertTrue(pass);
    }

    @Test
    public void testDisplayString(){
        String[] display_types = {"code.MV"};
        for (int j=0; j< display_types.length; j++){
            String s = display_types[j];
            List<Candidate> candidates = new LinkedList<>();
            for(int i=10; i>=0; i--){
                candidates.add(getRandomCandidate());
            }
            List<Ballot> ballots = new LinkedList<>();
            for(int i=100; i>=0; i--){
                ballots.add(getRandomBallot(candidates, s));
            }
            Election e = null;
            if(s.equals("code.MV")){
                e = new MV(
                        candidates,
                        ballots,
                        random.nextInt(candidates.size()),
                        0
                );
            } else {
                fail("test not implemented");
            }
            ReportGenerator rg = new ReportGenerator(e);
            PrintStream originalOut = System.out;
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PrintStream newOut = new PrintStream(baos);
            System.setOut(newOut);
            e.displayResults();
            System.setOut(originalOut);
            String displayString = (baos.toString());
            assertEquals(displayString, rg.format());
        }
    }
}
