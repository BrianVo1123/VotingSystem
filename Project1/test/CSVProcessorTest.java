import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

public class CSVProcessorTest {
    
    private CSVProcessor processor;
    private final String STV_FILE = "test/stv_sample.csv";
    private final String PLURALITY_FILE = "test/plurality_sample.csv";
    
    @Before
    public void setUp() {
        processor = new CSVProcessor();
    }
    
    @Test
    public void testSTVParsing() {
        processor.addFile(STV_FILE);
        processor.processFiles();
        
        // Verify candidates
        List<Candidate> candidates = processor.getCandidates();
        assertEquals("Should parse 4 candidates", 4, candidates.size());
        assertEquals("First candidate name", "Shana", candidates.get(0).getName());
        assertEquals("First candidate party", "Green", candidates.get(0).getParty());
        
        // Verify ballots
        List<Ballot> ballots = processor.getBallotList();
        assertEquals("Should parse 4 ballots", 4, ballots.size());
        
        // Check first ballot rankings (should be [0, 2] meaning Shana=1st, Ahmed=2nd)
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
        
        // Verify candidates (same header as STV)
        List<Candidate> candidates = processor.getCandidates();
        assertEquals("Should parse 4 candidates", 4, candidates.size());
        
        // Verify ballots
        List<Ballot> ballots = processor.getBallotList();
        assertEquals("Should parse 4 ballots", 4, ballots.size());
        
        // Each ballot should have exactly one ranking
        for (int i = 0; i < ballots.size(); i++) {
            List<Integer> rankings = ballots.get(i).getRankings();
            assertEquals("Plurality ballot should have one ranking", 1, rankings.size());
            assertEquals("Ballot " + i + " should rank candidate " + i, 
                       i, (int)rankings.get(0));
        }
    }
    
    @Test
    public void testMultipleFiles() {
        processor.clearFiles();
        processor.addFile(STV_FILE);
        processor.addFile(PLURALITY_FILE);
        processor.processFiles();
        
        // Should have candidates from both files
        assertEquals("Should have 4 candidates (same header)", 
                    4, processor.getCandidates().size());
        // Should have ballots from both files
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
}