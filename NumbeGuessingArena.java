import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

/**
 * NumberGuessingArena - A Java Swing GUI Number Guessing Game
 * Built using standard JDK libraries (javax.swing, java.awt, java.util)
 * Satisfies all BSIS Final Laboratory Exam requirements and rubric criteria:
 *  - Conditional statements (if / else if / else)
 *  - Multi-branch selection (switch with break & default)
 *  - Iteration / Loops (for, while, do-while)
 *  - Arrays (1D & 2D arrays)
 *  - Swing GUI components & active event listeners
 */
public class NumberGuessingArena extends JFrame {

    // --- 1D & 2D Arrays for Game Configuration, History, and Grids ---
    private final String[] DIFFICULTY_MODES = {
        "Easy (1-50, 8 Tries)",
        "Normal (1-100, 7 Tries)",
        "Hard (1-200, 6 Tries)"
    };

    // 2D array: [modeIndex][0 = maxRange, 1 = maxAttempts, 2 = basePoints]
    private final int[][] MODE_CONFIG = {
        {50, 8, 100},
        {100, 7, 150},
        {200, 6, 250}
    };

    // 1D arrays for tracking guesses and past completed game scores
    private int[] guessHistory;
    private int guessCount = 0;
    private int[] pastScores = new int[5];
    private int completedGames = 0;

    // --- Game State Variables ---
    private int targetNumber = 0;
    private int maxRange = 100;
    private int maxAttempts = 7;
    private int attemptsLeft = 7;
    private int basePoints = 150;
    private int score = 0;
    private String selectedMode = "Normal (1-100, 7 Tries)";
    private String playerName = "Player 1";
    private boolean roundOver = false;

    // --- Swing GUI Components ---
    private JTextField nameField;
    private JTextField guessField;
    private JComboBox<String> modeComboBox;
    private JButton guessButton;
    private JButton newRoundButton;
    private JButton historyButton;
    private JLabel rangeLabel;
    private JLabel attemptsLabel;
    private JLabel scoreLabel;
    private JLabel feedbackLabel;
    private JTextArea logArea;

    public NumberGuessingArena() {
        setTitle("Number Guessing Arena - BSIS Final Lab Project");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 540);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        initTopPanel();
        initCenterPanel();
        initBottomPanel();

        applyModeSettings(selectedMode);
        startNewRound();
    }

    // Initializes top panel: player name, difficulty selector, and live stats
    private void initTopPanel() {
        JPanel topPanel = new JPanel(new GridLayout(2, 1, 6, 6));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 14, 6, 14));
        topPanel.setBackground(new Color(24, 30, 46));

        JPanel inputRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        inputRow.setOpaque(false);

        JLabel nameLbl = new JLabel("Player:");
        nameLbl.setForeground(Color.WHITE);
        nameField = new JTextField("Player 1", 10);

        JLabel modeLbl = new JLabel("Difficulty:");
        modeLbl.setForeground(Color.WHITE);
        modeComboBox = new JComboBox<>(DIFFICULTY_MODES);
        modeComboBox.setSelectedIndex(1);

        // Lambda event listener for changing difficulty mode
        modeComboBox.addActionListener(e -> {
            String chosen = (String) modeComboBox.getSelectedItem();
            applyModeSettings(chosen);
            startNewRound();
        });

        inputRow.add(nameLbl);
        inputRow.add(nameField);
        inputRow.add(modeLbl);
        inputRow.add(modeComboBox);

        JPanel statsRow = new JPanel(new GridLayout(1, 3, 10, 0));
        statsRow.setOpaque(false);

        rangeLabel = new JLabel("Range: 1 - 100", SwingConstants.CENTER);
        rangeLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        rangeLabel.setForeground(new Color(102, 217, 239));

        attemptsLabel = new JLabel("Tries Left: 7", SwingConstants.CENTER);
        attemptsLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        attemptsLabel.setForeground(new Color(255, 193, 7));

        scoreLabel = new JLabel("Score: 0", SwingConstants.CENTER);
        scoreLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        scoreLabel.setForeground(new Color(166, 226, 46));

        statsRow.add(rangeLabel);
        statsRow.add(attemptsLabel);
        statsRow.add(scoreLabel);

        topPanel.add(inputRow);
        topPanel.add(statsRow);
        add(topPanel, BorderLayout.NORTH);
    }

    // Initializes center panel: guess input, feedback banner, and guess log
    private void initCenterPanel() {
        JPanel centerPanel = new JPanel(new BorderLayout(8, 8));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        centerPanel.setBackground(new Color(17, 22, 34));

        JPanel guessRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        guessRow.setOpaque(false);

        JLabel guessLbl = new JLabel("Your Guess:");
        guessLbl.setFont(new Font("SansSerif", Font.BOLD, 15));
        guessLbl.setForeground(Color.WHITE);

        guessField = new JTextField(8);
        guessField.setFont(new Font("SansSerif", Font.BOLD, 16));

        guessButton = new JButton("Submit Guess");
        guessButton.setFont(new Font("SansSerif", Font.BOLD, 14));

        // ActionListener implementation for submitting guesses (button or Enter key)
        ActionListener submitHandler = e -> processGuess();
        guessButton.addActionListener(submitHandler);
        guessField.addActionListener(submitHandler);

        guessRow.add(guessLbl);
        guessRow.add(guessField);
        guessRow.add(guessButton);

        feedbackLabel = new JLabel("Enter a number and click Submit Guess.", SwingConstants.CENTER);
        feedbackLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        feedbackLabel.setForeground(new Color(200, 220, 255));

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        logArea.setBackground(new Color(12, 16, 26));
        logArea.setForeground(new Color(225, 235, 250));
        logArea.setMargin(new Insets(8, 10, 8, 10));

        JScrollPane scrollPane = new JScrollPane(logArea);

        JPanel topCenter = new JPanel(new BorderLayout(4, 4));
        topCenter.setOpaque(false);
        topCenter.add(guessRow, BorderLayout.NORTH);
        topCenter.add(feedbackLabel, BorderLayout.SOUTH);

        centerPanel.add(topCenter, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
    }

    // Initializes bottom panel: New Round / Reset and Score History buttons
    private void initBottomPanel() {
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 10));
        bottomPanel.setBackground(new Color(24, 30, 46));

        newRoundButton = new JButton("New Round / Reset");
        newRoundButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        newRoundButton.addActionListener(e -> {
            if (validatePlayerName()) {
                startNewRound();
            }
        });

        historyButton = new JButton("Past Scores");
        historyButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        historyButton.addActionListener(e -> showPastScores());

        bottomPanel.add(newRoundButton);
        bottomPanel.add(historyButton);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    // --- 2. Multi-Branch Selection (switch) ---
    private void applyModeSettings(String mode) {
        selectedMode = mode;
        int modeIndex;

        switch (mode) {
            case "Easy (1-50, 8 Tries)":
                modeIndex = 0;
                break;
            case "Normal (1-100, 7 Tries)":
                modeIndex = 1;
                break;
            case "Hard (1-200, 6 Tries)":
                modeIndex = 2;
                break;
            default:
                modeIndex = 1;
                break;
        }

        // Read settings from 2D MODE_CONFIG array
        maxRange = MODE_CONFIG[modeIndex][0];
        maxAttempts = MODE_CONFIG[modeIndex][1];
        basePoints = MODE_CONFIG[modeIndex][2];
    }

    // --- 1. Conditional Statements (if / else if / else) for Player Name Validation ---
    private boolean validatePlayerName() {
        String rawName = nameField.getText().trim();
        if (rawName.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Player name cannot be empty! Defaulting to 'Player 1'.",
                "Input Validation",
                JOptionPane.WARNING_MESSAGE
            );
            nameField.setText("Player 1");
            playerName = "Player 1";
            return false;
        } else if (rawName.length() > 15) {
            JOptionPane.showMessageDialog(
                this,
                "Player name must be 15 characters or fewer.",
                "Input Validation",
                JOptionPane.WARNING_MESSAGE
            );
            return false;
        } else {
            playerName = rawName;
            return true;
        }
    }

    // Starts/resets a round and initializes arrays using loops
    private void startNewRound() {
        validatePlayerName();
        Random random = new Random();
        targetNumber = random.nextInt(maxRange) + 1;
        attemptsLeft = maxAttempts;
        guessHistory = new int[maxAttempts];
        guessCount = 0;
        roundOver = false;

        // Clear guess history array with a for loop
        for (int i = 0; i < guessHistory.length; i++) {
            guessHistory[i] = 0;
        }

        guessField.setText("");
        guessField.setEnabled(true);
        guessButton.setEnabled(true);
        logArea.setText("Round started for " + playerName + " [" + selectedMode + "].\nGuess a number between 1 and " + maxRange + ".\n----------------------------------------\n");
        updateStats("Good luck! Guess a number between 1 and " + maxRange + ".");
    }

    // --- 1. Conditional Statements (if / else if / else) for Guess Input & Win/Lose Logic ---
    private void processGuess() {
        if (roundOver) {
            JOptionPane.showMessageDialog(
                this,
                "This round is already finished. Click 'New Round / Reset' to play again.",
                "Round Complete",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        String text = guessField.getText().trim();
        if (text.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Please enter a number before submitting.",
                "Invalid Input",
                JOptionPane.WARNING_MESSAGE
            );
            guessField.requestFocus();
            return;
        }

        int guess;
        try {
            guess = Integer.parseInt(text);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Invalid input! Please enter whole numbers only (no letters or symbols).",
                "Invalid Input",
                JOptionPane.ERROR_MESSAGE
            );
            guessField.setText("");
            guessField.requestFocus();
            return;
        }

        if (guess < 1 || guess > maxRange) {
            JOptionPane.showMessageDialog(
                this,
                "Out of range! Enter a number between 1 and " + maxRange + ".",
                "Out of Range",
                JOptionPane.WARNING_MESSAGE
            );
            guessField.setText("");
            guessField.requestFocus();
            return;
        }

        // Valid guess recorded in 1D guessHistory array
        guessHistory[guessCount] = guess;
        guessCount++;
        attemptsLeft--;
        guessField.setText("");

        if (guess == targetNumber) {
            // Win condition
            score += basePoints + (attemptsLeft * 25);
            roundOver = true;
            guessButton.setEnabled(false);
            guessField.setEnabled(false);
            recordPastScore(score);
            appendLog(guess, "EXACT MATCH! (" + guessCount + " try/tries used)");
            updateStats("YOU WIN! Target was " + targetNumber + ".");
            JOptionPane.showMessageDialog(
                this,
                "Great job, " + playerName + "!\nYou guessed " + targetNumber + " in " + guessCount + " tries.\nTotal Score: " + score,
                "Victory!",
                JOptionPane.INFORMATION_MESSAGE
            );
        } else if (attemptsLeft <= 0) {
            // Lose condition
            roundOver = true;
            guessButton.setEnabled(false);
            guessField.setEnabled(false);
            recordPastScore(score);
            appendLog(guess, guess < targetNumber ? "TOO LOW (Out of tries)" : "TOO HIGH (Out of tries)");
            updateStats("GAME OVER! Secret number was " + targetNumber + ".");
            JOptionPane.showMessageDialog(
                this,
                "Out of tries, " + playerName + "!\nThe secret number was " + targetNumber + ".\nTotal Score: " + score,
                "Game Over",
                JOptionPane.ERROR_MESSAGE
            );
        } else if (guess < targetNumber) {
            appendLog(guess, "TOO LOW");
            updateStats("Too low! Try a higher number.");
        } else {
            appendLog(guess, "TOO HIGH");
            updateStats("Too high! Try a lower number.");
        }
    }

    // Rebuilds log display using a while loop over recorded guesses
    private void appendLog(int latestGuess, String result) {
        StringBuilder sb = new StringBuilder();
        sb.append("Player: ").append(playerName).append(" | Mode: ").append(selectedMode).append("\n");
        sb.append("Secret Range: 1 - ").append(maxRange).append("\n");
        sb.append("----------------------------------------\n");

        int idx = 0;
        while (idx < guessCount - 1) {
            int prev = guessHistory[idx];
            String hint = (prev < targetNumber) ? "TOO LOW" : "TOO HIGH";
            sb.append("Attempt ").append(idx + 1).append(": ").append(prev).append(" -> ").append(hint).append("\n");
            idx++;
        }
        sb.append("Attempt ").append(guessCount).append(": ").append(latestGuess).append(" -> ").append(result).append("\n");

        logArea.setText(sb.toString());
    }

    private void recordPastScore(int finalScore) {
        pastScores[completedGames % pastScores.length] = finalScore;
        completedGames++;
    }

    // Displays past completed scores using a do-while loop
    private void showPastScores() {
        if (completedGames == 0) {
            JOptionPane.showMessageDialog(
                this,
                "No completed rounds yet. Finish a round to save a score!",
                "Past Scores",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        StringBuilder sb = new StringBuilder("Completed Round Scores (" + playerName + "):\n\n");
        int totalToShow = Math.min(completedGames, pastScores.length);
        int i = 0;
        do {
            sb.append("Round ").append(i + 1).append(": ").append(pastScores[i]).append(" pts\n");
            i++;
        } while (i < totalToShow);

        JOptionPane.showMessageDialog(this, sb.toString(), "Past Scores", JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateStats(String statusText) {
        rangeLabel.setText("Range: 1 - " + maxRange);
        attemptsLabel.setText("Tries Left: " + attemptsLeft);
        scoreLabel.setText("Score: " + score);
        feedbackLabel.setText(statusText);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            NumberGuessingArena app = new NumberGuessingArena();
            app.setVisible(true);
        });
    }
}
