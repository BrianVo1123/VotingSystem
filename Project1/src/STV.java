import java.util.List;

/**
 * File Name: STV.java
 * Description: This class is responsible for executing the STV algorithm. 
 * Author: Najma Mahamud
 */

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
/**
 *  STV voting system implementation
 */
public class STV extends Election {

    /**
     * @brief Constructs a new STV election object
     * @param candidates List of candidates
     * @param ballots List of ballots
     * @param numSeats Number of seats available
     * @param shuffleEnabled Indicates if ballot shuffling is enabled or not
     */
    public STV(List<Candidate> candidates, List<Ballot> ballots, int numSeats, boolean shuffleEnabled) {
        super(candidates, ballots, numSeats, shuffleEnabled, "STV");
    }

   @Override
    public void runElection() {
        electedList.clear();
        nonElectedList.clear();

        List<Ballot> checkedBallots = new ArrayList<>();
        double requiredRanking = candidates.size() * 0.6;
        for (Ballot b : ballots) {
            if (b.getRankings().size() >= requiredRanking) {
            checkedBallots.add(b);
        }
    }

        if (shuffleEnabled) {
            Collections.shuffle(checkedBallots);
        }

        int droopQuota = calculateDroop(checkedBallots.size(), numSeats);

        List<Candidate> runningCandidates = new ArrayList<>(candidates);
        List<Ballot> currentElectionB = new ArrayList<>(ballots);

        while (electedList.size() < numSeats && !runningCandidates.isEmpty()) {
            resetVoteCounts(runningCandidates);
            distributeBallots(currentElectionB, runningCandidates);

            boolean candidateElected = false;
            int i = 0;
            while (i < runningCandidates.size()) {
                Candidate c = runningCandidates.get(i);
                if (c.getVoteCount() >= droopQuota) {
                    electCandidate(c, runningCandidates);
                    candidateElected = true;
                    i--;
                }
                i++;
            }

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

    public int calculateDroop(int checkedBallots, int numSeats) {
        int droopQ = (ballots.size() / (numSeats + 1)) + 1;
        return droopQ;
    }

    private void resetVoteCounts(List<Candidate> candidates) {
        for (Candidate c : candidates) {
            c.resetVotes();
        }
    }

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

    private Candidate findCandidateByIndex(int candidateIndex, List<Candidate> runningCandidates) {
        for (Candidate c : runningCandidates) {
            if (c.getCandidateID() == candidateIndex) {
                return c;
            }
        }
        return null;
    }

    private Candidate eliminateLowestCandidate(List<Candidate> candidates) {
        List<Candidate> lowestCandidates = new ArrayList<>();
        int minVotes = Integer.MAX_VALUE;

        for (Candidate c : candidates) {
            if (c.getVoteCount() < minVotes) {
                minVotes = c.getVoteCount();
                lowestCandidates.clear();
                lowestCandidates.add(c);
            } else if (c.getVoteCount() == minVotes) {
                lowestCandidates.add(c);
            }
        }

        if (lowestCandidates.size() == 1) {
            return lowestCandidates.get(0);
        } else {
            return TieBreaker.stvTieDecider(lowestCandidates);
        }
    }

    private void electCandidate(Candidate candidate, List<Candidate> runningCandidates) {
        electedList.add(candidate);
        runningCandidates.remove(candidate);
    }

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
}
