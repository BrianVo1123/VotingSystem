# Project1 Tests

## Structure
- `test/` - Contains test classes and resources
  - `CandidateTest.java` - Unit tests for Candidate class
  - `CSVProcessorTest.java` - Unit tests for CSVProcessor class
  - `stv_sample.csv` - Sample STV election file for testing
  - `plurality_sample.csv` - Sample plurality election file for testing

## Running Tests
1. Make sure JUnit 4 is in your classpath
2. Compile the main classes and tests:
```bash
javac -cp .:junit-4.XX.jar Project1/src/*.java Project1/test/*.java
```
3. Run the tests:
```bash
java -cp .:junit-4.XX.jar org.junit.runner.JUnitCore CandidateTest CSVProcessorTest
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