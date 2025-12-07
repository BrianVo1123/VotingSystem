/**
 * File Name: STV.java
 * Description: This class is responsible for executing the STV algorithm. 
 * Author: Najma Mahamud
 */

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
/**
 *  STV voting system implementation
 */
public class STV extends Election {

    private List<String> distributionReportList = new ArrayList<>();
    private List<Ballot> invalidBallots = new ArrayList<>();

    /**
     * Constructs a new STV election object
     * @param candidates List of candidates
     * @param ballots List of ballots
     * @param numSeats Number of seats available
     * @param shuffleEnabled Indicates if ballot shuffling is enabled or not
     */
    public STV(List<Candidate> candidates, List<Ballot> ballots, int numSeats, boolean shuffleEnabled, int fileNum) {
        super(candidates, ballots, numSeats, shuffleEnabled, "STV", fileNum);
    }

    /**
     * @brief Run the STV election
     */
    @Override
    public void runElection() {
        electedList.clear();
        nonElectedList.clear();

        List<Ballot> checkedBallots = filterBallots();

        if (shuffleEnabled) {
            Collections.shuffle(checkedBallots);
        }

        int droopQuota = calculateDroop(checkedBallots.size(), numSeats);

        List<Candidate> runningCandidates = new ArrayList<>(candidates);
        List<Ballot> currentElectionB = new ArrayList<>(checkedBallots);

        while (electedList.size() < numSeats && !runningCandidates.isEmpty()) {
            for (Candidate c : runningCandidates) {
                c.resetVotes();
            }
            distributeBallots(currentElectionB, runningCandidates);
            reportDistribution(runningCandidates);

            boolean candidateElected = checkQuota(runningCandidates, droopQuota);

            if (!candidateElected) {
                Candidate eliminated = eliminateLowestCandidate(runningCandidates);
                nonElectedList.add(eliminated);
                redistributeBallots(eliminated, runningCandidates);
                runningCandidates.remove(eliminated);
            }

            for (Candidate c : runningCandidates) {
                c.clearBallots();
            }
        }

        nonElectedList.addAll(runningCandidates);
    }

    /**
     * The method calculates the Droop quota for the election.
     * @param checkedBallots The number of valid ballots.
     * @param numSeats The number of election seats available.
     * @return The caluated droop quota for the election.
     */
    public int calculateDroop(int checkedBallots, int numSeats) {
        int droopQ = (checkedBallots / (numSeats + 1)) + 1;
        return droopQ;
    }

    /**
     * This method filters ballots and only includes those who
     * have at least 60% of the candidates ranked. Any invalid ballots
     * are collected into a separate list.
     * @return The list of valid ballots.
     */
    private List<Ballot> filterBallots() {
        List<Ballot> validBallots = new ArrayList<>();
        invalidBallots.clear();
        double ballotRequirements = candidates.size() * 0.6;
        for (Ballot b : ballots) {
            if (b.getRankings().size() >= ballotRequirements) {
                validBallots.add(b);
            } else {
                invalidBallots.add(b);
            }
        }
        return validBallots;
    }

    /**
     * Distributes ballots following preferences to the candidates.
     * @param ballots The list of ballots to be distributed.
     * @param runningCandidates The list of candidates still active in the election.
     */
     private void distributeBallots(List<Ballot> ballots, List<Candidate> runningCandidates) {
        for (Ballot ballot : ballots) {
            List<Integer> rankings = ballot.getRankings();
            int currentP = ballot.getCurrentPreferenceIndex();

            if (currentP == -1) {
                currentP = 0;
                ballot.setCurrentPreferenceIndex(currentP);
            }

            Candidate preferred = null;

            while (currentP < rankings.size()) {
                int candidateIndex = rankings.get(currentP);
                preferred = findCandidateByIndex(candidateIndex, runningCandidates);
                if (preferred != null) {
                    ballot.setCurrentPreferenceIndex(currentP);
                    break;
                } else {
                    currentP++;
                    ballot.setCurrentPreferenceIndex(currentP);
                }
            }

            if (preferred != null) {
                preferred.incrementVoteCount();
                preferred.addBallot(ballot);
            }
        }
    }

    /**
     * Finds the candidate by their index
     * @param candidateIndex The candidate's ID to find
     * @param runningCandidates The list of candidates still active in the election.
     * @return if found returns candidate, else null
     */
    private Candidate findCandidateByIndex(int candidateIndex, List<Candidate> runningCandidates) {
        for (Candidate c : runningCandidates) {
            if (c.getCandidateID() == candidateIndex) {
                return c;
            }
        }
        return null;
    }

    /**
     * Decides which candidate will should be eliminated according to STV and/or tie breaker rules. 
     * @param runningCandidates The list of candidates still active in the election.
     * @return The candidate that should be eliminated
     */
    private Candidate eliminateLowestCandidate(List<Candidate> runningCandidates) {
        List<Candidate> lowestCandidates = new ArrayList<>();
        int minimumVotes = Integer.MAX_VALUE;

        for (Candidate c : runningCandidates) {
            if (c.getVoteCount() < minimumVotes) {
                minimumVotes = c.getVoteCount();
                lowestCandidates.clear();
                lowestCandidates.add(c);
            } else if (c.getVoteCount() == minimumVotes) {
                lowestCandidates.add(c);
            }
        }

        if (lowestCandidates.size() == 1) {
            return lowestCandidates.get(0);
        } else {
            return TieBreaker.stvTieDecider(lowestCandidates);
        }
    }

    /**
     * This method checks which candidates meet the quota to be elected.
     * @param runningCandidates The list of candidates still active in the election.
     * @param droopQuota The required election quota.
     * @return If candidate was elected, True, else False
     */
     private boolean checkQuota(List<Candidate> runningCandidates, int droopQuota) {
        boolean electedCandidate = false;
        int i = 0;
        while (i < runningCandidates.size()) {
            Candidate c = runningCandidates.get(i);
            if (c.getVoteCount() >= droopQuota) {
                electCandidate(c, runningCandidates);
                electedCandidate = true;
                i--;
            }
            i++;
        }
        return electedCandidate;
    }

    /**
     * This method elects a candidate and removes them from the election pool.
     * @param candidate The candidate to be elected.
     * @param runningCandidates The list of candidates still active in the election. 
     */
    private void electCandidate(Candidate candidate, List<Candidate> runningCandidates) {
        electedList.add(candidate);
        runningCandidates.remove(candidate);
    }

    /**
     * This method handles the redistribution of ballots from eliminated candidate to active candidates.
     * @param eliminated The candidate who was eliminated.
     * @param runningCandidates The list of candidates still active in the election. 
     */
    private void redistributeBallots(Candidate eliminated, List<Candidate> runningCandidates) {
        for (Ballot currentB : eliminated.getBallots()) {
            List<Integer> rankings = currentB.getRankings();
            int currentP = currentB.getCurrentPreferenceIndex();

            int nextPreferredIndex = currentP + 1;
            Candidate nextChoiceCandidate = null;
            while (nextPreferredIndex < rankings.size()) {
                int candidateIndex = rankings.get(nextPreferredIndex);
                nextChoiceCandidate = findCandidateByIndex(candidateIndex, runningCandidates);
                if (nextChoiceCandidate != null) {
                    currentB.setCurrentPreferenceIndex(nextPreferredIndex);
                    break;
                }
                nextPreferredIndex++;
            }
            if (nextChoiceCandidate != null) {
                nextChoiceCandidate.incrementVoteCount();
                nextChoiceCandidate.addBallot(currentB);
            }
        }
        eliminated.clearBallots();
    }

    /**
     * Reports the current ballot distribution.
     * @param runningCandidates The list of candidates still active in the election. 
     */
    private void reportDistribution(List<Candidate> runningCandidates) {
        StringBuilder roundInfo = new StringBuilder("Round " + (distributionReportList.size() + 1) + " distribution:\n");
        for (Candidate c : runningCandidates) {
            roundInfo.append(c.getName()).append(": ").append(c.getVoteCount()).append(" votes\n");
        }
        distributionReportList.add(roundInfo.toString());
    }

    /**
     * Gets the list of the distribution of the ballots round by round.
     * @return List of ballot distrubution per each round.
     * 
     */
    public List<String> getDistributionReport() {
        return distributionReportList;
    }
    
    /**
     * Gets the list of the invalid ballots (ballots that
     * don't contain at least 60% of the candidates ranked).
     * @return List of the invalid ballots
     * 
     */

    public List<Ballot> getInvalidBallots() {
        return invalidBallots;
    }
}
