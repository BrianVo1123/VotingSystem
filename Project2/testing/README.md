# Project2 Tests

## Structure

- `testing/` - Contains test classes and resources
  - `CandidateTest.java` - Unit tests for Candidate class
  - `CSVProcessorTest.java` - Unit tests for CSVProcessor class
  - `stv_sample.csv` - Sample STV election file for testing
  - `plurality_sample.csv` - Sample plurality election file for testing
  - `BallotTest.java` - Unit tests for Ballot class
  - `PluralityTest.java` - Unit test for Plurality class
  - `STVTest.java` - Unit tests for STV election class
  - `TieBreakerTest.java` - Unit tests for tie-breaker logic in elections
  - `ElectionTest.java` - Unit tests for general Election class functionality
  - `MVTest.java` - Unit tests for the MV election class

## Running Tests

1. Make sure JUnit 4 is in your classpath
2. Compile the main classes and tests:

```bash
javac -cp .:junit-4.XX.jar Project1/src/*.java Project1/testing/*.java
```

3. Run the tests:

```bash
java -cp .:junit-4.XX.jar org.junit.runner.JUnitCore CandidateTest CSVProcessorTest BallotTest PluralityTest
```

Replace `junit-4.XX.jar` with your actual JUnit JAR file path.

## Test Coverage

### CandidateTest

- Basic constructor and getter verification
- Empty party handling
- Party names with spaces

### CSVProcessorTest

- STV format parsing
- Plurality format parsing
- Multiple file processing
- File list clearing

### Plurality Test

- Run Election Correctly
- Count Votes
- Does not Count Empty Ballot
- Test Plurality Tie Breaker
- Test Plurality Tie Breaker with 2 seats
- Test Plurality Tie Breaker Display

### Ballot Test

- Reset Ballot Counter
- Basic Constructor and Getter
- Basic Set and Get Rankings List
- Basic Test Set and Get Current Preference Index
- Test Next Preference Index
- Test Ballot ID Increment and Reset
- Test Display Ballot ID

### STV Test
- Correct Droop quota calculation
- Running election sets elected and non-elected lists properly
- Validation that all candidates are accounted for after election
- Check candidate election results
- Test handling of ballots with varied ranking inputs

### Tie Breaker Test
- Test plurality tie-breaker with empty input and zero winners
- Test plurality tie-breaker returns correct number of winners in normal case
- Test STV tie-breaker handles empty input correctly
- Test STV tie-breaker correctly identifies candidate to eliminate based on last ballot received

### ElectionTest
- Basic constructor and getter verification
- Running election fills elected and non-elected lists correctly based on seat count
- Basic Test to check elected and non-elected lists post election run

### MVTest
- Check that vote counts for all candidates and total votes are accurate
- Verify that the correct number of winners are elected
- Confirm that sorted candidates ordered by decreasing vote count
- Test that empty ballots are handled correctly and ignored during the vote counting process
