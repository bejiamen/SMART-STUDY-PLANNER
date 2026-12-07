package tn.isgt.studyplanner.app;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JTabbedPane;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import tn.isgt.studyplanner.model.Availability;
import tn.isgt.studyplanner.model.DifficultyLevel;
import tn.isgt.studyplanner.model.Exam;
import tn.isgt.studyplanner.model.StudySession;
import tn.isgt.studyplanner.model.Subject;
import tn.isgt.studyplanner.model.Task;
import tn.isgt.studyplanner.model.TaskStatus;
import tn.isgt.studyplanner.model.TaskType;
import tn.isgt.studyplanner.service.DataManager;
import tn.isgt.studyplanner.service.ProgressTracker;
import tn.isgt.studyplanner.service.StudyPlanner;

/** Interface graphique Swing du Smart Study Planner. */
public class MainGui extends JFrame {

    private final Color navy = new Color(15, 23, 42);
    private final Color navyLight = new Color(30, 41, 59);
    private final Color champagne = new Color(197, 160, 89);
    private final Color ruby = new Color(185, 28, 28);
    private final Color alabaster = new Color(248, 250, 252);
    private final Color silver = new Color(226, 232, 240);
    private final Color anthracite = new Color(30, 41, 59);
    private final Color slate = new Color(100, 116, 139);
    private final Color emerald = new Color(5, 150, 105);
    private final Font normalFont = new Font("Segoe UI", Font.PLAIN, 13);
    private final Font mediumFont = new Font("Segoe UI", Font.PLAIN, 15);
    private final Font titleFont = new Font("Segoe UI", Font.BOLD, 20);
    private final Border cardBorder = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(silver, 1),
            BorderFactory.createEmptyBorder(16, 18, 16, 18));

    private final DataManager dataManager = new DataManager();
    private final StudyPlanner studyPlanner = new StudyPlanner();
    private final ProgressTracker progressTracker = new ProgressTracker();
    private final List<Availability> availabilities = new ArrayList<Availability>();
    private final List<StudySession> planning = new ArrayList<StudySession>();
    private final File dataFile = new File("data/initial_data.txt");

    private final DefaultTableModel subjectModel = createModel(
            "Nom", "Coefficient", "Difficulté");
    private final DefaultTableModel examModel = createModel(
            "ID", "Matière", "Date", "Heure", "Jours restants");
    private final DefaultTableModel taskModel = createModel(
            "ID", "Titre", "Description", "Matière", "Type",
            "Date limite", "Durée", "Priorité", "Statut");
    private final DefaultTableModel availabilityModel = createModel(
            "Date", "Heures max", "Heures restantes");
    private final DefaultTableModel planningModel = createModel(
            "Date", "Tâche", "Matière", "Durée");
    private final DefaultTableModel subjectProgressModel = createModel(
            "Matière", "Coefficient", "Difficulté", "Taux de réalisation");
    private final DefaultTableModel dashboardExamModel = createModel(
            "Matière", "Date", "Heure", "Jours restants");
    private final DefaultTableModel priorityTaskModel = createModel(
            "ID", "Tâche", "Matière", "Échéance", "Score");
    private final DefaultTableModel todayPlanModel = createModel(
            "Date", "Tâche", "Matière", "Durée");
    private final DefaultTableModel lateTaskModel = createModel(
            "ID", "Tâche", "Matière", "Date limite", "Statut");

    private final JTable subjectTable = new JTable(subjectModel);
    private final JTable examTable = new JTable(examModel);
    private final JTable taskTable = new JTable(taskModel);
    private final JTable availabilityTable = new JTable(availabilityModel);
    private final JTable planningTable = new JTable(planningModel);
    private final JTable subjectProgressTable = new JTable(subjectProgressModel);
    private final JTable dashboardExamTable = new JTable(dashboardExamModel);
    private final JTable priorityTaskTable = new JTable(priorityTaskModel);
    private final JTable todayPlanTable = new JTable(todayPlanModel);
    private final JTable lateTaskTable = new JTable(lateTaskModel);

    private final JTextField subjectNameField = new JTextField(14);
    private final JTextField subjectCoefficientField = new JTextField(6);
    private final JComboBox<DifficultyLevel> difficultyBox =
            new JComboBox<DifficultyLevel>(DifficultyLevel.values());
    private final JTextField subjectSearchField = new JTextField(14);

    private final JComboBox<String> examSubjectBox = new JComboBox<String>();
    private final JTextField examDateField = new JTextField(10);
    private final JTextField examTimeField = new JTextField(6);

    private final JTextField taskTitleField = new JTextField(15);
    private final JTextField taskDescriptionField = new JTextField(18);
    private final JComboBox<String> taskSubjectBox = new JComboBox<String>();
    private final JComboBox<TaskType> taskTypeBox = new JComboBox<TaskType>(TaskType.values());
    private final JTextField taskDeadlineField = new JTextField(10);
    private final JSpinner taskDurationSpinner =
            new JSpinner(new SpinnerNumberModel(1, 1, Integer.MAX_VALUE, 1));
    private final JSpinner taskPrioritySpinner =
            new JSpinner(new SpinnerNumberModel(3, 1, 5, 1));
    private final JComboBox<TaskStatus> taskStatusBox =
            new JComboBox<TaskStatus>(TaskStatus.values());
    private final JTextField taskSearchField = new JTextField(14);
    private final JComboBox<String> taskFilterSubjectBox = new JComboBox<String>();
    private final JComboBox<String> taskFilterPriorityBox = new JComboBox<String>();
    private final JComboBox<String> taskFilterStatusBox = new JComboBox<String>();
    private final JTextField taskFilterDeadlineField = new JTextField(10);

    private final JTextField availabilityDateField = new JTextField(10);
    private final JSpinner availabilityHoursSpinner =
            new JSpinner(new SpinnerNumberModel(2, 1, 24, 1));
    private final JComboBox<String> planningViewBox = new JComboBox<String>(
            new String[] {"Tout le planning", "Filtrer par jour", "Filtrer par semaine"});
    private final JTextField planningDateField = new JTextField(10);
    private final JTextArea unplannedArea = new JTextArea(5, 30);

    private final JProgressBar completionBar = new JProgressBar(0, 100);
    private final JLabel completionValueLabel = new JLabel("0 %");
    private final JLabel todoValueLabel = new JLabel("0");
    private final JLabel inProgressValueLabel = new JLabel("0");
    private final JLabel doneValueLabel = new JLabel("0");
    private final JLabel lateValueLabel = new JLabel("0");

    private String subjectHighlight = "";
    private boolean planningGenerated;

    public static void main(String[] args) throws ClassNotFoundException,
            InstantiationException, IllegalAccessException, UnsupportedLookAndFeelException {
        UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                MainGui application = new MainGui();
                application.setVisible(true);
            }
        });
    }

    public MainGui() {
        super("Smart Study Planner");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(1200, 780);
        setMinimumSize(new Dimension(1080, 700));
        setLocationRelativeTo(null);
        getContentPane().setBackground(alabaster);
        getContentPane().setLayout(new BorderLayout());
        buildInterface();
        loadData();
        refreshAllViews();
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent event) {
                confirmClose();
            }
        });
    }

    private void buildInterface() {
        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(alabaster);
        root.setBorder(BorderFactory.createEmptyBorder(22, 26, 24, 26));
        root.add(buildHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(mediumFont);
        tabs.setBackground(Color.WHITE);
        tabs.setForeground(anthracite);
        tabs.addTab("Vue d'ensemble", buildDashboardTab());
        tabs.addTab("Matières", buildSubjectsTab());
        tabs.addTab("Examens", buildExamsTab());
        tabs.addTab("Tâches", buildTasksTab());
        tabs.addTab("Disponibilités & Planning", buildPlanningTab());
        root.add(tabs, BorderLayout.CENTER);

        setContentPane(root);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(navy);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, champagne),
                BorderFactory.createEmptyBorder(14, 20, 14, 18)));

        JLabel title = new JLabel("SMART STUDY PLANNER");
        title.setFont(titleFont);
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Planifiez vos études avec clarté et maîtrise");
        subtitle.setFont(normalFont);
        subtitle.setForeground(new Color(203, 213, 225));
        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 3));
        titles.setOpaque(false);
        titles.add(title);
        titles.add(subtitle);

        JButton reloadButton = createButton("Recharger fichier", false, false);
        JButton saveButton = createButton("Sauvegarder maintenant", true, false);
        addAction(reloadButton, new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                if (confirmDiscardBeforeReload()) {
                    loadData();
                    refreshAllViews();
                }
            }
        });
        addAction(saveButton, new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                saveData();
            }
        });
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(reloadButton);
        actions.add(saveButton);
        header.add(titles, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);
        return header;
    }

    private JPanel buildDashboardTab() {
        JPanel panel = tabPanel();
        JPanel metrics = new JPanel(new GridLayout(1, 5, 14, 0));
        metrics.setOpaque(false);
        metrics.add(buildCompletionCard());
        metrics.add(buildMetricCard("À FAIRE", todoValueLabel, navyLight));
        metrics.add(buildMetricCard("EN COURS", inProgressValueLabel, navyLight));
        metrics.add(buildMetricCard("TERMINÉES", doneValueLabel, emerald));
        metrics.add(buildMetricCard("EN RETARD", lateValueLabel, ruby));

        JPanel middleRow = new JPanel(new GridLayout(1, 2, 14, 0));
        middleRow.setOpaque(false);
        middleRow.add(cardWithTitle("Synthèse par matière",
                createStyledScrollPane(subjectProgressTable)));
        middleRow.add(cardWithTitle("Prochains examens",
                createStyledScrollPane(dashboardExamTable)));

        JPanel bottomRow = new JPanel(new GridLayout(1, 3, 14, 0));
        bottomRow.setOpaque(false);
        bottomRow.add(cardWithTitle("Tâches prioritaires",
                createStyledScrollPane(priorityTaskTable)));
        bottomRow.add(cardWithTitle("Planning de révision du jour",
                createStyledScrollPane(todayPlanTable)));
        bottomRow.add(cardWithTitle("Tâches en retard",
                createStyledScrollPane(lateTaskTable)));

        JPanel dashboardTables = new JPanel(new GridLayout(2, 1, 0, 14));
        dashboardTables.setOpaque(false);
        dashboardTables.add(middleRow);
        dashboardTables.add(bottomRow);
        panel.add(metrics, BorderLayout.NORTH);
        panel.add(dashboardTables, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildCompletionCard() {
        JPanel card = metricCardBase("RÉALISATION GLOBALE");
        completionValueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        completionValueLabel.setForeground(anthracite);
        completionBar.setOpaque(true);
        completionBar.setBorderPainted(false);
        completionBar.setBackground(silver);
        completionBar.setForeground(emerald);
        completionBar.setStringPainted(false);
        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        content.add(completionValueLabel, BorderLayout.NORTH);
        content.add(completionBar, BorderLayout.CENTER);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildMetricCard(String title, JLabel value, Color accent) {
        JPanel card = metricCardBase(title);
        value.setFont(new Font("Segoe UI", Font.BOLD, 30));
        value.setForeground(accent);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private JPanel metricCardBase(String title) {
        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBackground(Color.WHITE);
        card.setBorder(cardBorder);
        JLabel label = new JLabel(title);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        label.setForeground(slate);
        card.add(label, BorderLayout.NORTH);
        return card;
    }

    private JPanel buildSubjectsTab() {
        JPanel panel = tabPanel();
        JPanel form = new JPanel(new BorderLayout(0, 12));
        form.setBackground(Color.WHITE);
        form.setBorder(cardBorder);

        JPanel fields = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        fields.setOpaque(false);
        fields.add(label("Nom"));
        fields.add(subjectNameField);
        fields.add(label("Coefficient"));
        fields.add(subjectCoefficientField);
        fields.add(label("Difficulté"));
        fields.add(difficultyBox);
        form.add(fields, BorderLayout.NORTH);

        JButton addButton = createButton("Ajouter", true, false);
        JButton updateButton = createButton("Modifier sélection", false, false);
        JButton deleteButton = createButton("Supprimer", false, true);
        JButton searchButton = createButton("Rechercher", false, false);
        JButton showAllButton = createButton("Tout afficher", false, false);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        actions.add(addButton);
        actions.add(updateButton);
        actions.add(deleteButton);
        actions.add(subjectSearchField);
        actions.add(searchButton);
        actions.add(showAllButton);
        form.add(actions, BorderLayout.CENTER);

        addAction(addButton, new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                addSubject();
            }
        });
        addAction(updateButton, new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                updateSubject();
            }
        });
        addAction(deleteButton, new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                deleteSubject();
            }
        });
        addAction(searchButton, new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                searchSubjects();
            }
        });
        addAction(showAllButton, new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                subjectHighlight = "";
                subjectSearchField.setText("");
                refreshSubjects();
            }
        });
        subjectTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                fillSubjectForm();
            }
        });
        panel.add(form, BorderLayout.NORTH);
        panel.add(createStyledScrollPane(subjectTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildExamsTab() {
        JPanel panel = tabPanel();
        JPanel form = new JPanel(new BorderLayout(0, 12));
        form.setBackground(Color.WHITE);
        form.setBorder(cardBorder);
        JPanel fields = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        fields.setOpaque(false);
        fields.add(label("Matière"));
        fields.add(examSubjectBox);
        fields.add(label("Date (AAAA-MM-JJ)"));
        fields.add(examDateField);
        fields.add(label("Heure (HH:MM)"));
        fields.add(examTimeField);
        form.add(fields, BorderLayout.NORTH);

        JButton addButton = createButton("Ajouter", true, false);
        JButton updateButton = createButton("Modifier sélection", false, false);
        JButton deleteButton = createButton("Supprimer", false, true);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        actions.add(addButton);
        actions.add(updateButton);
        actions.add(deleteButton);
        form.add(actions, BorderLayout.CENTER);

        addAction(addButton, new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                addExam();
            }
        });
        addAction(updateButton, new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                updateExam();
            }
        });
        addAction(deleteButton, new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                deleteExam();
            }
        });
        examTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                fillExamForm();
            }
        });
        panel.add(form, BorderLayout.NORTH);
        panel.add(createStyledScrollPane(examTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildTasksTab() {
        JPanel panel = tabPanel();
        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);

        JPanel fields = new JPanel(new GridLayout(2, 1, 0, 5));
        fields.setBackground(Color.WHITE);
        fields.setBorder(cardBorder);
        JPanel firstRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 2));
        firstRow.setOpaque(false);
        firstRow.add(label("Titre"));
        firstRow.add(taskTitleField);
        firstRow.add(label("Description"));
        firstRow.add(taskDescriptionField);
        firstRow.add(label("Matière"));
        firstRow.add(taskSubjectBox);
        firstRow.add(label("Type"));
        firstRow.add(taskTypeBox);
        JPanel secondRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 2));
        secondRow.setOpaque(false);
        secondRow.add(label("Date limite"));
        secondRow.add(taskDeadlineField);
        secondRow.add(label("Durée (h)"));
        secondRow.add(taskDurationSpinner);
        secondRow.add(label("Priorité"));
        secondRow.add(taskPrioritySpinner);
        secondRow.add(label("Statut"));
        secondRow.add(taskStatusBox);
        fields.add(firstRow);
        fields.add(secondRow);
        top.add(fields, BorderLayout.NORTH);

        JButton addButton = createButton("Ajouter", true, false);
        JButton updateButton = createButton("Modifier sélection", false, false);
        JButton statusButton = createButton("Changer le statut", false, false);
        JButton deleteButton = createButton("Supprimer", false, true);
        JButton searchButton = createButton("Rechercher ID / titre", false, false);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        actions.add(addButton);
        actions.add(updateButton);
        actions.add(statusButton);
        actions.add(deleteButton);
        actions.add(taskSearchField);
        actions.add(searchButton);
        top.add(actions, BorderLayout.CENTER);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 8));
        filters.setBackground(Color.WHITE);
        filters.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(silver), BorderFactory.createEmptyBorder(3, 9, 3, 9)));
        filters.add(label("Matière"));
        filters.add(taskFilterSubjectBox);
        filters.add(label("Priorité"));
        filters.add(taskFilterPriorityBox);
        filters.add(label("Statut"));
        filters.add(taskFilterStatusBox);
        filters.add(label("Date limite max."));
        filters.add(taskFilterDeadlineField);
        JButton filterButton = createButton("Filtrer", false, false);
        JButton resetButton = createButton("Réinitialiser", false, false);
        filters.add(filterButton);
        filters.add(resetButton);
        top.add(filters, BorderLayout.SOUTH);

        addAction(addButton, new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                addTask();
            }
        });
        addAction(updateButton, new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                updateTask();
            }
        });
        addAction(statusButton, new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                changeTaskStatus();
            }
        });
        addAction(deleteButton, new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                deleteTask();
            }
        });
        addAction(searchButton, new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                searchTasks();
            }
        });
        addAction(filterButton, new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                applyTaskFilters();
            }
        });
        addAction(resetButton, new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                resetTaskFilters();
            }
        });
        taskTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                fillTaskForm();
            }
        });
        panel.add(top, BorderLayout.NORTH);
        panel.add(createStyledScrollPane(taskTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildPlanningTab() {
        JPanel panel = tabPanel();
        JPanel left = new JPanel(new BorderLayout(0, 12));
        left.setBackground(Color.WHITE);
        left.setBorder(cardBorder);
        JLabel availabilityTitle = label("Disponibilités quotidiennes");
        availabilityTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        left.add(availabilityTitle, BorderLayout.NORTH);

        JPanel availabilityControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        availabilityControls.setOpaque(false);
        availabilityControls.add(label("Date"));
        availabilityControls.add(availabilityDateField);
        availabilityControls.add(label("Heures max."));
        availabilityControls.add(availabilityHoursSpinner);
        JButton addAvailabilityButton = createButton("Ajouter", true, false);
        availabilityControls.add(addAvailabilityButton);
        JButton deleteAvailabilityButton = createButton("Supprimer sélection", false, true);
        JButton resetAvailabilityButton = createButton("Réinitialiser les heures", false, false);
        JButton clearAvailabilitiesButton = createButton("Supprimer tout", false, true);
        availabilityControls.add(deleteAvailabilityButton);
        availabilityControls.add(resetAvailabilityButton);
        availabilityControls.add(clearAvailabilitiesButton);
        JPanel leftContent = new JPanel(new BorderLayout(0, 8));
        leftContent.setOpaque(false);
        leftContent.add(availabilityControls, BorderLayout.NORTH);
        leftContent.add(createStyledScrollPane(availabilityTable), BorderLayout.CENTER);
        left.add(leftContent, BorderLayout.CENTER);

        JPanel right = new JPanel(new BorderLayout(0, 12));
        right.setBackground(Color.WHITE);
        right.setBorder(cardBorder);
        JPanel planningHeader = new JPanel(new BorderLayout(0, 8));
        planningHeader.setOpaque(false);
        JLabel planningTitle = label("Planning de révision");
        planningTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        planningHeader.add(planningTitle, BorderLayout.NORTH);
        JPanel planningControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        planningControls.setOpaque(false);
        JButton generateButton = createButton("Générer le planning", true, false);
        planningControls.add(generateButton);
        planningControls.add(planningViewBox);
        planningControls.add(label("Date"));
        planningControls.add(planningDateField);
        JButton viewButton = createButton("Afficher", false, false);
        planningControls.add(viewButton);
        planningHeader.add(planningControls, BorderLayout.CENTER);
        right.add(planningHeader, BorderLayout.NORTH);

        unplannedArea.setEditable(false);
        unplannedArea.setLineWrap(true);
        unplannedArea.setWrapStyleWord(true);
        unplannedArea.setFont(normalFont);
        unplannedArea.setForeground(ruby);
        unplannedArea.setBackground(new Color(254, 242, 242));
        unplannedArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(254, 202, 202)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        JPanel alertPanel = new JPanel(new BorderLayout(0, 5));
        alertPanel.setOpaque(false);
        JLabel alertTitle = label("Tâches non planifiées");
        alertTitle.setForeground(ruby);
        alertTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        alertPanel.add(alertTitle, BorderLayout.NORTH);
        alertPanel.add(new JScrollPane(unplannedArea), BorderLayout.CENTER);
        right.add(createStyledScrollPane(planningTable), BorderLayout.CENTER);
        right.add(alertPanel, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        split.setResizeWeight(0.38);
        split.setBorder(null);
        split.setOpaque(false);
        split.setDividerSize(10);
        panel.add(split, BorderLayout.CENTER);

        addAction(addAvailabilityButton, new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                addAvailability();
            }
        });
        addAction(deleteAvailabilityButton, new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                deleteAvailability();
            }
        });
        addAction(resetAvailabilityButton, new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                resetAvailabilities();
            }
        });
        addAction(clearAvailabilitiesButton, new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                clearAvailabilities();
            }
        });
        addAction(generateButton, new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                generatePlanning();
            }
        });
        addAction(viewButton, new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                refreshPlanningTable();
            }
        });
        return panel;
    }

    private JPanel tabPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(alabaster);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 18, 18, 18));
        return panel;
    }

    private JPanel cardWithTitle(String title, Component content) {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(cardBorder);
        JLabel heading = label(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 16));
        card.add(heading, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JLabel label(String text) {
        JLabel result = new JLabel(text);
        result.setFont(normalFont);
        result.setForeground(anthracite);
        return result;
    }

    private JButton createButton(String text, boolean primary, boolean danger) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
        if (danger) {
            button.setBackground(ruby);
            button.setForeground(Color.WHITE);
        } else if (primary) {
            button.setBackground(champagne);
            button.setForeground(navy);
        } else {
            button.setBackground(navyLight);
            button.setForeground(Color.WHITE);
        }
        return button;
    }

    private void addAction(JButton button, ActionListener listener) {
        button.addActionListener(listener);
    }

    private DefaultTableModel createModel(final String... columns) {
        return new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JScrollPane createStyledScrollPane(JTable table) {
        table.setFont(normalFont);
        table.setForeground(anthracite);
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(new Color(241, 232, 211));
        table.setSelectionForeground(anthracite);
        table.setRowHeight(28);
        table.setFillsViewportHeight(true);
        table.setShowVerticalLines(false);
        table.setGridColor(silver);
        table.setAutoCreateRowSorter(true);
        JTableHeader header = table.getTableHeader();
        header.setOpaque(true);
        header.setBackground(navy);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, champagne));
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(BorderFactory.createLineBorder(silver));
        return scrollPane;
    }

    private void refreshAllViews() {
        refreshSubjectChoices();
        refreshSubjects();
        refreshExams();
        refreshTasks();
        refreshTaskFilterChoices();
        refreshAvailabilities();
        refreshPlanningTable();
        refreshUnplannedTasks();
        refreshDashboard();
    }

    private void refreshDashboard() {
        List<Task> tasks = dataManager.getTasks();
        double rate = progressTracker.getCompletionRate(tasks);
        completionBar.setValue((int) Math.round(rate));
        completionValueLabel.setText(String.format(Locale.US, "%.1f %%", rate));
        todoValueLabel.setText(Integer.toString(
                progressTracker.countByStatus(tasks, TaskStatus.A_FAIRE)));
        inProgressValueLabel.setText(Integer.toString(
                progressTracker.countByStatus(tasks, TaskStatus.EN_COURS)));
        doneValueLabel.setText(Integer.toString(
                progressTracker.countByStatus(tasks, TaskStatus.TERMINEE)));

        List<Task> lateTasks = progressTracker.getLateTasks(tasks);
        lateValueLabel.setText(Integer.toString(lateTasks.size()));
        subjectProgressModel.setRowCount(0);
        for (int i = 0; i < dataManager.getSubjects().size(); i++) {
            Subject subject = dataManager.getSubjects().get(i);
            double subjectRate = progressTracker.getCompletionRateBySubject(tasks, subject);
            subjectProgressModel.addRow(new Object[] {
                    subject.getName(), subject.getCoefficient(), subject.getDifficultyLevel(),
                    String.format(Locale.US, "%.1f %%", subjectRate)
            });
        }

        dashboardExamModel.setRowCount(0);
        List<Exam> upcomingExams = new ArrayList<Exam>(dataManager.getUpcomingExams());
        sortExamsByDateAndTime(upcomingExams);
        for (int i = 0; i < upcomingExams.size(); i++) {
            Exam exam = upcomingExams.get(i);
            dashboardExamModel.addRow(new Object[] {
                    exam.getSubject().getName(), exam.getDate(), exam.getTime(),
                    exam.getDaysRemaining()
            });
        }

        List<Task> priorityTasks = new ArrayList<Task>();
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).getStatus() != TaskStatus.TERMINEE) {
                priorityTasks.add(tasks.get(i));
            }
        }
        sortTasksByScore(priorityTasks);
        priorityTaskModel.setRowCount(0);
        for (int i = 0; i < priorityTasks.size(); i++) {
            Task task = priorityTasks.get(i);
            priorityTaskModel.addRow(new Object[] {
                    task.getId(), task.getTitle(), task.getSubject().getName(),
                    task.getDeadline(), String.format(Locale.US, "%.2f",
                            studyPlanner.computeScore(task, dataManager.getExams()))
            });
        }

        refreshDashboardDailyPlan();

        lateTaskModel.setRowCount(0);
        for (int i = 0; i < lateTasks.size(); i++) {
            Task task = lateTasks.get(i);
            lateTaskModel.addRow(new Object[] {
                    task.getId(), task.getTitle(), task.getSubject().getName(),
                    task.getDeadline(), task.getStatus()
            });
        }
    }

    private void sortTasksByScore(List<Task> tasks) {
        for (int i = 1; i < tasks.size(); i++) {
            Task current = tasks.get(i);
            double currentScore = studyPlanner.computeScore(current, dataManager.getExams());
            int position = i - 1;
            while (position >= 0
                    && studyPlanner.computeScore(tasks.get(position), dataManager.getExams())
                            < currentScore) {
                tasks.set(position + 1, tasks.get(position));
                position--;
            }
            tasks.set(position + 1, current);
        }
    }

    private void refreshDashboardDailyPlan() {
        todayPlanModel.setRowCount(0);
        if (!planningGenerated || planning.isEmpty()) {
            return;
        }
        LocalDate displayDate = LocalDate.now();
        List<StudySession> sessions = studyPlanner.getSessionsForDay(planning, displayDate);
        if (sessions.isEmpty()) {
            displayDate = planning.get(0).getDate();
            for (int i = 1; i < planning.size(); i++) {
                if (planning.get(i).getDate().isBefore(displayDate)) {
                    displayDate = planning.get(i).getDate();
                }
            }
            sessions = studyPlanner.getSessionsForDay(planning, displayDate);
        }
        for (int i = 0; i < sessions.size(); i++) {
            StudySession session = sessions.get(i);
            todayPlanModel.addRow(new Object[] {
                    session.getDate(), session.getTache().getTitle(),
                    session.getTache().getSubject().getName(), session.getDuree()
            });
        }
    }

    private void refreshSubjectChoices() {
        String oldExamChoice = (String) examSubjectBox.getSelectedItem();
        String oldTaskChoice = (String) taskSubjectBox.getSelectedItem();
        String oldFilterChoice = (String) taskFilterSubjectBox.getSelectedItem();
        examSubjectBox.removeAllItems();
        taskSubjectBox.removeAllItems();
        taskFilterSubjectBox.removeAllItems();
        taskFilterSubjectBox.addItem("Toutes les matières");
        for (int i = 0; i < dataManager.getSubjects().size(); i++) {
            String name = dataManager.getSubjects().get(i).getName();
            examSubjectBox.addItem(name);
            taskSubjectBox.addItem(name);
            taskFilterSubjectBox.addItem(name);
        }
        selectComboItem(examSubjectBox, oldExamChoice);
        selectComboItem(taskSubjectBox, oldTaskChoice);
        if (oldFilterChoice == null) {
            taskFilterSubjectBox.setSelectedIndex(0);
        } else {
            selectComboItem(taskFilterSubjectBox, oldFilterChoice);
        }
    }

    private void refreshTaskFilterChoices() {
        String priority = (String) taskFilterPriorityBox.getSelectedItem();
        String status = (String) taskFilterStatusBox.getSelectedItem();
        taskFilterPriorityBox.removeAllItems();
        taskFilterStatusBox.removeAllItems();
        taskFilterPriorityBox.addItem("Toutes");
        for (int i = 1; i <= 5; i++) {
            taskFilterPriorityBox.addItem(Integer.toString(i));
        }
        taskFilterStatusBox.addItem("Tous");
        for (int i = 0; i < TaskStatus.values().length; i++) {
            taskFilterStatusBox.addItem(TaskStatus.values()[i].name());
        }
        selectComboItem(taskFilterPriorityBox, priority);
        selectComboItem(taskFilterStatusBox, status);
    }

    private void selectComboItem(JComboBox<String> combo, String value) {
        if (value != null) {
            combo.setSelectedItem(value);
        }
    }

    private void refreshSubjects() {
        subjectModel.setRowCount(0);
        for (int i = 0; i < dataManager.getSubjects().size(); i++) {
            Subject subject = dataManager.getSubjects().get(i);
            subjectModel.addRow(new Object[] {
                    subject.getName(), subject.getCoefficient(), subject.getDifficultyLevel()
            });
        }
        subjectTable.getColumnModel().getColumn(0).setCellRenderer(
                new DefaultTableCellRenderer() {
                    public Component getTableCellRendererComponent(JTable table, Object value,
                            boolean selected, boolean focus, int row, int column) {
                        Component cell = super.getTableCellRendererComponent(
                                table, value, selected, focus, row, column);
                        if (!selected && subjectHighlight.length() > 0 && value != null
                                && value.toString().toLowerCase(Locale.ROOT)
                                        .contains(subjectHighlight.toLowerCase(Locale.ROOT))) {
                            cell.setBackground(new Color(250, 240, 218));
                            cell.setForeground(anthracite);
                        }
                        return cell;
                    }
                });
    }

    private void refreshExams() {
        examModel.setRowCount(0);
        List<Exam> exams = new ArrayList<Exam>(dataManager.getExams());
        sortExamsByDateAndTime(exams);
        for (int i = 0; i < exams.size(); i++) {
            Exam exam = exams.get(i);
            examModel.addRow(new Object[] {
                    exam.getId(), exam.getSubject().getName(), exam.getDate(),
                    exam.getTime(), exam.getDaysRemaining()
            });
        }
    }

    private void sortExamsByDateAndTime(List<Exam> exams) {
        for (int i = 1; i < exams.size(); i++) {
            Exam current = exams.get(i);
            int position = i - 1;
            while (position >= 0 && compareExams(current, exams.get(position)) < 0) {
                exams.set(position + 1, exams.get(position));
                position--;
            }
            exams.set(position + 1, current);
        }
    }

    private int compareExams(Exam first, Exam second) {
        int dateComparison = first.getDate().compareTo(second.getDate());
        if (dateComparison != 0) {
            return dateComparison;
        }
        return first.getTime().compareTo(second.getTime());
    }

    private void refreshTasks() {
        taskModel.setRowCount(0);
        List<Task> tasks = dataManager.getTasks();
        for (int i = 0; i < tasks.size(); i++) {
            Task task = tasks.get(i);
            taskModel.addRow(new Object[] {
                    task.getId(), task.getTitle(), task.getDescription(),
                    task.getSubject().getName(), task.getTypeTache(), task.getDeadline(),
                    task.getEstimatedDuration(), task.getPriority(), task.getStatus()
            });
        }
    }

    private void refreshAvailabilities() {
        availabilityModel.setRowCount(0);
        for (int i = 0; i < availabilities.size(); i++) {
            Availability availability = availabilities.get(i);
            availabilityModel.addRow(new Object[] {
                    availability.getDate(), availability.getMaxHeures(),
                    availability.getHeuresRestantes()
            });
        }
    }

    private void refreshPlanningTable() {
        planningModel.setRowCount(0);
        List<StudySession> visibleSessions = new ArrayList<StudySession>();
        String mode = (String) planningViewBox.getSelectedItem();
        if (mode == null || mode.equals("Tout le planning")) {
            visibleSessions.addAll(planning);
        } else {
            String dateText = planningDateField.getText().trim();
            if (dateText.isEmpty()) {
                showInputError("Saisissez une date pour filtrer le planning.");
                return;
            }
            LocalDate date = parseDate(dateText);
            if (date == null) {
                showInputError("Saisissez une date valide au format AAAA-MM-JJ.");
                return;
            } else if (mode.equals("Filtrer par jour")) {
                visibleSessions.addAll(studyPlanner.getSessionsForDay(planning, date));
            } else {
                visibleSessions.addAll(studyPlanner.getSessionsForWeek(planning, date));
            }
        }
        for (int i = 0; i < visibleSessions.size(); i++) {
            StudySession session = visibleSessions.get(i);
            planningModel.addRow(new Object[] {
                    session.getDate(), session.getTache().getTitle(),
                    session.getTache().getSubject().getName(), session.getDuree()
            });
        }
    }

    private void refreshUnplannedTasks() {
        unplannedArea.setText("");
        if (!planningGenerated) {
            unplannedArea.setText("Générez le planning pour identifier les tâches non planifiées.");
            return;
        }
        List<Task> unplanned = studyPlanner.getUnplannedTasks();
        if (unplanned.isEmpty()) {
            unplannedArea.setText("Toutes les tâches sont planifiées.");
            return;
        }
        for (int i = 0; i < unplanned.size(); i++) {
            Task task = unplanned.get(i);
            unplannedArea.append("- " + task.getTitle() + " - échéance "
                    + task.getDeadline() + "\n");
        }
    }

    private void addSubject() {
        String name = subjectNameField.getText().trim();
        Double coefficient = parseCoefficient(subjectCoefficientField.getText().trim());
        DifficultyLevel difficulty = (DifficultyLevel) difficultyBox.getSelectedItem();
        if (name.isEmpty()) {
            showInputError("Le nom de la matière est obligatoire.");
        } else if (coefficient == null || coefficient.doubleValue() <= 0) {
            showInputError("Le coefficient doit être un nombre positif (ex. 2 ou 2.5).");
        } else if (dataManager.addSubject(name, coefficient.doubleValue(), difficulty)) {
            subjectHighlight = "";
            invalidatePlanning();
            refreshAllViews();
            clearSubjectForm();
            showInfo("Matière ajoutée.");
        } else {
            showInputError("La matière existe déjà ou les valeurs sont invalides.");
        }
    }

    private void updateSubject() {
        Subject subject = selectedSubject();
        if (subject == null) {
            showInputError("Sélectionnez une matière à modifier.");
            return;
        }
        String newName = subjectNameField.getText().trim();
        Double coefficient = parseCoefficient(subjectCoefficientField.getText().trim());
        DifficultyLevel difficulty = (DifficultyLevel) difficultyBox.getSelectedItem();
        if (newName.isEmpty()) {
            showInputError("Le nom de la matière est obligatoire.");
        } else if (coefficient == null || coefficient.doubleValue() <= 0) {
            showInputError("Le coefficient doit être un nombre positif (ex. 2 ou 2.5).");
        } else if (dataManager.updateSubject(subject.getName(), newName,
                coefficient.doubleValue(), difficulty)) {
            invalidatePlanning();
            refreshAllViews();
            clearSubjectForm();
            showInfo("Matière modifiée.");
        } else {
            showInputError("Le nom est déjà utilisé ou les valeurs sont invalides.");
        }
    }

    private void deleteSubject() {
        Subject subject = selectedSubject();
        if (subject == null) {
            showInputError("Sélectionnez une matière à supprimer.");
            return;
        }
        if (isSubjectReferenced(subject)) {
            showInputError("Suppression impossible : cette matière est liée à un examen ou une tâche.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Supprimer la matière « " + subject.getName() + " » ?",
                "Confirmer la suppression", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (answer == JOptionPane.YES_OPTION && dataManager.removeSubject(subject.getName())) {
            invalidatePlanning();
            refreshAllViews();
            clearSubjectForm();
        }
    }

    private boolean isSubjectReferenced(Subject subject) {
        for (int i = 0; i < dataManager.getExams().size(); i++) {
            if (dataManager.getExams().get(i).getSubject() == subject) {
                return true;
            }
        }
        for (int i = 0; i < dataManager.getTasks().size(); i++) {
            if (dataManager.getTasks().get(i).getSubject() == subject) {
                return true;
            }
        }
        return false;
    }

    private void searchSubjects() {
        if (dataManager.getSubjects().isEmpty()) {
            showInputError("Aucune matière à rechercher.");
            return;
        }
        String query = subjectSearchField.getText().trim();
        if (query.isEmpty()) {
            showInputError("Saisissez un nom à rechercher.");
            return;
        }
        subjectHighlight = query;
        refreshSubjects();
        for (int i = 0; i < subjectModel.getRowCount(); i++) {
            String name = String.valueOf(subjectModel.getValueAt(i, 0));
            if (name.toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT))) {
                int viewRow = subjectTable.convertRowIndexToView(i);
                subjectTable.setRowSelectionInterval(viewRow, viewRow);
                subjectTable.scrollRectToVisible(subjectTable.getCellRect(viewRow, 0, true));
                return;
            }
        }
        showInfo("Aucune matière correspondante.");
    }

    private void fillSubjectForm() {
        Subject subject = selectedSubject();
        if (subject != null) {
            subjectNameField.setText(subject.getName());
            subjectCoefficientField.setText(Double.toString(subject.getCoefficient()));
            difficultyBox.setSelectedItem(subject.getDifficultyLevel());
        }
    }

    private Subject selectedSubject() {
        int viewRow = subjectTable.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int row = subjectTable.convertRowIndexToModel(viewRow);
        return dataManager.findSubject(String.valueOf(subjectModel.getValueAt(row, 0)));
    }

    private void clearSubjectForm() {
        subjectNameField.setText("");
        subjectCoefficientField.setText("");
        subjectTable.clearSelection();
    }

    private void addExam() {
        Subject subject = selectedSubjectFromCombo(examSubjectBox);
        if (subject == null) {
            showInputError("Ajoutez d'abord une matière.");
            return;
        }
        LocalDate date = parseDate(examDateField.getText().trim());
        LocalTime time = parseTime(examTimeField.getText().trim());
        if (date == null) {
            showInputError("La date doit respecter le format AAAA-MM-JJ et être valide.");
        } else if (date.isBefore(LocalDate.now())) {
            showInputError("La date d'examen ne peut pas être antérieure à aujourd'hui.");
        } else if (time == null) {
            showInputError("L'heure doit respecter le format HH:MM et être valide.");
        } else if (dataManager.addExam(subject.getName(), date, time)) {
            invalidatePlanning();
            refreshAllViews();
            clearExamForm();
            showInfo("Examen ajouté.");
        }
    }

    private void updateExam() {
        Exam exam = selectedExam();
        if (exam == null) {
            showInputError("Sélectionnez un examen à modifier.");
            return;
        }
        Subject subject = selectedSubjectFromCombo(examSubjectBox);
        LocalDate date = parseDate(examDateField.getText().trim());
        LocalTime time = parseTime(examTimeField.getText().trim());
        if (subject == null) {
            showInputError("Sélectionnez une matière existante.");
        } else if (date == null) {
            showInputError("La date doit respecter le format AAAA-MM-JJ et être valide.");
        } else if (date.isBefore(LocalDate.now())) {
            showInputError("La date d'examen ne peut pas être antérieure à aujourd'hui.");
        } else if (time == null) {
            showInputError("L'heure doit respecter le format HH:MM et être valide.");
        } else if (hasTaskDeadlineAfterExam(subject, date)) {
            showInputError("Modification impossible : une tâche de cette matière a une échéance après cette date d'examen.");
        } else if (dataManager.updateExam(exam.getId(), date, time)) {
            exam.setSubject(subject);
            invalidatePlanning();
            refreshAllViews();
            clearExamForm();
            showInfo("Examen modifié.");
        }
    }

    private void deleteExam() {
        Exam exam = selectedExam();
        if (exam == null) {
            showInputError("Sélectionnez un examen à supprimer.");
            return;
        }
        if (confirmDelete("l'examen de " + exam.getSubject().getName() + " du " + exam.getDate())
                && dataManager.removeExam(exam.getId())) {
            invalidatePlanning();
            refreshAllViews();
            clearExamForm();
        }
    }

    private void fillExamForm() {
        Exam exam = selectedExam();
        if (exam != null) {
            examSubjectBox.setSelectedItem(exam.getSubject().getName());
            examDateField.setText(exam.getDate().toString());
            examTimeField.setText(exam.getTime().toString());
        }
    }

    private Exam selectedExam() {
        int viewRow = examTable.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int row = examTable.convertRowIndexToModel(viewRow);
        Object idValue = examModel.getValueAt(row, 0);
        if (!(idValue instanceof Integer)) {
            return null;
        }
        return dataManager.findExam(((Integer) idValue).intValue());
    }

    private void clearExamForm() {
        examDateField.setText("");
        examTimeField.setText("");
        examTable.clearSelection();
    }

    private void addTask() {
        String title = taskTitleField.getText().trim();
        String description = taskDescriptionField.getText().trim();
        Subject subject = selectedSubjectFromCombo(taskSubjectBox);
        TaskType type = (TaskType) taskTypeBox.getSelectedItem();
        TaskStatus status = (TaskStatus) taskStatusBox.getSelectedItem();
        LocalDate deadline = parseDate(taskDeadlineField.getText().trim());
        int duration = ((Integer) taskDurationSpinner.getValue()).intValue();
        int priority = ((Integer) taskPrioritySpinner.getValue()).intValue();
        String validation = validateTaskFields(title, description, subject, type,
                status, deadline, duration, priority);
        if (validation != null) {
            showInputError(validation);
        } else if (deadlineAfterExam(subject, deadline)) {
            showInputError("La date limite ne peut pas être postérieure à l'examen de cette matière.");
        } else if (dataManager.addTask(title, description, subject.getName(), type,
                deadline, duration, priority)) {
            Task added = dataManager.getTasks().get(dataManager.getTasks().size() - 1);
            added.setStatus(status);
            invalidatePlanning();
            refreshAllViews();
            clearTaskForm();
            showInfo("Tâche ajoutée.");
        }
    }

    private void updateTask() {
        Task task = selectedTask();
        if (task == null) {
            showInputError("Sélectionnez une tâche à modifier.");
            return;
        }
        String title = taskTitleField.getText().trim();
        String description = taskDescriptionField.getText().trim();
        Subject subject = selectedSubjectFromCombo(taskSubjectBox);
        TaskType type = (TaskType) taskTypeBox.getSelectedItem();
        TaskStatus status = (TaskStatus) taskStatusBox.getSelectedItem();
        LocalDate deadline = parseDate(taskDeadlineField.getText().trim());
        int duration = ((Integer) taskDurationSpinner.getValue()).intValue();
        int priority = ((Integer) taskPrioritySpinner.getValue()).intValue();
        String validation = validateTaskFields(title, description, subject, type,
                status, deadline, duration, priority);
        if (validation != null) {
            showInputError(validation);
        } else if (deadlineAfterExam(subject, deadline)) {
            showInputError("La date limite ne peut pas être postérieure à l'examen de cette matière.");
        } else if (dataManager.updateTask(task.getId(), title, description,
                deadline, duration, priority, status)) {
            task.setTypeTache(type);
            task.setSubject(subject);
            invalidatePlanning();
            refreshAllViews();
            clearTaskForm();
            showInfo("Tâche modifiée.");
        }
    }

    private String validateTaskFields(String title, String description, Subject subject,
            TaskType type, TaskStatus status, LocalDate deadline, int duration, int priority) {
        if (title.isEmpty()) {
            return "Le titre de la tâche est obligatoire.";
        } else if (description.isEmpty()) {
            return "La description de la tâche est obligatoire.";
        } else if (subject == null) {
            return "Sélectionnez une matière existante.";
        } else if (type == null || status == null) {
            return "Sélectionnez un type et un statut.";
        } else if (deadline == null) {
            return "La date limite doit respecter le format AAAA-MM-JJ.";
        } else if (deadline.isBefore(LocalDate.now())) {
            return "La date limite ne peut pas être antérieure à aujourd'hui.";
        } else if (duration <= 0) {
            return "La durée estimée doit être supérieure à zéro.";
        } else if (priority < 1 || priority > 5) {
            return "La priorité doit être comprise entre 1 et 5.";
        }
        return null;
    }

    private void changeTaskStatus() {
        Task task = selectedTask();
        if (task == null) {
            showInputError("Sélectionnez une tâche.");
            return;
        }
        TaskStatus[] statuses = TaskStatus.values();
        TaskStatus selected = (TaskStatus) JOptionPane.showInputDialog(this,
                "Choisissez le nouvel état de la tâche.", "Changer le statut",
                JOptionPane.PLAIN_MESSAGE, null, statuses, task.getStatus());
        if (selected != null) {
            task.setStatus(selected);
            invalidatePlanning();
            refreshAllViews();
        }
    }

    private void deleteTask() {
        Task task = selectedTask();
        if (task == null) {
            showInputError("Sélectionnez une tâche à supprimer.");
            return;
        }
        if (confirmDelete("la tâche « " + task.getTitle() + " »")
                && dataManager.removeTask(task.getId())) {
            invalidatePlanning();
            refreshAllViews();
            clearTaskForm();
        }
    }

    private void searchTasks() {
        if (dataManager.getTasks().isEmpty()) {
            showInputError("Aucune tâche à rechercher.");
            return;
        }
        String query = taskSearchField.getText().trim();
        if (query.isEmpty()) {
            showInputError("Saisissez un identifiant ou un titre.");
            return;
        }
        Task found = null;
        for (int i = 0; i < dataManager.getTasks().size(); i++) {
            Task task = dataManager.getTasks().get(i);
            if (Integer.toString(task.getId()).equals(query)
                    || task.getTitle().toLowerCase(Locale.ROOT)
                            .contains(query.toLowerCase(Locale.ROOT))) {
                found = task;
                break;
            }
        }
        if (found != null) {
            refreshTasks();
            for (int i = 0; i < taskModel.getRowCount(); i++) {
                if (((Integer) taskModel.getValueAt(i, 0)).intValue() == found.getId()) {
                int viewRow = taskTable.convertRowIndexToView(i);
                taskTable.setRowSelectionInterval(viewRow, viewRow);
                taskTable.scrollRectToVisible(taskTable.getCellRect(viewRow, 0, true));
                return;
                }
            }
        }
        if (found == null) {
            showInfo("Aucune tâche correspondante.");
        }
    }

    private void applyTaskFilters() {
        LocalDate maxDeadline = null;
        String deadlineText = taskFilterDeadlineField.getText().trim();
        if (deadlineText.length() > 0) {
            maxDeadline = parseDate(deadlineText);
            if (maxDeadline == null) {
                showInputError("La date limite maximale doit respecter AAAA-MM-JJ.");
                return;
            }
        }
        String subjectFilter = (String) taskFilterSubjectBox.getSelectedItem();
        String priorityFilter = (String) taskFilterPriorityBox.getSelectedItem();
        String statusFilter = (String) taskFilterStatusBox.getSelectedItem();
        taskModel.setRowCount(0);
        for (int i = 0; i < dataManager.getTasks().size(); i++) {
            Task task = dataManager.getTasks().get(i);
            boolean matches = true;
            if (subjectFilter != null && !subjectFilter.equals("Toutes les matières")
                    && !task.getSubject().getName().equalsIgnoreCase(subjectFilter)) {
                matches = false;
            }
            if (priorityFilter != null && !priorityFilter.equals("Toutes")
                    && task.getPriority() != Integer.parseInt(priorityFilter)) {
                matches = false;
            }
            if (statusFilter != null && !statusFilter.equals("Tous")
                    && !task.getStatus().name().equals(statusFilter)) {
                matches = false;
            }
            if (maxDeadline != null && task.getDeadline().isAfter(maxDeadline)) {
                matches = false;
            }
            if (matches) {
                addTaskRow(task);
            }
        }
    }

    private void resetTaskFilters() {
        taskSearchField.setText("");
        taskFilterDeadlineField.setText("");
        if (taskFilterSubjectBox.getItemCount() > 0) {
            taskFilterSubjectBox.setSelectedIndex(0);
        }
        taskFilterPriorityBox.setSelectedIndex(0);
        taskFilterStatusBox.setSelectedIndex(0);
        refreshTasks();
    }

    private void fillTaskForm() {
        Task task = selectedTask();
        if (task != null) {
            taskTitleField.setText(task.getTitle());
            taskDescriptionField.setText(task.getDescription());
            taskSubjectBox.setSelectedItem(task.getSubject().getName());
            taskTypeBox.setSelectedItem(task.getTypeTache());
            taskDeadlineField.setText(task.getDeadline().toString());
            taskDurationSpinner.setValue(Integer.valueOf(task.getEstimatedDuration()));
            taskPrioritySpinner.setValue(Integer.valueOf(task.getPriority()));
            taskStatusBox.setSelectedItem(task.getStatus());
        }
    }

    private Task selectedTask() {
        int viewRow = taskTable.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int row = taskTable.convertRowIndexToModel(viewRow);
        Object idValue = taskModel.getValueAt(row, 0);
        if (!(idValue instanceof Integer)) {
            return null;
        }
        return dataManager.findTask(((Integer) idValue).intValue());
    }

    private void addTaskRow(Task task) {
        taskModel.addRow(new Object[] {
                task.getId(), task.getTitle(), task.getDescription(), task.getSubject().getName(),
                task.getTypeTache(), task.getDeadline(), task.getEstimatedDuration(),
                task.getPriority(), task.getStatus()
        });
    }

    private void clearTaskForm() {
        taskTitleField.setText("");
        taskDescriptionField.setText("");
        taskDeadlineField.setText("");
        taskDurationSpinner.setValue(Integer.valueOf(1));
        taskPrioritySpinner.setValue(Integer.valueOf(3));
        taskTable.clearSelection();
    }

    private void addAvailability() {
        LocalDate date = parseDate(availabilityDateField.getText().trim());
        int hours = ((Integer) availabilityHoursSpinner.getValue()).intValue();
        if (date == null) {
            showInputError("La date doit respecter le format AAAA-MM-JJ.");
        } else if (date.isBefore(LocalDate.now())) {
            showInputError("La disponibilité ne peut pas être antérieure à aujourd'hui.");
        } else if (hours < 1 || hours > 24) {
            showInputError("Les heures disponibles doivent être comprises entre 1 et 24.");
        } else if (findAvailability(date) != null) {
            showInputError("Une disponibilité existe déjà pour cette date.");
        } else {
            availabilities.add(new Availability(date, hours));
            invalidatePlanning();
            refreshAllViews();
            availabilityDateField.setText("");
        }
    }

    private void deleteAvailability() {
        int viewRow = availabilityTable.getSelectedRow();
        if (viewRow < 0) {
            showInputError("Sélectionnez une disponibilité à supprimer.");
            return;
        }
        int row = availabilityTable.convertRowIndexToModel(viewRow);
        LocalDate date = (LocalDate) availabilityModel.getValueAt(row, 0);
        Availability availability = findAvailability(date);
        if (availability != null) {
            availabilities.remove(availability);
            invalidatePlanning();
            refreshAllViews();
        }
    }

    private void resetAvailabilities() {
        if (availabilities.isEmpty()) {
            showInputError("Aucune disponibilité à réinitialiser.");
            return;
        }
        for (int i = 0; i < availabilities.size(); i++) {
            availabilities.get(i).reinitialiser();
        }
        invalidatePlanning();
        refreshAllViews();
        showInfo("Toutes les disponibilités ont été réinitialisées.");
    }

    private void clearAvailabilities() {
        if (availabilities.isEmpty()) {
            showInputError("Aucune disponibilité à supprimer.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Supprimer toutes les disponibilités enregistrées ?",
                "Confirmer la suppression", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            availabilities.clear();
            invalidatePlanning();
            refreshAllViews();
        }
    }

    private Availability findAvailability(LocalDate date) {
        for (int i = 0; i < availabilities.size(); i++) {
            if (availabilities.get(i).getDate().equals(date)) {
                return availabilities.get(i);
            }
        }
        return null;
    }

    private void generatePlanning() {
        if (dataManager.getTasks().isEmpty()) {
            showInputError("Ajoutez d'abord des tâches.");
            return;
        }
        if (availabilities.isEmpty()) {
            showInputError("Ajoutez d'abord des disponibilités.");
            return;
        }
        planning.clear();
        planning.addAll(studyPlanner.generateSchedule(
                dataManager.getTasks(), dataManager.getExams(), availabilities));
        planningGenerated = true;
        refreshAvailabilities();
        refreshPlanningTable();
        refreshUnplannedTasks();
        refreshDashboard();
    }

    private void invalidatePlanning() {
        planningGenerated = false;
        planning.clear();
        studyPlanner.getUnplannedTasks().clear();
        refreshUnplannedTasks();
        planningModel.setRowCount(0);
    }

    private void showInputError(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur de saisie",
                JOptionPane.WARNING_MESSAGE);
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Smart Study Planner",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private boolean confirmDelete(String subject) {
        int answer = JOptionPane.showConfirmDialog(this,
                "Confirmer la suppression de " + subject + " ?",
                "Confirmer la suppression", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        return answer == JOptionPane.YES_OPTION;
    }

    private Double parseCoefficient(String value) {
        if (value.isEmpty() || !value.matches("\\d+(\\.\\d+)?")) {
            return null;
        }
        Scanner numberScanner = new Scanner(value);
        numberScanner.useLocale(Locale.US);
        if (!numberScanner.hasNextDouble()) {
            numberScanner.close();
            return null;
        }
        double coefficient = numberScanner.nextDouble();
        numberScanner.close();
        if (Double.isInfinite(coefficient) || Double.isNaN(coefficient)) {
            return null;
        }
        return Double.valueOf(coefficient);
    }

    private LocalDate parseDate(String value) {
        if (value.isEmpty() || !value.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return null;
        }
        int year = Integer.parseInt(value.substring(0, 4));
        int month = Integer.parseInt(value.substring(5, 7));
        int day = Integer.parseInt(value.substring(8, 10));
        if (month < 1 || month > 12 || day < 1 || day > 31) {
            return null;
        }
        int maximumDay = 31;
        if (month == 4 || month == 6 || month == 9 || month == 11) {
            maximumDay = 30;
        } else if (month == 2) {
            maximumDay = 28;
            if (year % 400 == 0 || (year % 4 == 0 && year % 100 != 0)) {
                maximumDay = 29;
            }
        }
        if (day > maximumDay) {
            return null;
        }
        return LocalDate.parse(value);
    }

    private LocalTime parseTime(String value) {
        if (value.isEmpty() || !value.matches("\\d{2}:\\d{2}")) {
            return null;
        }
        int hour = Integer.parseInt(value.substring(0, 2));
        int minute = Integer.parseInt(value.substring(3, 5));
        if (hour < 0 || hour > 23 || minute < 0 || minute > 59) {
            return null;
        }
        return LocalTime.parse(value);
    }

    private boolean deadlineAfterExam(Subject subject, LocalDate deadline) {
        for (int i = 0; i < dataManager.getExams().size(); i++) {
            Exam exam = dataManager.getExams().get(i);
            if (exam.getSubject() == subject && deadline.isAfter(exam.getDate())) {
                return true;
            }
        }
        return false;
    }

    private boolean hasTaskDeadlineAfterExam(Subject subject, LocalDate examDate) {
        for (int i = 0; i < dataManager.getTasks().size(); i++) {
            Task task = dataManager.getTasks().get(i);
            if (task.getSubject() == subject && task.getDeadline().isAfter(examDate)) {
                return true;
            }
        }
        return false;
    }

    private Subject selectedSubjectFromCombo(JComboBox<String> combo) {
        Object selection = combo.getSelectedItem();
        if (selection == null) {
            return null;
        }
        return dataManager.findSubject(selection.toString());
    }

    private boolean confirmDiscardBeforeReload() {
        if (dataManager.getSubjects().isEmpty() && dataManager.getExams().isEmpty()
                && dataManager.getTasks().isEmpty()
                && availabilities.isEmpty()) {
            return true;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Recharger le fichier remplacera les données actuellement en mémoire. Continuer ?",
                "Confirmer le rechargement", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        return answer == JOptionPane.YES_OPTION;
    }

    private void confirmClose() {
        int answer = JOptionPane.showConfirmDialog(this,
                "Voulez-vous sauvegarder les données avant de quitter ?",
                "Confirmer la fermeture", JOptionPane.YES_NO_CANCEL_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            saveData();
            dispose();
        } else if (answer == JOptionPane.NO_OPTION) {
            dispose();
        }
    }

    private void loadData() {
        dataManager.getSubjects().clear();
        dataManager.getExams().clear();
        dataManager.getTasks().clear();
        availabilities.clear();
        planning.clear();
        planningGenerated = false;
        studyPlanner.getUnplannedTasks().clear();
        if (!dataFile.exists()) {
            refreshUnplannedTasks();
            return;
        }
        Scanner fileScanner;
        try {
            fileScanner = new Scanner(dataFile, "UTF-8");
        } catch (FileNotFoundException exception) {
            showInputError("Impossible de lire le fichier : " + exception.getMessage());
            return;
        }
        int invalidLines = 0;
        while (fileScanner.hasNextLine()) {
            String line = fileScanner.nextLine();
            if (line.trim().isEmpty() || line.trim().startsWith("#")) {
                continue;
            }
            if (!loadDataLine(splitEscaped(line))) {
                invalidLines++;
            }
        }
        fileScanner.close();
        if (invalidLines > 0) {
            showInputError(invalidLines + " ligne(s) invalide(s) ont été ignorées dans "
                    + dataFile + ".");
        }
    }

    private boolean loadDataLine(List<String> fields) {
        if (fields.isEmpty()) {
            return false;
        }
        String recordType = fields.get(0).trim().toUpperCase(Locale.ROOT);
        if (recordType.equals("SUBJECT")) {
            if (fields.size() != 4 || fields.get(1).trim().isEmpty()) {
                return false;
            }
            Double coefficient = parseCoefficient(fields.get(2).trim());
            DifficultyLevel difficulty = findDifficulty(fields.get(3));
            if (coefficient == null || coefficient.doubleValue() <= 0 || difficulty == null) {
                return false;
            }
            return dataManager.addSubject(fields.get(1), coefficient.doubleValue(), difficulty);
        } else if (recordType.equals("EXAM")) {
            if (fields.size() != 4 || fields.get(1).trim().isEmpty()) {
                return false;
            }
            LocalDate date = parseDate(fields.get(2));
            LocalTime time = parseTime(fields.get(3));
            if (date == null || date.isBefore(LocalDate.now()) || time == null) {
                return false;
            }
            return dataManager.addExam(fields.get(1), date, time);
        } else if (recordType.equals("TASK")) {
            if (fields.size() != 9 || fields.get(1).trim().isEmpty()
                    || fields.get(2).trim().isEmpty()) {
                return false;
            }
            LocalDate deadline = parseDate(fields.get(5));
            Integer duration = parsePositiveInt(fields.get(6));
            Integer priority = parseBoundedInt(fields.get(7), 1, 5);
            TaskType type = findTaskType(fields.get(4));
            TaskStatus status = findTaskStatus(fields.get(8));
            Subject subject = dataManager.findSubject(fields.get(3));
            if (deadline == null || duration == null || priority == null
                    || type == null || status == null || subject == null
                    || deadlineAfterExam(subject, deadline)) {
                return false;
            }
            Task task = new Task(fields.get(1), fields.get(2), subject, type, deadline,
                    duration.intValue(), priority.intValue());
            task.setStatus(status);
            dataManager.getTasks().add(task);
            return true;
        } else if (recordType.equals("AVAILABILITY")) {
            if (fields.size() != 3) {
                return false;
            }
            LocalDate date = parseDate(fields.get(1));
            Integer hours = parseBoundedInt(fields.get(2), 1, 24);
            if (date == null || date.isBefore(LocalDate.now()) || hours == null) {
                return false;
            }
            for (int i = 0; i < availabilities.size(); i++) {
                if (availabilities.get(i).getDate().equals(date)) {
                    return false;
                }
            }
            availabilities.add(new Availability(date, hours.intValue()));
            return true;
        }
        return false;
    }

    private void saveData() {
        File parent = dataFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        PrintWriter writer;
        try {
            writer = new PrintWriter(dataFile);
        } catch (FileNotFoundException exception) {
            showInputError("Impossible de sauvegarder le fichier : " + exception.getMessage());
            return;
        }
        writer.println("# Donnees du Smart Study Planner");
        writer.println("# SUBJECT;nom;coefficient;difficulte");
        for (int i = 0; i < dataManager.getSubjects().size(); i++) {
            Subject subject = dataManager.getSubjects().get(i);
            writeRecord(writer, "SUBJECT", subject.getName(),
                    Double.toString(subject.getCoefficient()),
                    subject.getDifficultyLevel().name());
        }
        writer.println("# EXAM;nomMatiere;AAAA-MM-JJ;HH:MM");
        for (int i = 0; i < dataManager.getExams().size(); i++) {
            Exam exam = dataManager.getExams().get(i);
            writeRecord(writer, "EXAM", exam.getSubject().getName(),
                    exam.getDate().toString(), exam.getTime().toString());
        }
        writer.println("# TASK;titre;description;nomMatiere;type;AAAA-MM-JJ;duree;priorite;statut");
        for (int i = 0; i < dataManager.getTasks().size(); i++) {
            Task task = dataManager.getTasks().get(i);
            writeRecord(writer, "TASK", task.getTitle(), task.getDescription(),
                    task.getSubject().getName(), task.getTypeTache().name(),
                    task.getDeadline().toString(), Integer.toString(task.getEstimatedDuration()),
                    Integer.toString(task.getPriority()), task.getStatus().name());
        }
        writer.println("# AVAILABILITY;AAAA-MM-JJ;maxHeures");
        for (int i = 0; i < availabilities.size(); i++) {
            Availability availability = availabilities.get(i);
            writeRecord(writer, "AVAILABILITY", availability.getDate().toString(),
                    Integer.toString(availability.getMaxHeures()));
        }
        writer.flush();
        if (writer.checkError()) {
            showInputError("Une erreur s'est produite pendant l'écriture du fichier.");
        } else {
            showInfo("Données sauvegardées dans " + dataFile + ".");
        }
        writer.close();
    }

    private void writeRecord(PrintWriter writer, String... fields) {
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) {
                writer.print(';');
            }
            writer.print(escapeField(fields[i]));
        }
        writer.println();
    }

    private String escapeField(String value) {
        return value.replace("\\", "\\\\").replace(";", "\\;");
    }

    private List<String> splitEscaped(String line) {
        List<String> fields = new ArrayList<String>();
        StringBuilder field = new StringBuilder();
        boolean escaped = false;
        for (int i = 0; i < line.length(); i++) {
            char character = line.charAt(i);
            if (escaped) {
                field.append(character);
                escaped = false;
            } else if (character == '\\') {
                escaped = true;
            } else if (character == ';') {
                fields.add(field.toString());
                field.setLength(0);
            } else {
                field.append(character);
            }
        }
        if (escaped) {
            field.append('\\');
        }
        fields.add(field.toString());
        return fields;
    }

    private Integer parsePositiveInt(String value) {
        if (value.isEmpty() || !value.matches("\\d+")) {
            return null;
        }
        Scanner numberScanner = new Scanner(value);
        if (!numberScanner.hasNextInt()) {
            numberScanner.close();
            return null;
        }
        int number = numberScanner.nextInt();
        numberScanner.close();
        if (number <= 0) {
            return null;
        }
        return Integer.valueOf(number);
    }

    private Integer parseBoundedInt(String value, int minimum, int maximum) {
        Integer number = parsePositiveInt(value);
        if (number == null || number.intValue() < minimum || number.intValue() > maximum) {
            return null;
        }
        return number;
    }

    private DifficultyLevel findDifficulty(String value) {
        for (int i = 0; i < DifficultyLevel.values().length; i++) {
            if (DifficultyLevel.values()[i].name().equalsIgnoreCase(value.trim())) {
                return DifficultyLevel.values()[i];
            }
        }
        return null;
    }

    private TaskType findTaskType(String value) {
        for (int i = 0; i < TaskType.values().length; i++) {
            if (TaskType.values()[i].name().equalsIgnoreCase(value.trim())) {
                return TaskType.values()[i];
            }
        }
        return null;
    }

    private TaskStatus findTaskStatus(String value) {
        for (int i = 0; i < TaskStatus.values().length; i++) {
            if (TaskStatus.values()[i].name().equalsIgnoreCase(value.trim())) {
                return TaskStatus.values()[i];
            }
        }
        return null;
    }
}
