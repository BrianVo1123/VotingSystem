import java.util.ArrayList;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/**
 * File Name: code.CSVProcessor.java
 * Description: code.CSVProcessor is a small utility to load election data from a CSV-style file.
 *
 * Expected input format:
 * - The first non-empty line contains candidate metadata in the format
 *   [Name, Party],[Name, Party],... (order determines candidate indices).
 * - Each subsequent non-empty line contains comma-separated ranking values where
 *   column i corresponds to the i-th candidate from the header. Cells contain
 *   integer ranks (1 = top preference) or are left empty.
 *
 * The processor builds two lists:
 * - candidates: parsed code.Candidate objects (order preserved). NOTE: for multiple files the processor
 *    ensures no duplicate candidates and that all files share the same candidate set
 * - ballots: parsed code.Ballot objects where each code.Ballot stores a list of
 *    candidate indices in preference order (0-based)
 * Author: Andrei Halzanov
 */
public class CSVProcessor {
    /** Parsed ballots (each ballot contains candidate indices in preference order). */
    protected ArrayList<Ballot> ballots;
    /** Parsed candidate list, order corresponds to CSV header columns. */
    protected ArrayList<Candidate> candidates;
    /** List of file paths to process. */
    protected ArrayList<String> fileNames;
    /** String storing the type of election (PV, code.STV, or code.MV) */
    protected String electionType;
    /** Number of seats to fill in the election */
    protected int numSeats;

    /**
     * Create a new code.CSVProcessor. Lists are initialized empty.
     */
    public CSVProcessor() {
        this.ballots = new ArrayList<>();
        this.candidates = new ArrayList<>();
        this.fileNames = new ArrayList<>();
    }

    /**
     * Get the list of parsed ballots.
     * @return modifiable list of code.Ballot objects parsed so far
     */
    public ArrayList<Ballot> getBallotList() {
        return ballots;
    }

    /**
     * Get the list of parsed candidates.
     * @return modifiable list of code.Candidate objects parsed so far
     */
    public ArrayList<Candidate> getCandidates() {
        return candidates;
    }

    /**
     * Clear the internal list of files (also clears candidates and ballots).
     */
    public void clearFiles() {
        fileNames.clear();
        candidates.clear();
        ballots.clear();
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
        for (int i = 0; i  < fileNames.size(); i++) {
            readCSV(fileNames.get(i), i);
        }
    }
    /**
     * Get Number of Files that have been used
     */
    public int getNumFiles() {
        return fileNames.size();
    }

    /**
     * Get code.Election Type
     */
    public String getElectionType() {
        return electionType;
    }

    /**
     * Get Number of Seats
     */
    public int getNumSeats() {
        return numSeats;
    }

    /**
     * Read a single CSV file and populate `candidates` and `ballots`. 
     * For the first two header lines in the CSV: the first line should contain
     * the election method being used for the file, and the second line should
     * contain the number of seats. Else, it would be invalid or missing.
     * This method appends to the existing lists (it does not clear them).
     *
     * @param fileName path to the CSV file
     * @param fileNum the file number for identifying this CSV
     */
    public void readCSV(String fileName, int fileNum) {
    try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
        String line;
        // read election type (first non-empty line)
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (!line.isEmpty()) {
                electionType = line;
                break;
            }
        }

        if (electionType == null ||
            !(electionType.equals("PV") ||
              electionType.equals("code.STV") ||
              electionType.equals("code.MV"))) {
            throw new IllegalArgumentException(
                "Invalid or missing election type in file: " + fileName
            );
        }
        // read number of seats (second non-empty line)
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (!line.isEmpty()) {
                numSeats = Integer.parseInt(line);
                break;
            }
        }
        // read candidate header line (third non-empty line)
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (!line.isEmpty()) {
                parseCandidatesLine(line);
                break;
            }
        }
        // read ballot lines (rest of file)
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) continue;

            if (electionType.equals("code.MV")) {
                parseMunicipalBallotLine(line);
            } else {
                parseBallotLine(line);
            }
        }

    } catch (IOException e) {
        System.err.println("Error reading CSV file '" + fileName + "': " + e.getMessage());
    }
}


    /**
     * Find a candidate by name and party in the existing list.
     * @return index of matching candidate, or -1 if not found
     */
    private int findCandidate(String name, String party) {
        for (int i = 0; i < candidates.size(); i++) {
            Candidate c = candidates.get(i);
            if (c.getName().equals(name) && c.getParty().equals(party)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Process the line in the CSV file that contains candidate metadata.
     */
    private void parseCandidatesLine(String line) {
        line = line.trim();
        String[] parts = line.split("\\],\\[");

        // Track which candidates we've seen in this file
        boolean[] seen = new boolean[candidates.size()];
        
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
            
            int existingIdx = findCandidate(name, party);
            if (existingIdx >= 0) {
                // Mark this candidate as seen in current file
                seen[existingIdx] = true;
            } else {
                candidates.add(new Candidate(i, party, name));
            }
        }
        
        // Verify all existing candidates were seen (if any exist)
        // This ensures we don't mix different candidate sets
        if (!candidates.isEmpty()) {
            for (int i = 0; i < seen.length; i++) {
                if (!seen[i]) {
                    throw new IllegalStateException(
                        "Missing candidate in new file: " + 
                        candidates.get(i).getName() + " (" + 
                        candidates.get(i).getParty() + ")"
                    );
                }
            }
        }
    }

    /**
     * Process a ballot line from the CSV file and add a code.Ballot object. This function works
     * only for code.STV and PV elections.
     */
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

    /**
     * Processes ballot lines for code.MV elections.
     */
    private void parseMunicipalBallotLine(String line) {
        String[] cells = line.split(",", -1);
        ArrayList<Integer> approved = new ArrayList<>();

        for (int i = 0; i < candidates.size() && i < cells.length; i++) {
            if (!cells[i].trim().isEmpty()) {
                approved.add(i);
            }
        }

        if (!approved.isEmpty()) {
            ballots.add(new Ballot(approved));
        }
    }

}