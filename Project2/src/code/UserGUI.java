//import com.formdev.flatlaf.*;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.*;
import java.awt.event.*;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;


/**
* File Name: code.UserGUI
* Description: This class acts as the facade, gathering user input, passing it between processing classes, and displaying output.
* Author: Adam Holden
*/
public class UserGUI implements ActionListener {
  private final JFrame frame;
  // private final TextField csvInput;
  private final TextField numSeatsInput;
  private final Button toggleShuffleButton;
  private final VarHolder<Boolean> shuffle;
  private final JComboBox<String> typeSelector;
  private final JTextPane output;


  private final JFileChooser exportChooser;
  private VarHolder<Boolean> useFiles = new VarHolder<>(false);
  private final InputToggler useFileToggler = new InputToggler(useFiles);



  private final JMenuBar menuBar;
  private final HelpListener helpListener;
  // private final code.TextListener csvListener;
  private final TextListener seatsListener;
  private final WindowSizer windowSizer;




  private final JButton selectFilesButton;
  private final JLabel selectedFilesLabel;
  private final List<File> selectedFiles = new ArrayList<>();





  /**
   * Checks if input files exist
   * @return boolean, true if all files exist, false otherwise
   */
  private boolean areFilesValid(){
      if(selectedFiles.isEmpty()){
          return false;
      }
      for(File file : selectedFiles){
          if(!file.exists() || !file.isFile()){
              return false;
          }
      }
      return true;
  }




  /**
   * Checks if election type has been selected
   * @return boolean, true if election type has been selected, false otherwise
   */
  private boolean isTypeValid(){
      return !typeSelector.getSelectedItem().equals("Choose...");
  }




  /**
   * Checks if election type has been selected, and sends error to user if not
   * @return boolean, true if election type is valid, false otherwise
   */
  private boolean validateElectionTypeInput(){
      if(isTypeValid()){
          return true;
      } else {
          this.sendError("Select an election type");
          return false;
      }
  }




  /**
   * Checks if input files are valid, sends error to user if not
   * @return boolean, true if input files exist, false otherwise
   */
  private boolean validateInputFiles(){ //should be called at the beginning of csv processing
      if (areFilesValid()){
          return true;
      }
      if (selectedFiles.isEmpty()){
          this.sendError("Input CSV files");
      } else {
          this.sendError("CSV files are invalid / could not be found");
      }
      return false;
  }




  /**
   * Checks if user input for numSeats is a valid integer, sends error to user if not
   * @return boolean, true if valid, false otherwise
   */
  private boolean validateNumSeats(){
      if(this.seatsListener.getIsEmpty()){
          this.sendError("Input a Number of Seats");
          return false;
      }
      try {
          int val = Integer.parseInt(this.numSeatsInput.getText());
          if(val <= 0){
              this.sendError("Number of Seats must be greater than 0");
              return false;
          }
      } catch (NumberFormatException e) {
          this.sendError("Invalid Number of Seats - Not a Number");
          return false;
      }
      return true;
  }




  /**
   * Checks if all inputs are valid & sends proper errors if not
   * @return boolean, true if all inputs are valid, false otherwise
   */
  private boolean validateInputs(){ //this should be called at the beginning of election processing
      if(this.useFiles.getValue()){
          return validateInputFiles();
      }
      boolean res = true;
      res &= validateElectionTypeInput();
      res &= validateInputFiles();
      res &= validateNumSeats();
      return res;
  }




  /**
   * Sends string to output display
   * @param s, String containing output
   */
  public void print(String s){
      int lineCount = (output.getHeight()/16);
      String out = (output.getText()+s);
      int lines = 0;
      for(int i=0; i<out.length(); i++){
          if(out.charAt(i) == '\n'){
              lines++;
          }
      }
      if(lines < lineCount){
          output.setText(out);
          return;
      }
      int idx = 0;
      for(int i=0; i<out.length(); i++){
          if(out.charAt(i) == '\n'){
              lines--;
          }
          if(lines==lineCount){
              idx = i;
              break;
          }
      }
      output.setText(out.substring(idx+1));




  }




  /**
   * Sends string to output display with a newline
   * @param s, String containing output
   */
  public void println(String s){
      this.print(s+'\n');
  }




  /**
   * constructor, handles GUI creation
   */
  public UserGUI(){
//        FlatIntelliJLaf.setup(); //setup look&feel

      shuffle = new VarHolder<>(true);
    
      frame = new JFrame();
      frame.setSize(416, 432); //I think good :)
      frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
      frame.setLayout(null);
      frame.setTitle("4801 - Voting System GUI");

      this.windowSizer = new WindowSizer(this.frame);
      this.frame.addComponentListener(windowSizer);

      Label csvInputLabel = new Label("CSV Input:");
      csvInputLabel.setBounds(5,5,100,10);

      selectFilesButton = new JButton("Select CSV Files");
      selectFilesButton.setBounds(250,25,150,30);
      selectFilesButton.setActionCommand("selectFiles");
      selectFilesButton.addActionListener(this);

      selectedFilesLabel = new JLabel("No files selected");
      selectedFilesLabel.setBounds(5,25,250,30);
      selectedFilesLabel.setBorder(BorderFactory.createEtchedBorder());

      numSeatsInput = new TextField("Number of seats, eg: 4");
      seatsListener = new TextListener(numSeatsInput);
      numSeatsInput.addFocusListener(seatsListener);
      numSeatsInput.setBounds(5, 70, 250, 20);

      toggleShuffleButton = new Button();
      toggleShuffleButton.setLabel("Shuffle");
      stateDisplay<Boolean> buttonDisplay = new stateDisplay<>(toggleShuffleButton, shuffle);
      toggleShuffleButton.setActionCommand("toggleShuffle");
      toggleShuffleButton.addActionListener(this);
      toggleShuffleButton.addActionListener(buttonDisplay);
//        toggleShuffleButton.setBounds(5, 70, 390, 20);
      toggleShuffleButton.setBounds(135, 110, 125, 20);

      Label typeSelectorLabel = new Label("code.Election Type");
      typeSelectorLabel.setBounds(5,95,125,10);
      String[] items = {"Choose...","code.STV", "code.Plurality","code.MV"};
      this.typeSelector = new JComboBox<>(items);
      typeSelector.setBounds(5,110,125,20);

      JToggleButton toggleInputs = new JToggleButton("Use File Info", !useFiles.getValue());
      toggleInputs.addActionListener(useFileToggler);
      toggleInputs.setBounds(260, 70, 140, 20);

      exportChooser = new JFileChooser();
      exportChooser.setFileFilter(new FileNameExtensionFilter("Text File", "txt"));
      Button generateReport = new Button("Generate Report");
      generateReport.setActionCommand("generateReport");
      generateReport.addActionListener(this);
//        generateReport.setBounds(135, 110, 125, 20);
      generateReport.setBounds(265, 350, 125, 20);
      generateReport.setBackground(Color.PINK);

      Button generateWinners = new Button("Calculate Winners");
      generateWinners.setActionCommand("calculateWinners");
      generateWinners.addActionListener(this);
      generateWinners.setBounds(265, 110, 125, 20);
      generateWinners.setBackground(Color.pink);

      this.menuBar = new JMenuBar();
      JMenu help = new JMenu("Help");
      JMenuItem guide = new JMenuItem("Guide");
      guide.setActionCommand("help");
      guide.addActionListener(this);
      help.add(guide);
      menuBar.add(help);
      frame.setJMenuBar(menuBar);

      output = new JTextPane();
      output.setText("Hello!\n\n");
      output.setEditable(false);
//        b.add(outputPane);
      output.setBounds(5,135, 395,210);
      output.setBackground(Color.lightGray);

      frame.add(output);
      frame.add(csvInputLabel);
      frame.add(selectFilesButton);
      frame.add(selectedFilesLabel);
      frame.add(toggleShuffleButton);
      frame.add(typeSelectorLabel);
      frame.add(typeSelector);
      frame.add(generateReport);
      frame.add(numSeatsInput);
      frame.add(generateWinners);
      frame.add(toggleInputs);
//        frame.add(b);
      this.helpListener = new HelpListener();

      this.windowSizer.addComponent(csvInputLabel);
      // this.windowSizer.addComponent(csvInput);
      this.windowSizer.addComponent(selectedFilesLabel);
      this.windowSizer.addComponent(selectFilesButton);
      this.windowSizer.addComponent(typeSelectorLabel);
      this.windowSizer.addComponent(typeSelector);
      this.windowSizer.addComponent(numSeatsInput);
      this.windowSizer.addComponent(generateReport);
      this.windowSizer.addComponent(generateWinners);
      this.windowSizer.addComponent(output);
      this.windowSizer.addComponent(toggleShuffleButton);
      this.windowSizer.addComponent(toggleInputs);

      this.useFileToggler.addComponent(numSeatsInput);
      this.useFileToggler.addComponent(typeSelector);
      this.useFileToggler.addComponent(toggleShuffleButton);
      this.useFileToggler.addComponent(typeSelectorLabel);
      this.useFileToggler.toggle();

      frame.setVisible(true);
  }




  /**
   * Main function to called User GUI
   * @param args
   */
  public static void main(String[] args){
      UserGUI gui = new UserGUI();
  }


    /**
     * Handles GUI interactions, Called when an action is performed (button pressed, etc.)
     * @param e the event to be processed
     */
  @Override
  public void actionPerformed(ActionEvent e) {
//        this.println(e.getActionCommand());
      if(e.getActionCommand().equals("toggleShuffle")){
          this.shuffle.setValue(!shuffle.getValue());
      } else if (e.getActionCommand().equals("generateReport")) {
          Election election = CalculateWinnerCalled();
          if(election==null){
              return;
          }
          exportChooser.setDialogTitle("Save Exported Data");
          exportChooser.setSelectedFile(new File(
                  election.getElectionType() + "Election" +
                          java.time.ZonedDateTime.now().getDayOfMonth() + "-" +
                          java.time.ZonedDateTime.now().getMonthValue() + "-" +
                          java.time.ZonedDateTime.now().getYear() + ".txt"
          )); //set default name
          exportChooser.setCurrentDirectory(new File("./"));
          int userSelection = exportChooser.showSaveDialog(null);
          if (userSelection == 1) {
              return;
          }
          if (!exportChooser.getSelectedFile().getAbsolutePath().endsWith(".txt")) {
              exportCalled(exportChooser.getSelectedFile().getAbsolutePath() + ".txt", election);
          } else {
              exportCalled(exportChooser.getSelectedFile().getAbsolutePath() , election);
          }
      } else if (e.getActionCommand().equals("calculateWinners")) {
              CalculateWinnerCalled();
      } else if (e.getActionCommand().equals("selectFiles")){
              selectFiles();
      }else if (e.getActionCommand().equals("help")) {
              if(!this.helpListener.getIsHelpOpen()) {
                  helpWindow help = new helpWindow(this);
                  help.addWindowListener(this.helpListener);
                  help.addLine("Welcome to our 4801 voting system!\n");
                  help.addLine("------Required Inputs:-----\n");
                  help.addLine("To use the program, first input values...");
                  help.addString("You must input at least one valid CSV file into the first box");
                  help.addString(". You should write the filename, with or without .csv at the end");
                  help.addString(". Only .csv files are supported, and they must be in the same directory as the program");
                  help.addLine(". If you want to add multiple, separate file names by commas");
                  help.addLine("(eg: 'file1,file2,file3')\n");
                  help.addString("You must also provide an input for number of seats");
                  help.addLine(", This must be an integer greater than zero");
                  help.addLine("(eg: '4')\n");
                  help.addString("Additionally, you must provide an election type via the dropdown menu");
                  help.addLine(", This will be either STV or Plurality\n\n");
                  help.addLine("------Options:-----\n");
                  help.addString("Press the 'toggle shuffle' button to toggle shuffle");
                  help.addString(". By default shuffle is on/true, and pressing the button will switch between on & off,");
                  help.addLine(" this will be displayed by the label on the button\n\n");
                  help.addLine("-- STV vs Plurality --\n");
                  help.addLine("STV and Plurality are the two election types our system supports\n");
                  help.addString("Plurality is very simple, for n seats the n candidates with the most votes wins");
                  help.addLine(", in Plurality, each voter only gets to vote for one candidate\n");
                  help.addString("STV is ranked choice voting, where each voter gets to rank candidates by their preference");
                  help.addString(". In STV, we calculate a 'droop quota' where if a candidate has that many votes they win a seat");
                  help.addString(", if no candidate hits the droop quota, the candidate with the least votes is eliminated,");
                  help.addString(", and the votes they had go to the next highest ranked candidate on the corresponding ballot");
                  help.addLine("and this continues until all seats have been filled\n\n");
                  help.addLine("-- Generating Output --\n");
                  help.addString("Once the correct inputs have been provided, you can use the 'calculate winners' button, ");
                  help.addLine("this will calculate the winners and display the results on the output window\n");
                  help.addString("Additionally, you can generate a report by clicking the 'generate report' button");
                  help.addString(", this will open a file selection window, that allows you to choose where you want the report to be written");
                  help.addLine("The report will be generated once a valid output location is selected");
                  help.build();
              } else {
                  this.println("\nHelp window already open!");
              }
      }
  }


  /**
   * Selecting Files using JFileChooser
   */
  private void selectFiles(){
      JFileChooser fileChooser = new JFileChooser();
      fileChooser.setDialogTitle("Select CSV files");
      fileChooser.setMultiSelectionEnabled(true);
      fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files","csv"));
      fileChooser.setCurrentDirectory(new File("./"));




      int result = fileChooser.showOpenDialog(frame);
      if(result == JFileChooser.APPROVE_OPTION){
          selectedFiles.clear();
          selectedFiles.addAll(Arrays.asList(fileChooser.getSelectedFiles()));
          updateSelectedFilesLabel();
      }
  }


  /**
   * Update Select Files Label
   */


  private void updateSelectedFilesLabel(){
      if(selectedFiles.isEmpty()){
          selectedFilesLabel.setText("No files has been selected");
      } else {
          String text = selectedFiles.size() + "file(s) selected";
          if (selectedFiles.size() <= 3){
              text = selectedFiles.stream().map(File::getName).collect(Collectors.joining(", "));
          }
          selectedFilesLabel.setText(text);
      }
      selectedFilesLabel.setToolTipText(selectedFiles.stream()
      .map(File::getAbsolutePath)
      .collect(Collectors.joining("\n")));
  }
  /**
   * Sends error message to user via the GUI
   * @param text, String containing error message
   */
  public void sendError(String text){
      JOptionPane.showMessageDialog(null, text);
  }




  /**
   * @param path, contains absolute path that user has selected for output,
   *              will end with .txt, enforced by GUI
   */
  private void exportCalled(String path, Election election){
      if(election == null){
          return;
      }
      ReportGenerator rg = new ReportGenerator(election);
      this.println("Sending report to: " + Path.of(path).toAbsolutePath().toString());
      if(!rg.sendReport(path)){
          sendError("Failed to send report");
      } else {
          this.println("Successfully sent report!");
      }
      if(election.electionType.equals("STV")){
          String ballotPath = path.substring(0,Math.max(path.lastIndexOf("\\"), path.lastIndexOf("/"))+1);
          ballotPath += "STVBallotErrors" +
                  java.time.ZonedDateTime.now().getDayOfMonth() + "-" +
                  java.time.ZonedDateTime.now().getMonthValue() + "-" +
                  java.time.ZonedDateTime.now().getYear() + ".txt";
          this.println("Sending Ballot Errors to: " + Path.of(ballotPath).toAbsolutePath().toString());
          rg.sendBallotReport(ballotPath);
      }
  }
  private Election CalculateWinnerCalled(){
      if(!this.validateInputs()){
          return null;
      }
      try {
          CSVProcessor processor = getCSVProcessor();
          Election election = getElection(processor);
          PrintStream originalOut = System.out;
          ByteArrayOutputStream baos = new ByteArrayOutputStream();
          PrintStream newOut = new PrintStream(baos);
          System.setOut(newOut);
          election.displayResults();
          System.setOut(originalOut);
          this.println("-----------------");
          this.println(baos.toString());
          return election;
      } catch (Exception e){
          this.sendError(e.toString());
          return null;
      }
  }




  private Election getElection(CSVProcessor processor) {
      List<Candidate> candidates = processor.getCandidates();
      List<Ballot> ballots = processor.getBallotList();
      int numSeats = this.useFiles.getValue() ? processor.getNumSeats() : Integer.parseInt(this.numSeatsInput.getText());
      Election election;
      String electionType = this.useFiles.getValue() ? processor.getElectionType() : this.typeSelector.getSelectedItem().toString();
      if(electionType.equals("STV")){
          election = new STV(
                  candidates,
                  ballots,
                  numSeats,
                  shuffle.getValue(),
                  processor.getNumFiles()
          );
      } else if(electionType.equals("MV")) {
          election = new MV(
                  candidates,
                  ballots,
                  numSeats,
                  processor.getNumFiles()
          );
      } else {
          election = new Plurality(candidates, ballots, numSeats, processor.getNumFiles());
      }
      election.runElection();
      return election;
  }


  /**
   * Handles processing of csv files, stores data for other functions,
   *          called by CalculateWinnerCalled() or exportCalled()
   */
  private CSVProcessor getCSVProcessor(){
      this.validateInputFiles();
      CSVProcessor processor = new CSVProcessor();
      for (File file : this.selectedFiles){
          processor.addFile(file.getAbsolutePath());
      }
      processor.processFiles();
      return processor;
  }
}

/**
 * Subclass, listens to help window so program can avoid opening multiple instances
 */
class HelpListener implements  WindowListener {
  private boolean currentlyOpen = false;
  @Override
  public void windowOpened(WindowEvent e) {
      this.currentlyOpen = true;
  }
  @Override
  public void windowClosing(WindowEvent e) {
      System.out.println("window closed");
      this.currentlyOpen = false;
      e.getWindow().removeWindowListener(this);
  }
  @Override
  public void windowClosed(WindowEvent e) {}
  @Override
  public void windowIconified(WindowEvent e) {}
  @Override
  public void windowDeiconified(WindowEvent e) {}
  @Override
  public void windowActivated(WindowEvent e) {}
  @Override
  public void windowDeactivated(WindowEvent e) {}
  public boolean getIsHelpOpen(){
      return currentlyOpen;
  }
}


/**
 * Subclass to handle default text display in text entry boxes
 */
class TextListener implements FocusListener {
  private boolean isEmpty;
  private final String defaultText;
  private final TextField field;




  public TextListener(TextField field){
      this.field = field;
      this.defaultText = field.getText();
      this.isEmpty = true;
  }
  @Override
  public void focusGained(FocusEvent e) {
      if(isEmpty){
          field.setText("");
      }
  }




  @Override
  public void focusLost(FocusEvent e) {
      if(field.getText().isEmpty()){
          isEmpty = true;
          field.setText(defaultText);
      } else {
          isEmpty = false;
      }
  }
  public boolean getIsEmpty(){
      return isEmpty;
  }
}


/**
 * Subclass to handle updating gui elements when state changes
 * @param <T> type of data stored as state
 */
class stateDisplay<T> implements ActionListener {
  private final Button button;
  private final String defaultText;
  private final VarHolder<T> state;




  public stateDisplay(Button b, VarHolder<T> state){
      button = b;
      defaultText = b.getLabel();
      this.state = state;
  }
  @Override
  public void actionPerformed(ActionEvent e) {
      button.setLabel(defaultText + " : " + state.toString());
  }
}

/**
 * Holds a variable, used to pass references to primitives between classes
 * @param <T> variable to hold
 */
class VarHolder<T> {
  private T value;
  public VarHolder(T val){
      value = val;
  }
  public T getValue() {
      return value;
  }
  public void setValue(T val) {
      this.value = val;
  }
  @Override
  public String toString() {
      return value.toString();
  }
}




class helpWindow extends JFrame implements ActionListener {
  private final UserGUI parent;
  private final StyledDocument doc;
  private final StringBuilder storage;
  public helpWindow(UserGUI parent){
      this.storage = new StringBuilder();
      this.parent = parent;
      this.setVisible(true);
      this.setBounds(0,0,500,500);
      this.setTitle("4801 Voting System - Guide");
      JTextPane area = new JTextPane();
      this.doc = area.getStyledDocument();
          area.setBounds(0,0,500,5000);
      area.setEditable(false);
      SimpleAttributeSet center = new SimpleAttributeSet();
      StyleConstants.setAlignment(center, StyleConstants.ALIGN_CENTER);
      doc.setParagraphAttributes(0, doc.getLength(), center, false);
      area.setBackground(Color.lightGray);
//        area.setSelectionStart(0);
//        area.setSelectionEnd(area.getText().length());
      area.setFocusable(false);
      JScrollPane pane = new JScrollPane(area);
      SwingUtilities.invokeLater(() -> {
          // Set vertical scroll position to the top (value 0)
          pane.getVerticalScrollBar().setValue(0);
      });
//        pane.getVerticalScrollBar().set;
      pane.setBounds(0,0,500,500);




      this.add(pane);
  }




  public void build(){
      try {
          this.doc.insertString(0, storage.toString(), null);
          storage.setLength(0);
      } catch (Exception e){
          this.parent.sendError("womp womp");
      }
  }




  public void addString(String s){
      this.storage.append(s);
  }




  public void addLine(String s){
      this.addString(s + "\n");
  }
  @Override
  public void actionPerformed(ActionEvent e) {




  }
}


/**
 * Subclass to handle window resizing
 */
class WindowSizer extends ComponentAdapter {
  private final List<Component> components;
  private final List<Rectangle> bounds;
  private final Rectangle baseSize;
  public WindowSizer(Component base, List<Component> components){
      this.components = components;
      this.bounds = new LinkedList<>();
      for(Component c : components){
          this.bounds.add(new Rectangle(c.getX(), c.getY(), c.getWidth(), c.getHeight()));
      }
      this.baseSize = base.getBounds();
  }
  public WindowSizer(Component base){
      this.components = new LinkedList<>();
      this.bounds = new LinkedList<>();
      this.baseSize = base.getBounds();
  }
  public void addComponent(Component c){
      this.components.add(c);
      this.bounds.add(new Rectangle(c.getX(), c.getY(), c.getWidth(), c.getHeight()));
  }
  @Override
  public void componentResized(ComponentEvent e) {
      Rectangle newBounds = e.getComponent().getBounds();




      double heightRatio = newBounds.getHeight()/baseSize.getHeight();
      double widthRatio = newBounds.getWidth()/baseSize.getWidth();
      for (int i =0; i<bounds.size(); i++){
          newBounds = (Rectangle) bounds.get(i).clone();
//            newBounds.setSize(new Dimension((int)widthRatio,(int)heightRatio));
          newBounds.setSize(
                  (int) (newBounds.getWidth() * widthRatio),
                  (int) (newBounds.getHeight() * heightRatio)
          );
          newBounds.setLocation(
              (int) (newBounds.getX()*widthRatio),
              (int) (newBounds.getY()*heightRatio)
          );
          components.get(i).setBounds(newBounds);
      }
  }
}

/**
 * Subclass to handle toggling gui elements
 */
class InputToggler implements ActionListener {
    private VarHolder<Boolean> toggled;
    private List<Component> components;
    private List<ToggleData> defaults;
    public InputToggler(VarHolder<Boolean> bool_storage){
        components = new LinkedList<>();
        defaults = new LinkedList<>();
        toggled = bool_storage;
    }
    public void addComponent(Component c){
        components.add(c);
        defaults.add(
                new ToggleData(c.isFocusable(), c.isEnabled(), c.getBackground())
        );
    }
    private void setOff(){
        for (Component c : components){
            c.setFocusable(false);
            c.setEnabled(false);
            c.setBackground(c.getBackground().darker());
        }
    }
    private void restoreDefault(){
        for (int i =0; i< components.size(); i++){
            Component c = components.get(i);
            c.setFocusable(defaults.get(i).focusable);
            c.setEnabled(defaults.get(i).enabled);
            c.setBackground(defaults.get(i).background);
        }
    }
    public void toggle(){
        toggled.setValue(!toggled.getValue());
        if(toggled.getValue()){
            this.setOff();
        } else {
            this.restoreDefault();
        }
    }
    @Override
    public void actionPerformed(ActionEvent e) {
        toggle();
        ((JToggleButton) e.getSource()).setSelected(toggled.getValue());
    }
}

class ToggleData{ //simple data class, to make life easier
    public boolean focusable;
    public boolean enabled;
    public Color background;
    public ToggleData(boolean focusable, boolean enabled, Color background){
        this.focusable = focusable;
        this.enabled = enabled;
        this.background = background;
    }
}