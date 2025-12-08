# Project2 Tests

## Structure

- `testing/` - Contains test classes and resources
  - `test.CandidateTest.java` - Unit tests for code.Candidate class
  - `test.CSVProcessorTest.java` - Unit tests for code.CSVProcessor class
  - `stv_sample.csv` - Sample code.STV election file for testing
  - `plurality_sample.csv` - Sample plurality election file for testing
  - `test.BallotTest.java` - Unit tests for code.Ballot class
  - `test.PluralityTest.java` - Unit test for code.Plurality class
  - `test.STVTest.java` - Unit tests for code.STV election class
  - `test.TieBreakerTest.java` - Unit tests for tie-breaker logic in elections
  - `test.ElectionTest.java` - Unit tests for general code.Election class functionality
  - `test.MVTest.java` - Unit tests for the code.MV election class

## Running Tests

1. Make sure JUnit 4 is in your classpath
2. Compile the main classes and tests:

```bash
javac -cp .:junit-4.XX.jar Project2/src/*.java Project2/testing/*.java
```

3. Run the tests:

```bash
java -cp .:junit-4.XX.jar org.junit.runner.JUnitCore test.CandidateTest test.CSVProcessorTest test.BallotTest test.PluralityTest
```

Replace `junit-4.XX.jar` with your actual JUnit JAR file path.

## Test Coverage

### test.CandidateTest

- Basic constructor and getter verification
- Empty party handling
- Party names with spaces

### test.CSVProcessorTest

- code.STV format parsing
- code.Plurality format parsing
- Multiple file processing
- File list clearing

### code.Plurality Test

- Run code.Election Correctly
- Count Votes
- Does not Count Empty code.Ballot
- Test code.Plurality Tie Breaker
- Test code.Plurality Tie Breaker with 2 seats
- Test code.Plurality Tie Breaker Display

### code.Ballot Test

- Reset code.Ballot Counter
- Basic Constructor and Getter
- Basic Set and Get Rankings List
- Basic Test Set and Get Current Preference Index
- Test Next Preference Index
- Test code.Ballot ID Increment and Reset
- Test Display code.Ballot ID

### code.STV Test
- Correct Droop quota calculation
- Running election sets elected and non-elected lists properly
- Validation that all candidates are accounted for after election
- Check candidate election results
- Test handling of ballots with varied ranking inputs

### Tie Breaker Test
- Test plurality tie-breaker with empty input and zero winners
- Test plurality tie-breaker returns correct number of winners in normal case
- Test code.STV tie-breaker handles empty input correctly
- Test code.STV tie-breaker correctly identifies candidate to eliminate based on last ballot received

### test.ElectionTest
- Basic constructor and getter verification
- Running election fills elected and non-elected lists correctly based on seat count
- Basic Test to check elected and non-elected lists post election run

### test.MVTest
- Check that vote counts for all candidates and total votes are accurate
- Verify that the correct number of winners are elected
- Confirm that sorted candidates ordered by decreasing vote count
- Test that empty ballots are handled correctly and ignored during the vote counting process
