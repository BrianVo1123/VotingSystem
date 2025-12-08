import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;

public class CSVProcessorTest {
    
    private CSVProcessor processor;
    private final String STV_FILE = "Project2/testing/stv_sample.csv";
    private final String PLURALITY_FILE = "Project2/testing/plurality_sample.csv";
    private final String MV_FILE = "Project2/testing/mv_sample.csv";
    
    @Before
    public void setUp() {
        processor = new CSVProcessor();
    }
    
    @Test
    public void testSTVParsing() {
        processor.addFile(STV_FILE);
        processor.processFiles();
        
        //verify candidates
        List<Candidate> candidates = processor.getCandidates();
        assertEquals("Should parse 4 candidates", 4, candidates.size());
        assertEquals("First candidate name", "Shana", candidates.get(0).getName());
        assertEquals("First candidate party", "Green", candidates.get(0).getParty());
        
        //verify ballots
        List<Ballot> ballots = processor.getBallotList();
        assertEquals("Should parse 4 ballots", 4, ballots.size());
        
        //check first ballot rankings (should be [0, 2])
        List<Integer> firstBallotRanks = ballots.get(0).getRankings();
        assertEquals("First ballot should have 2 rankings", 2, firstBallotRanks.size());
        assertEquals("First ballot first choice", 0, (int)firstBallotRanks.get(0));
        assertEquals("First ballot second choice", 2, (int)firstBallotRanks.get(1));
    }
    
    @Test
    public void testPluralityParsing() {
        processor.clearFiles();
        processor.addFile(PLURALITY_FILE);
        processor.processFiles();
        
        List<Candidate> candidates = processor.getCandidates();
        assertEquals("Should parse 4 candidates", 4, candidates.size());
        
        List<Ballot> ballots = processor.getBallotList();
        assertEquals("Should parse 4 ballots", 4, ballots.size());
        
        //each ballot should have exactly one ranking
        for (int i = 0; i < ballots.size(); i++) {
            List<Integer> rankings = ballots.get(i).getRankings();
            assertEquals("code.Plurality ballot should have one ranking", 1, rankings.size());
            assertEquals("code.Ballot " + i + " should rank candidate " + i,
                       i, (int)rankings.get(0));
        }
    }
    
    @Test
    public void testMultipleFiles() {
        processor.clearFiles();
        processor.addFile(STV_FILE);
        processor.addFile(PLURALITY_FILE);
        processor.processFiles();
        
        //should have candidates from both files
        assertEquals("Should have 4 candidates (same header)", 
                    4, processor.getCandidates().size());
        //should have ballots from both files
        assertEquals("Should have 8 total ballots", 
                    8, processor.getBallotList().size());
    }
    
    @Test
    public void testClearFiles() {
        processor.addFile(STV_FILE);
        processor.clearFiles();
        processor.processFiles();
        
        assertTrue("No candidates after clearing files", 
                  processor.getCandidates().isEmpty());
        assertTrue("No ballots after clearing files", 
                  processor.getBallotList().isEmpty());
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testAddFileStoresFileName() {
        processor.addFile("test1.csv");
        processor.addFile("test2.csv");

        //using reflection to access private fileNames list
        try {
            java.lang.reflect.Field field = CSVProcessor.class.getDeclaredField("fileNames");
            field.setAccessible(true);
            List<String> files = (List<String>) field.get(processor);

            assertEquals("Should have 2 files queued", 2, files.size());
            assertEquals("First file should match", "test1.csv", files.get(0));
            assertEquals("Second file should match", "test2.csv", files.get(1));
        } catch (Exception e) {
            fail("Reflection failed: " + e.getMessage());
        }
    }

    @Test
    public void testMVParsing() {
        processor.clearFiles();
        processor.addFile(MV_FILE);
        processor.processFiles();

        assertEquals("code.Election type should be code.MV", "code.MV", processor.getElectionType());

        assertEquals("code.MV election should have 3 seats", 3, processor.getNumSeats());

        List<Candidate> candidates = processor.getCandidates();
        assertEquals("Should parse 6 candidates", 6, candidates.size());
        assertEquals("First code.MV candidate name", "Shana", candidates.get(0).getName());
        assertEquals("First code.MV candidate party", "Green", candidates.get(0).getParty());

        List<Ballot> ballots = processor.getBallotList();
        assertEquals("Should parse 4 ballots", 4, ballots.size());

        assertEquals(Arrays.asList(0, 1, 2), ballots.get(0).getRankings());

        assertEquals(Arrays.asList(0, 3, 5), ballots.get(1).getRankings());

        assertEquals(Arrays.asList(1, 4), ballots.get(2).getRankings());
        
        assertEquals(Arrays.asList(1, 4), ballots.get(2).getRankings());
    }

    @Test
    public void testHeaderParsing() {
        processor.clearFiles();
        processor.addFile(PLURALITY_FILE); 
        processor.processFiles();

        assertEquals("code.Election type should be PV", "PV", processor.getElectionType());
        assertEquals("code.Plurality election should have 2 seats", 2, processor.getNumSeats());
    }

}
