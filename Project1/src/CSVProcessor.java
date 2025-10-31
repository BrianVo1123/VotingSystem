import java.util.ArrayList;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * CSVProcessor is a small utility to load election data from a CSV-style file.
 *
 * Expected input format:
 * - The first non-empty line contains candidate metadata in the format
 *   [Name, Party],[Name, Party],... (order determines candidate indices).
 * - Each subsequent non-empty line contains comma-separated ranking values where
 *   column i corresponds to the i-th candidate from the header. Cells contain
 *   integer ranks (1 = top preference) or are left empty.
 *
 * The processor builds two lists:
 * - candidates: parsed Candidate objects (order preserved)
 * - ballots: parsed Ballot objects where each Ballot stores a list of
 *    candidate indices in preference order (0-based)
 */
public class CSVProcessor {
    /** Parsed ballots (each ballot contains candidate indices in preference order). */
    protected ArrayList<Ballot> ballots;
    /** Parsed candidate list, order corresponds to CSV header columns. */
    protected ArrayList<Candidate> candidates;
    /** List of file paths to process. */
    protected ArrayList<String> fileNames;

    /**
     * Create a new CSVProcessor. Lists are initialized empty.
     */
    public CSVProcessor() {
        this.ballots = new ArrayList<>();
        this.candidates = new ArrayList<>();
        this.fileNames = new ArrayList<>();
    }

    /**
     * Get the list of parsed ballots.
     * @return modifiable list of Ballot objects parsed so far
     */
    public ArrayList<Ballot> getBallotList() {
        return ballots;
    }

    /**
     * Get the list of parsed candidates.
     * @return modifiable list of Candidate objects parsed so far
     */
    public ArrayList<Candidate> getCandidates() {
        return candidates;
    }

    /**
     * Clear the internal list of file paths queued for processing.
     */
    public void clearFiles() {
        fileNames.clear();
    }

    /**
     * Queue a CSV file path for processing.
     * @param fileName path to the CSV file to read
     */
    public void addFile(String fileName) {
        fileNames.add(fileName);
    }

    /**
     * Process all queued files by reading each CSV and appending parsed
     * candidates/ballots to the internal lists.
     */
    public void processFiles() {
        for (String fileName : fileNames) {
            readCSV(fileName);
        }
    }

    /**
     * Read a single CSV file and populate `candidates` and `ballots`.
     *
     * This method appends to the existing lists (it does not clear them).
     *
     * @param fileName path to the CSV file
     */
    public void readCSV(String fileName) {
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            // read candidate/header line
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                parseCandidatesLine(line);
                break;
            }

            // read ballot lines
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                parseBallotLine(line);
            }

        } catch (IOException e) {
            System.err.println("Error reading CSV file '" + fileName + "': " + e.getMessage());
        }
    }

    private void parseCandidatesLine(String line) {
        line = line.trim();
        String[] parts = line.split("\\],\\[");
        for (int i = 0; i < parts.length; i++) {
            String part = parts[i].trim();
            // Remove leading '[' from first part and trailing ']' from last part
            if (i == 0 && part.startsWith("[")) part = part.substring(1);
            if (i == parts.length - 1 && part.endsWith("]")) part = part.substring(0, part.length() - 1);
            // Now part should be exactly 'Name, Party' (assuming no extra commas)
            int commaIdx = part.indexOf(',');
            if (commaIdx <= 0) continue; 
            String name = part.substring(0, commaIdx).trim();
            String party = part.substring(commaIdx + 1).trim();
            candidates.add(new Candidate(party, name));
        }
    }

    private void parseBallotLine(String line) {
        String[] cells = line.split(",", -1);
        int nCandidates = candidates.size();
        int[] rankToCandidate = new int[nCandidates + 1];
        for (int i = 0; i <= nCandidates; i++) rankToCandidate[i] = -1;
        int maxRank = 0;

        // Fill mapping. We only iterate up to nCandidates (extra columns ignored).
        for (int i = 0; i < nCandidates && i < cells.length; i++) {
            String cell = cells[i].trim();
            if (cell.isEmpty()) continue;
            int rank = Integer.parseInt(cell);
            if (rank > 0 && rank <= nCandidates) {
                rankToCandidate[rank] = i;
                if (rank > maxRank) maxRank = rank;
            }
        }

        if (maxRank == 0) return; // no ranks on this ballot

        ArrayList<Integer> ordered = new ArrayList<>();
        for (int r = 1; r <= maxRank; r++) {
            int idx = rankToCandidate[r];
            if (idx != -1) ordered.add(idx);
        }

        ballots.add(new Ballot(ordered));
    }
}