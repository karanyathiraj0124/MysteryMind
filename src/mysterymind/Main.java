package mysterymind;

import java.awt.CardLayout;
import java.util.ArrayList;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import mysterymind.data.CaseRepository;
import mysterymind.logic.InvestigationEngine;
import mysterymind.model.Case;
import mysterymind.model.Suspect;
import mysterymind.ui.AccusationScreen;
import mysterymind.ui.BaseScreen;
import mysterymind.ui.CaseSelection;
import mysterymind.ui.CrimeSceneScreen;
import mysterymind.ui.EvidenceBoardScreen;
import mysterymind.ui.EvidenceScreen;
import mysterymind.ui.ResultScreen;
import mysterymind.ui.SuspectScreen;
import mysterymind.ui.WelcomeScreen;

/**
 * Main application window and navigation controller for MysteryMind.
 * Uses CardLayout to switch cleanly between desktop screens.
 */
public class Main extends JFrame {
    public static final String SCREEN_WELCOME = "WELCOME";
    public static final String SCREEN_CASE_SELECTION = "CASE_SELECTION";
    public static final String SCREEN_CRIME_SCENE = "CRIME_SCENE";
    public static final String SCREEN_EVIDENCE = "EVIDENCE";
    public static final String SCREEN_SUSPECTS = "SUSPECTS";
    public static final String SCREEN_EVIDENCE_BOARD = "EVIDENCE_BOARD";
    public static final String SCREEN_ACCUSATION = "ACCUSATION";
    public static final String SCREEN_RESULT = "RESULT";

    private CardLayout cardLayout;
    private JPanel containerPanel;

    private InvestigationEngine investigationEngine;
    private WelcomeScreen welcomeScreen;
    private CaseSelection caseSelectionScreen;
    private CrimeSceneScreen crimeSceneScreen;
    private EvidenceScreen evidenceScreen;
    private SuspectScreen suspectScreen;
    private EvidenceBoardScreen evidenceBoardScreen;
    private AccusationScreen accusationScreen;
    private ResultScreen resultScreen;

    private ArrayList<Case> cases;
    private Case currentCase;
    private Suspect accusedSuspect;

    public Main() {
        this.cases = CaseRepository.loadAllCases();
        this.investigationEngine = new InvestigationEngine();
        configureWindow();
        initScreens();
        showWelcomeScreen();
    }

    private void configureWindow() {
        setTitle("MysteryMind - Detective Puzzle Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1060, 720);
        setMinimumSize(new java.awt.Dimension(920, 620));
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG_BLACK);
    }

    private void initScreens() {
        cardLayout = new CardLayout();
        containerPanel = new JPanel(cardLayout);
        containerPanel.setBackground(Theme.BG_BLACK);

        welcomeScreen = new WelcomeScreen(this);
        caseSelectionScreen = new CaseSelection(this);
        crimeSceneScreen = new CrimeSceneScreen(this, investigationEngine);
        evidenceScreen = new EvidenceScreen(this);
        suspectScreen = new SuspectScreen(this, investigationEngine);
        evidenceBoardScreen = new EvidenceBoardScreen(this, investigationEngine);
        accusationScreen = new AccusationScreen(this);
        resultScreen = new ResultScreen(this);

        containerPanel.add(welcomeScreen, SCREEN_WELCOME);
        containerPanel.add(caseSelectionScreen, SCREEN_CASE_SELECTION);
        containerPanel.add(crimeSceneScreen, SCREEN_CRIME_SCENE);
        containerPanel.add(evidenceScreen, SCREEN_EVIDENCE);
        containerPanel.add(suspectScreen, SCREEN_SUSPECTS);
        containerPanel.add(evidenceBoardScreen, SCREEN_EVIDENCE_BOARD);
        containerPanel.add(accusationScreen, SCREEN_ACCUSATION);
        containerPanel.add(resultScreen, SCREEN_RESULT);

        setContentPane(containerPanel);
    }

    private void navigateTo(String screenName, BaseScreen screen) {
        if (!SCREEN_CRIME_SCENE.equals(screenName) && crimeSceneScreen != null) {
            crimeSceneScreen.stopSceneAnimation();
        }
        screen.refreshScreen();
        cardLayout.show(containerPanel, screenName);
    }

    public void showWelcomeScreen() {
        navigateTo(SCREEN_WELCOME, welcomeScreen);
    }

    public void showCaseSelection() {
        navigateTo(SCREEN_CASE_SELECTION, caseSelectionScreen);
    }

    public void startCase(Case selectedCase) {
        if (selectedCase == null) {
            return;
        }
        this.currentCase = selectedCase;
        this.accusedSuspect = null;
        this.currentCase.resetInvestigation();
        showCrimeSceneScreen();
    }

    public void showCrimeSceneScreen() {
        navigateTo(SCREEN_CRIME_SCENE, crimeSceneScreen);
    }

    public void showEvidenceScreen() {
        navigateTo(SCREEN_EVIDENCE, evidenceScreen);
    }

    public void showSuspectScreen() {
        navigateTo(SCREEN_SUSPECTS, suspectScreen);
    }

    public void showEvidenceBoardScreen() {
        navigateTo(SCREEN_EVIDENCE_BOARD, evidenceBoardScreen);
    }

    public InvestigationEngine getInvestigationEngine() {
        return investigationEngine;
    }

    public void showAccusationScreen() {
        navigateTo(SCREEN_ACCUSATION, accusationScreen);
    }

    public void submitAccusation(Suspect suspect) {
        this.accusedSuspect = suspect;
        navigateTo(SCREEN_RESULT, resultScreen);
    }

    public ArrayList<Case> getCases() {
        return cases;
    }

    public Case getCurrentCase() {
        return currentCase;
    }

    public Suspect getAccusedSuspect() {
        return accusedSuspect;
    }

    private static void applyDialogTheme() {
        UIManager.put("OptionPane.background", Theme.BG_DARK_BLUE);
        UIManager.put("Panel.background", Theme.BG_DARK_BLUE);
        UIManager.put("OptionPane.messageForeground", Theme.TEXT_PRIMARY);
        UIManager.put("Button.background", Theme.GOLD);
        UIManager.put("Button.foreground", Theme.BG_BLACK);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            applyDialogTheme();
            Main gameWindow = new Main();
            gameWindow.setVisible(true);
        });
    }
}
