import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Main desktop application for the Smart Disaster Relief Resource Allocation System.
 * Redesigned into a simple, single-sheet document layout matching the user's design.
 */
public class DisasterReliefApp extends JFrame {

    // Theme Colors
    private static final Color DARK_BG = new Color(18, 18, 20);
    private static final Color CARD_BG = new Color(24, 24, 28);
    private static final Color PANEL_BG = new Color(30, 30, 36);
    private static final Color BORDER_COLOR = new Color(45, 45, 52);
    
    private static final Color TEXT_LIGHT = new Color(243, 244, 246);
    private static final Color TEXT_MUTED = new Color(156, 163, 175);
    
    private static final Color ACCENT_BLUE = new Color(59, 130, 246);
    private static final Color ACCENT_BLUE_HOVER = new Color(29, 78, 216);
    
    private static final Color ACCENT_PURPLE = new Color(139, 92, 246);
    private static final Color ACCENT_PURPLE_HOVER = new Color(109, 40, 217);
    
    private static final Color ACCENT_GREEN = new Color(16, 185, 129);
    private static final Color ACCENT_RED = new Color(239, 68, 68);

    // Form Input Fields
    private JComboBox<String> cmbDisasterType;
    private JTextField txtNumAreas;
    private JTextField txtTotalPopulation;
    private JTextField txtFoodAvail;
    private JTextField txtWaterAvail;
    private JTextField txtMedAvail;
    private JTextField txtTentsAvail;
    
    private JRadioButton rbLow;
    private JRadioButton rbMedium;
    private JRadioButton rbHigh;
    private ButtonGroup bgSeverity;

    // Generated Areas
    private final List<Area> generatedAreas = new ArrayList<>();
    private AllocationResult latestGreedyResult;
    private AllocationResult latestDPResult;

    // Tables & Models
    private DefaultTableModel greedyTableModel;
    private DefaultTableModel dpTableModel;
    private JTable tblGreedy;
    private JTable tblDP;

    // Greedy Metrics Labels
    private JLabel lblGreedyTime;
    private JLabel lblGreedyMem;
    private JLabel lblGreedyOps;
    private JLabel lblGreedyTimeComp;
    private JLabel lblGreedySpaceComp;
    private JLabel lblGreedyUtil;
    private JLabel lblGreedyUnallocated;

    // DP Metrics Labels
    private JLabel lblDPTime;
    private JLabel lblDPMem;
    private JLabel lblDPOps;
    private JLabel lblDPTimeComp;
    private JLabel lblDPSpaceComp;
    private JLabel lblDPUtil;
    private JLabel lblDPUnallocated;

    // Comparison Labels
    private JLabel lblFasterAlgo;
    private JLabel lblLowerMem;
    private JLabel lblBetterUtil;
    private JLabel lblMoreOptimal;
    private JLabel lblGreedyUnallocatedComp;
    private JLabel lblDPUnallocatedComp;
    private JTextArea txtOverallRec;

    private ModernButton btnExportCSV;

    public DisasterReliefApp() {
        setTitle("Smart Disaster Relief Resource Allocation System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 900);
        setLocationRelativeTo(null);
        getContentPane().setBackground(DARK_BG);

        // Main layout container: ScrollPane containing a vertical BoxLayout panel
        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setBackground(DARK_BG);
        mainContent.setBorder(new EmptyBorder(25, 30, 25, 30));

        JScrollPane mainScroll = new JScrollPane(mainContent);
        mainScroll.setBorder(null);
        mainScroll.getVerticalScrollBar().setUnitIncrement(16);
        add(mainScroll, BorderLayout.CENTER);

        // 1. HEADER BANNER
        initHeaderSection(mainContent);
        
        mainContent.add(Box.createRigidArea(new Dimension(0, 20)));

        // 2. DISASTER DETAILS INPUTS
        initInputsSection(mainContent);

        mainContent.add(Box.createRigidArea(new Dimension(0, 15)));

        // 3. COMPARE ALGORITHMS BUTTON
        initCompareButtonSection(mainContent);

        mainContent.add(Box.createRigidArea(new Dimension(0, 20)));

        // 4. GREEDY ALGORITHM CARD
        initGreedySection(mainContent);

        mainContent.add(Box.createRigidArea(new Dimension(0, 25)));

        // 5. DYNAMIC PROGRAMMING CARD
        initDPSection(mainContent);

        mainContent.add(Box.createRigidArea(new Dimension(0, 25)));

        // 6. PERFORMANCE COMPARISON CARD
        initComparisonSection(mainContent);

        mainContent.add(Box.createRigidArea(new Dimension(0, 25)));

        // 7. FOOTER BUTTONS
        initFooterButtonsSection(mainContent);

        // Apply defaults initially
        resetToDefaults();
    }

    private void initHeaderSection(JPanel parent) {
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setOpaque(false);
        pnlHeader.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(2, 2, 2, 2, BORDER_COLOR),
                new EmptyBorder(15, 20, 15, 20)
        ));

        JLabel lblTitle = new JLabel("SMART DISASTER RELIEF RESOURCE ALLOCATION SYSTEM", JLabel.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTitle.setForeground(TEXT_LIGHT);

        JLabel lblSub = new JLabel("(Priority-Based Greedy vs Dynamic Programming Comparison)", JLabel.CENTER);
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(TEXT_MUTED);

        pnlHeader.add(lblTitle, BorderLayout.NORTH);
        pnlHeader.add(lblSub, BorderLayout.SOUTH);
        parent.add(pnlHeader);
    }

    private void initInputsSection(JPanel parent) {
        JPanel section = createSectionPanel("DISASTER DETAILS");
        
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0: Disaster Type
        cmbDisasterType = new JComboBox<>(new String[]{"Flood", "Earthquake", "Cyclone", "Fire", "Landslide"});
        styleComboBox(cmbDisasterType);
        cmbDisasterType.addActionListener(e -> updateDisasterDefaults());
        addGridRow(grid, gbc, 0, "Disaster Type:", cmbDisasterType);

        // Row 1: Number of Areas
        txtNumAreas = createNumericTextField(5);
        addGridRow(grid, gbc, 1, "Number of Areas:", txtNumAreas);

        // Row 2: Total Affected People
        txtTotalPopulation = createNumericTextField(10000);
        addGridRow(grid, gbc, 2, "Total Affected People:", txtTotalPopulation);

        // Row 3: Available Food
        txtFoodAvail = createNumericTextField(2000);
        addGridRow(grid, gbc, 3, "Available Food:", txtFoodAvail);

        // Row 4: Available Water
        txtWaterAvail = createNumericTextField(2500);
        addGridRow(grid, gbc, 4, "Available Water:", txtWaterAvail);

        // Row 5: Available Medicine
        txtMedAvail = createNumericTextField(800);
        addGridRow(grid, gbc, 5, "Available Medicine:", txtMedAvail);

        // Row 6: Available Tents
        txtTentsAvail = createNumericTextField(450);
        addGridRow(grid, gbc, 6, "Available Tents:", txtTentsAvail);

        // Row 7: Severity Level
        rbLow = new JRadioButton("Low");
        rbMedium = new JRadioButton("Medium");
        rbHigh = new JRadioButton("High");
        
        styleRadioButton(rbLow);
        styleRadioButton(rbMedium);
        styleRadioButton(rbHigh);
        
        bgSeverity = new ButtonGroup();
        bgSeverity.add(rbLow);
        bgSeverity.add(rbMedium);
        bgSeverity.add(rbHigh);
        rbHigh.setSelected(true);

        JPanel pnlRadio = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        pnlRadio.setOpaque(false);
        pnlRadio.add(rbLow);
        pnlRadio.add(rbMedium);
        pnlRadio.add(rbHigh);

        addGridRow(grid, gbc, 7, "Severity Level:", pnlRadio);

        section.add(grid);
        parent.add(section);
    }

    private void initCompareButtonSection(JPanel parent) {
        JPanel container = new JPanel(new FlowLayout(FlowLayout.CENTER));
        container.setOpaque(false);

        ModernButton btnCompare = new ModernButton("COMPARE ALGORITHMS", ACCENT_GREEN, new Color(4, 120, 87));
        btnCompare.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnCompare.setPreferredSize(new Dimension(250, 40));
        btnCompare.addActionListener(e -> runComparison());

        container.add(btnCompare);
        parent.add(container);
    }

    private void initGreedySection(JPanel parent) {
        JPanel section = createSectionPanel("GREEDY ALGORITHM (Priority-Based Resource Allocation)");

        JLabel lblResTitle = new JLabel("Allocation Result");
        lblResTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblResTitle.setForeground(TEXT_LIGHT);
        lblResTitle.setBorder(new EmptyBorder(5, 5, 5, 5));
        section.add(lblResTitle);

        // Allocation JTable
        String[] headers = {"Area", "Priority", "Food", "Water", "Medicine", "Tents", "Status"};
        greedyTableModel = new DefaultTableModel(headers, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblGreedy = new JTable(greedyTableModel);
        
        JScrollPane scrollTable = new JScrollPane(tblGreedy);
        scrollTable.setPreferredSize(new Dimension(850, 130));
        styleTable(tblGreedy, scrollTable);
        section.add(scrollTable);

        // Metrics Grid
        JPanel metricsGrid = new JPanel(new GridLayout(4, 2, 10, 8));
        metricsGrid.setOpaque(false);
        metricsGrid.setBorder(new EmptyBorder(15, 10, 5, 10));

        lblGreedyTime = createMetricLabel("Execution Time");
        lblGreedyMem = createMetricLabel("Memory Usage");
        lblGreedyOps = createMetricLabel("Operations Count");
        lblGreedyTimeComp = createMetricLabel("Time Complexity");
        lblGreedySpaceComp = createMetricLabel("Space Complexity");
        lblGreedyUtil = createMetricLabel("Resource Utilization");
        lblGreedyUnallocated = createMetricLabel("Unallocated Areas");

        metricsGrid.add(lblGreedyTime);
        metricsGrid.add(lblGreedyTimeComp);
        metricsGrid.add(lblGreedyMem);
        metricsGrid.add(lblGreedySpaceComp);
        metricsGrid.add(lblGreedyOps);
        metricsGrid.add(lblGreedyUtil);
        metricsGrid.add(lblGreedyUnallocated);
        metricsGrid.add(new JLabel("")); // empty placeholder

        section.add(metricsGrid);
        parent.add(section);
    }

    private void initDPSection(JPanel parent) {
        JPanel section = createSectionPanel("DYNAMIC PROGRAMMING (0/1 Knapsack)");

        JLabel lblResTitle = new JLabel("Allocation Result");
        lblResTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblResTitle.setForeground(TEXT_LIGHT);
        lblResTitle.setBorder(new EmptyBorder(5, 5, 5, 5));
        section.add(lblResTitle);

        // Allocation JTable
        String[] headers = {"Area", "Priority", "Food", "Water", "Medicine", "Tents", "Status"};
        dpTableModel = new DefaultTableModel(headers, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblDP = new JTable(dpTableModel);
        
        JScrollPane scrollTable = new JScrollPane(tblDP);
        scrollTable.setPreferredSize(new Dimension(850, 130));
        styleTable(tblDP, scrollTable);
        section.add(scrollTable);

        // Metrics Grid
        JPanel metricsGrid = new JPanel(new GridLayout(4, 2, 10, 8));
        metricsGrid.setOpaque(false);
        metricsGrid.setBorder(new EmptyBorder(15, 10, 5, 10));

        lblDPTime = createMetricLabel("Execution Time");
        lblDPMem = createMetricLabel("Memory Usage");
        lblDPOps = createMetricLabel("Operations Count");
        lblDPTimeComp = createMetricLabel("Time Complexity");
        lblDPSpaceComp = createMetricLabel("Space Complexity");
        lblDPUtil = createMetricLabel("Resource Utilization");
        lblDPUnallocated = createMetricLabel("Unallocated Areas");

        metricsGrid.add(lblDPTime);
        metricsGrid.add(lblDPTimeComp);
        metricsGrid.add(lblDPMem);
        metricsGrid.add(lblDPSpaceComp);
        metricsGrid.add(lblDPOps);
        metricsGrid.add(lblDPUtil);
        metricsGrid.add(lblDPUnallocated);
        metricsGrid.add(new JLabel("")); // empty placeholder

        section.add(metricsGrid);
        parent.add(section);
    }

    private void initComparisonSection(JPanel parent) {
        JPanel section = createSectionPanel("PERFORMANCE COMPARISON");

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 10, 4, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        lblFasterAlgo = new JLabel("---");
        lblFasterAlgo.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblFasterAlgo.setForeground(TEXT_LIGHT);

        lblLowerMem = new JLabel("---");
        lblLowerMem.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblLowerMem.setForeground(TEXT_LIGHT);

        lblBetterUtil = new JLabel("---");
        lblBetterUtil.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblBetterUtil.setForeground(TEXT_LIGHT);

        lblMoreOptimal = new JLabel("Dynamic Programming (0/1 Knapsack)");
        lblMoreOptimal.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblMoreOptimal.setForeground(TEXT_LIGHT);

        lblGreedyUnallocatedComp = new JLabel("---");
        lblGreedyUnallocatedComp.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblGreedyUnallocatedComp.setForeground(TEXT_LIGHT);

        lblDPUnallocatedComp = new JLabel("---");
        lblDPUnallocatedComp.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblDPUnallocatedComp.setForeground(TEXT_LIGHT);

        txtOverallRec = new JTextArea("Run simulation to generate recommendations.");
        txtOverallRec.setFont(new Font("SansSerif", Font.PLAIN, 12));
        txtOverallRec.setForeground(TEXT_LIGHT);
        txtOverallRec.setBackground(CARD_BG);
        txtOverallRec.setOpaque(true);
        txtOverallRec.setEditable(false);
        txtOverallRec.setLineWrap(true);
        txtOverallRec.setWrapStyleWord(true);
        txtOverallRec.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        addGridRow(grid, gbc, 0, "Faster Algorithm:", lblFasterAlgo);
        addGridRow(grid, gbc, 1, "Lower Memory Usage:", lblLowerMem);
        addGridRow(grid, gbc, 2, "Better Resource Utilization:", lblBetterUtil);
        addGridRow(grid, gbc, 3, "More Optimal Allocation:", lblMoreOptimal);
        addGridRow(grid, gbc, 4, "Greedy Unallocated Areas:", lblGreedyUnallocatedComp);
        addGridRow(grid, gbc, 5, "DP Unallocated Areas:", lblDPUnallocatedComp);
        
        // Add Recommendation spanning both columns
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        JLabel lblRec = new JLabel("Overall Recommendation:");
        lblRec.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblRec.setForeground(ACCENT_BLUE);
        lblRec.setBorder(new EmptyBorder(10, 0, 5, 0));
        grid.add(lblRec, gbc);

        gbc.gridy = 7;
        grid.add(txtOverallRec, gbc);

        section.add(grid);
        parent.add(section);
    }

    private void initFooterButtonsSection(JPanel parent) {
        JPanel container = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 10));
        container.setOpaque(false);
        container.setBorder(new EmptyBorder(10, 0, 10, 0));

        btnExportCSV = new ModernButton("EXPORT CSV", ACCENT_BLUE, ACCENT_BLUE_HOVER);
        btnExportCSV.setPreferredSize(new Dimension(140, 35));
        btnExportCSV.setEnabled(false);
        btnExportCSV.addActionListener(e -> exportToCSV());

        ModernButton btnReset = new ModernButton("RESET", CARD_BG, BORDER_COLOR);
        btnReset.setPreferredSize(new Dimension(140, 35));
        btnReset.addActionListener(e -> resetToDefaults());

        ModernButton btnExit = new ModernButton("EXIT", ACCENT_RED, new Color(185, 28, 28));
        btnExit.setPreferredSize(new Dimension(140, 35));
        btnExit.addActionListener(e -> System.exit(0));

        container.add(btnExportCSV);
        container.add(btnReset);
        container.add(btnExit);

        parent.add(container);
    }

    // ==========================================
    // SIMULATION RUNNER & GENERATOR
    // ==========================================

    private void runComparison() {
        int numAreas = getFieldValue(txtNumAreas, 5);
        int population = getFieldValue(txtTotalPopulation, 10000);
        int food = getFieldValue(txtFoodAvail, 2000);
        int water = getFieldValue(txtWaterAvail, 2500);
        int med = getFieldValue(txtMedAvail, 800);
        int tents = getFieldValue(txtTentsAvail, 450);

        if (numAreas < 1) {
            JOptionPane.showMessageDialog(this, "Number of areas must be at least 1.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 1. Generate Areas randomly based on total parameters
        generatedAreas.clear();
        String selectedSeverity = rbHigh.isSelected() ? "High" : rbMedium.isSelected() ? "Medium" : "Low";
        
        // Distribute population randomly among areas
        int remainingPop = population;
        int[] areaPops = new int[numAreas];
        for (int i = 0; i < numAreas - 1; i++) {
            double ratio = 0.10 + Math.random() * (0.8 / numAreas); // proportional bounds
            int allocated = (int) (ratio * population);
            if (allocated < 50) allocated = 50;
            areaPops[i] = allocated;
            remainingPop -= allocated;
        }
        areaPops[numAreas - 1] = Math.max(50, remainingPop);

        // Generate demand profiles based on population
        for (int i = 0; i < numAreas; i++) {
            int pop = areaPops[i];
            
            // Randomize severity per area centering on global severity
            String areaSev;
            double multiplier = 1.0;
            double rand = Math.random();

            if (selectedSeverity.equals("High")) {
                areaSev = rand < 0.7 ? "High" : rand < 0.9 ? "Medium" : "Low";
            } else if (selectedSeverity.equals("Medium")) {
                areaSev = rand < 0.2 ? "High" : rand < 0.7 ? "Medium" : "Low";
            } else {
                areaSev = rand < 0.1 ? "High" : rand < 0.3 ? "Medium" : "Low";
            }

            switch (areaSev) {
                case "High": multiplier = 1.25; break;
                case "Medium": multiplier = 1.0; break;
                case "Low": multiplier = 0.75; break;
            }

            // Consumption baseline per person: Food 0.1, Water 0.15, Medicine 0.05, Tents 0.02
            // Add +-15% randomness to make numbers distinct
            int fReq = (int) Math.round(pop * 0.10 * multiplier * (0.85 + Math.random() * 0.3));
            int wReq = (int) Math.round(pop * 0.15 * multiplier * (0.85 + Math.random() * 0.3));
            int mReq = (int) Math.round(pop * 0.05 * multiplier * (0.85 + Math.random() * 0.3));
            int tReq = (int) Math.round(pop * 0.02 * multiplier * (0.85 + Math.random() * 0.3));

            generatedAreas.add(new Area(
                    "A" + (i + 1),
                    "Area " + (i + 1),
                    pop,
                    areaSev,
                    Math.max(5, fReq),
                    Math.max(5, wReq),
                    Math.max(2, mReq),
                    Math.max(1, tReq)
            ));
        }

        // 2. Execute Algorithms
        latestGreedyResult = GreedyAllocator.allocate(generatedAreas, food, water, med, tents);
        latestDPResult = DPAllocator.allocate(generatedAreas, food, water, med, tents);

        // 3. Populate Tables
        greedyTableModel.setRowCount(0);
        dpTableModel.setRowCount(0);

        for (Area area : generatedAreas) {
            String areaId = area.getId();
            
            // Greedy Row
            String greedyStatus = latestGreedyResult.getStatus(areaId).toString();
            if (greedyStatus.equals("FULL")) greedyStatus = "Allocated";
            else if (greedyStatus.equals("PARTIAL")) greedyStatus = "Partially Allocated";
            else greedyStatus = "Not Allocated";

            greedyTableModel.addRow(new Object[]{
                    area.getName(),
                    area.getPriorityScore(),
                    latestGreedyResult.getFoodAllocated(areaId),
                    latestGreedyResult.getWaterAllocated(areaId),
                    latestGreedyResult.getMedicineAllocated(areaId),
                    latestGreedyResult.getTentsAllocated(areaId),
                    greedyStatus
            });

            // DP Row
            String dpStatus = latestDPResult.getStatus(areaId).toString();
            if (dpStatus.equals("FULL")) dpStatus = "Allocated";
            else if (dpStatus.equals("PARTIAL")) dpStatus = "Partially Allocated";
            else dpStatus = "Not Allocated";

            dpTableModel.addRow(new Object[]{
                    area.getName(),
                    area.getPriorityScore(),
                    latestDPResult.getFoodAllocated(areaId),
                    latestDPResult.getWaterAllocated(areaId),
                    latestDPResult.getMedicineAllocated(areaId),
                    latestDPResult.getTentsAllocated(areaId),
                    dpStatus
            });
        }

        // Adjust Table Sizing based on number of rows dynamically
        int tableHeight = Math.min(250, Math.max(70, numAreas * 25 + 30));
        tblGreedy.getParent().getParent().setPreferredSize(new Dimension(850, tableHeight));
        tblDP.getParent().getParent().setPreferredSize(new Dimension(850, tableHeight));
        this.validate();

        // 4. Update Metrics Labels
        updateMetricsDisplay();

        // 5. Enable Export
        btnExportCSV.setEnabled(true);
    }

    private void updateMetricsDisplay() {
        if (latestGreedyResult == null || latestDPResult == null) return;

        double greedyTimeMs = latestGreedyResult.getExecutionTimeNano() / 1000000.0;
        double dpTimeMs = latestDPResult.getExecutionTimeNano() / 1000000.0;

        double greedyMemMb = latestGreedyResult.getMemoryUsedBytes() / (1024.0 * 1024.0);
        double dpMemMb = latestDPResult.getMemoryUsedBytes() / (1024.0 * 1024.0);

        // Find unallocated areas for Greedy
        List<String> greedyUnallocated = new ArrayList<>();
        for (Area area : generatedAreas) {
            if (latestGreedyResult.getStatus(area.getId()) == AllocationResult.Status.NONE) {
                greedyUnallocated.add(area.getName());
            }
        }
        String greedyUnallocatedStr = greedyUnallocated.isEmpty() ? "None" : String.join(", ", greedyUnallocated);

        // Update Greedy Labels
        lblGreedyTime.setText(String.format("Execution Time           : %.2f ms", greedyTimeMs));
        lblGreedyMem.setText(String.format("Memory Usage             : %.2f MB", greedyMemMb));
        lblGreedyOps.setText(String.format("Operations Count         : %d", latestGreedyResult.getOperationsCount()));
        lblGreedyTimeComp.setText("Time Complexity          : O(n log n)");
        lblGreedySpaceComp.setText("Space Complexity         : O(1)");
        lblGreedyUtil.setText(String.format("Resource Utilization     : %.0f%%", latestGreedyResult.getResourceUtilization()));
        lblGreedyUnallocated.setText("Unallocated Areas        : " + greedyUnallocatedStr);

        // Find unallocated areas for DP
        List<String> dpUnallocated = new ArrayList<>();
        for (Area area : generatedAreas) {
            if (latestDPResult.getStatus(area.getId()) == AllocationResult.Status.NONE) {
                dpUnallocated.add(area.getName());
            }
        }
        String dpUnallocatedStr = dpUnallocated.isEmpty() ? "None" : String.join(", ", dpUnallocated);

        // Update DP Labels
        lblDPTime.setText(String.format("Execution Time           : %.2f ms", dpTimeMs));
        lblDPMem.setText(String.format("Memory Usage             : %.2f MB", dpMemMb));
        lblDPOps.setText(String.format("Operations Count         : %d", latestDPResult.getOperationsCount()));
        lblDPTimeComp.setText("Time Complexity          : O(n × W)");
        lblDPSpaceComp.setText("Space Complexity         : O(n × W)");
        lblDPUtil.setText(String.format("Resource Utilization     : %.0f%%", latestDPResult.getResourceUtilization()));
        lblDPUnallocated.setText("Unallocated Areas        : " + dpUnallocatedStr);

        // Performance Comparison Decisions
        String faster = (greedyTimeMs < dpTimeMs) ? "Priority-Based Greedy" : "Dynamic Programming";
        lblFasterAlgo.setText(faster);

        String lowerMem = (greedyMemMb < dpMemMb) ? "Priority-Based Greedy" : "Dynamic Programming";
        lblLowerMem.setText(lowerMem);

        double greedyUtil = latestGreedyResult.getResourceUtilization();
        double dpUtil = latestDPResult.getResourceUtilization();
        
        String betterUtil;
        if (dpUtil > greedyUtil) {
            betterUtil = "Dynamic Programming (0/1 Knapsack)";
        } else if (greedyUtil > dpUtil) {
            betterUtil = "Priority-Based Greedy";
        } else {
            betterUtil = "Tie (Equal Resource Utilization)";
        }
        lblBetterUtil.setText(betterUtil);

        lblGreedyUnallocatedComp.setText(greedyUnallocatedStr);
        lblDPUnallocatedComp.setText(dpUnallocatedStr);

        // Overall Recommendation Text
        String recommendation = String.format(
                "Greedy is recommended for real-time disaster response because it executes significantly faster (%.2f ms vs %.2f ms) with O(1) space.\n" +
                "Dynamic Programming is recommended when achieving the most optimal allocation (utilizing %.0f%% vs %.0f%% resources) is more important than execution speed.",
                greedyTimeMs, dpTimeMs, dpUtil, greedyUtil
        );
        txtOverallRec.setText(recommendation);
    }

    private void exportToCSV() {
        if (latestGreedyResult == null || latestDPResult == null) return;
        
        String dType = (String) cmbDisasterType.getSelectedItem();
        String oSev = rbHigh.isSelected() ? "High" : rbMedium.isSelected() ? "Medium" : "Low";
        int totalPop = getFieldValue(txtTotalPopulation, 0);

        boolean success = CSVExporter.exportToCSV(dType, oSev, totalPop, latestGreedyResult, latestDPResult);
        if (success) {
            JOptionPane.showMessageDialog(this, "Performance metrics successfully appended to results.csv!", "CSV Exported", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to export data to results.csv.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetToDefaults() {
        cmbDisasterType.setSelectedItem("Flood");
        updateDisasterDefaults();

        generatedAreas.clear();
        latestGreedyResult = null;
        latestDPResult = null;

        greedyTableModel.setRowCount(0);
        dpTableModel.setRowCount(0);

        lblGreedyTime.setText("Execution Time           : ---");
        lblGreedyMem.setText("Memory Usage             : ---");
        lblGreedyOps.setText("Operations Count         : ---");
        lblGreedyTimeComp.setText("Time Complexity          : ---");
        lblGreedySpaceComp.setText("Space Complexity         : ---");
        lblGreedyUtil.setText("Resource Utilization     : ---");
        lblGreedyUnallocated.setText("Unallocated Areas        : ---");

        lblDPTime.setText("Execution Time           : ---");
        lblDPMem.setText("Memory Usage             : ---");
        lblDPOps.setText("Operations Count         : ---");
        lblDPTimeComp.setText("Time Complexity          : ---");
        lblDPSpaceComp.setText("Space Complexity         : ---");
        lblDPUtil.setText("Resource Utilization     : ---");
        lblDPUnallocated.setText("Unallocated Areas        : ---");

        lblFasterAlgo.setText("---");
        lblLowerMem.setText("---");
        lblBetterUtil.setText("---");
        lblGreedyUnallocatedComp.setText("---");
        lblDPUnallocatedComp.setText("---");
        txtOverallRec.setText("Run simulation to generate recommendations.");

        btnExportCSV.setEnabled(false);

        // Set standard height for empty tables
        tblGreedy.getParent().getParent().setPreferredSize(new Dimension(850, 100));
        tblDP.getParent().getParent().setPreferredSize(new Dimension(850, 100));
        this.validate();
    }

    private void updateDisasterDefaults() {
        String selected = (String) cmbDisasterType.getSelectedItem();
        if (selected == null) return;

        switch (selected) {
            case "Flood":
                txtNumAreas.setText("5");
                txtTotalPopulation.setText("10000");
                txtFoodAvail.setText("800");
                txtWaterAvail.setText("1000");
                txtMedAvail.setText("300");
                txtTentsAvail.setText("150");
                rbHigh.setSelected(true);
                break;
            case "Earthquake":
                txtNumAreas.setText("6");
                txtTotalPopulation.setText("15000");
                txtFoodAvail.setText("1000");
                txtWaterAvail.setText("1200");
                txtMedAvail.setText("500");
                txtTentsAvail.setText("200");
                rbHigh.setSelected(true);
                break;
            case "Cyclone":
                txtNumAreas.setText("7");
                txtTotalPopulation.setText("12000");
                txtFoodAvail.setText("1000");
                txtWaterAvail.setText("1200");
                txtMedAvail.setText("400");
                txtTentsAvail.setText("200");
                rbHigh.setSelected(true);
                break;
            case "Fire":
                txtNumAreas.setText("3");
                txtTotalPopulation.setText("3000");
                txtFoodAvail.setText("200");
                txtWaterAvail.setText("800");
                txtMedAvail.setText("300");
                txtTentsAvail.setText("50");
                rbMedium.setSelected(true);
                break;
            case "Landslide":
                txtNumAreas.setText("4");
                txtTotalPopulation.setText("5000");
                txtFoodAvail.setText("400");
                txtWaterAvail.setText("500");
                txtMedAvail.setText("200");
                txtTentsAvail.setText("80");
                rbMedium.setSelected(true);
                break;
        }
    }

    // ==========================================
    // SWING COMPONENT CUSTOM STYLING UTILITIES
    // ==========================================

    private JPanel createSectionPanel(String title) {
        JPanel pnl = new JPanel();
        pnl.setLayout(new BoxLayout(pnl, BoxLayout.Y_AXIS));
        pnl.setBackground(PANEL_BG);
        pnl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 1, 1, 1, BORDER_COLOR),
                BorderFactory.createTitledBorder(
                        BorderFactory.createEmptyBorder(10, 15, 10, 15),
                        " " + title + " ",
                        javax.swing.border.TitledBorder.LEFT,
                        javax.swing.border.TitledBorder.TOP,
                        new Font("SansSerif", Font.BOLD, 12),
                        ACCENT_BLUE
                )
        ));
        return pnl;
    }

    private void addGridRow(JPanel grid, GridBagConstraints gbc, int row, String labelText, JComponent component) {
        gbc.gridy = row;
        
        // Label
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0.3;
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(TEXT_LIGHT);
        grid.add(lbl, gbc);

        // Component
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        grid.add(component, gbc);
    }

    private JTextField createNumericTextField(int defaultVal) {
        JTextField tf = new JTextField(String.valueOf(defaultVal));
        styleTextField(tf);
        tf.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyTyped(java.awt.event.KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c) && c != java.awt.event.KeyEvent.VK_BACK_SPACE && c != java.awt.event.KeyEvent.VK_DELETE) {
                    e.consume();
                }
            }
        });
        return tf;
    }

    private int getFieldValue(JTextField tf, int defaultVal) {
        try {
            String text = tf.getText().trim();
            if (text.isEmpty()) return 0;
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }

    private void styleTextField(JTextField txt) {
        txt.setBackground(CARD_BG);
        txt.setForeground(TEXT_LIGHT);
        txt.setCaretColor(TEXT_LIGHT);
        txt.setFont(new Font("SansSerif", Font.PLAIN, 12));
        txt.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
    }

    private void styleComboBox(JComboBox<String> cmb) {
        cmb.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton button = super.createArrowButton();
                button.setBackground(PANEL_BG);
                button.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
                return button;
            }
        });
        cmb.setBackground(CARD_BG);
        cmb.setForeground(TEXT_LIGHT);
        cmb.setFont(new Font("SansSerif", Font.PLAIN, 12));
        cmb.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(2, 5, 2, 5)
        ));

        Object child = cmb.getAccessibleContext().getAccessibleChild(0);
        if (child instanceof javax.swing.plaf.basic.BasicComboPopup) {
            javax.swing.plaf.basic.BasicComboPopup popup = (javax.swing.plaf.basic.BasicComboPopup) child;
            popup.getList().setBackground(CARD_BG);
            popup.getList().setForeground(TEXT_LIGHT);
            popup.getList().setSelectionBackground(ACCENT_BLUE);
            popup.getList().setSelectionForeground(TEXT_LIGHT);
        }
    }

    private void styleRadioButton(JRadioButton rb) {
        rb.setOpaque(false);
        rb.setFont(new Font("SansSerif", Font.PLAIN, 12));
        rb.setForeground(TEXT_LIGHT);
    }

    private JLabel createMetricLabel(String metricName) {
        JLabel lbl = new JLabel(metricName + "           : ---");
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lbl.setForeground(TEXT_LIGHT);
        return lbl;
    }

    private void styleTable(JTable table, JScrollPane scrollPane) {
        table.setBackground(CARD_BG);
        table.setForeground(TEXT_LIGHT);
        table.setGridColor(BORDER_COLOR);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setRowHeight(25);
        table.setSelectionBackground(new Color(55, 65, 81));
        table.setSelectionForeground(TEXT_LIGHT);

        JTableHeader header = table.getTableHeader();
        header.setBackground(PANEL_BG);
        header.setForeground(TEXT_LIGHT);
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));

        DefaultTableCellRenderer leftRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, isSelected, hasFocus, row, col);
                c.setFont(new Font("SansSerif", Font.PLAIN, 12));
                c.setBackground(CARD_BG);
                setHorizontalAlignment(JLabel.LEFT);
                
                if (isSelected) {
                    c.setBackground(new Color(55, 65, 81));
                    c.setForeground(TEXT_LIGHT);
                } else {
                    Object statusObj = tbl.getValueAt(row, 6);
                    String status = (statusObj != null) ? statusObj.toString() : "";
                    if (status.equals("Not Allocated")) {
                        c.setForeground(ACCENT_RED);
                    } else if (status.equals("Partially Allocated")) {
                        c.setForeground(new Color(245, 158, 11)); // soft orange
                    } else {
                        c.setForeground(TEXT_LIGHT);
                    }
                }
                return c;
            }
        };
        table.setDefaultRenderer(Object.class, leftRenderer);

        scrollPane.getViewport().setBackground(CARD_BG);
        scrollPane.setBackground(CARD_BG);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
    }

    // ==========================================
    // MAIN ENTRY POINT
    // ==========================================

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            DisasterReliefApp app = new DisasterReliefApp();
            app.setVisible(true);
        });
    }

    // ==========================================
    // INNER HELPER COMPONENTS
    // ==========================================

    static class GradientHeaderPanel extends JPanel {
        private final Color startColor;
        private final Color endColor;

        public GradientHeaderPanel(Color start, Color end) {
            this.startColor = start;
            this.endColor = end;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            GradientPaint gp = new GradientPaint(0, 0, startColor, getWidth(), getHeight(), endColor);
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    static class ModernButton extends JButton {
        private final Color normalBg;
        private final Color hoverBg;

        public ModernButton(String text, Color normalBg, Color hoverBg) {
            super(text);
            this.normalBg = normalBg;
            this.hoverBg = hoverBg;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setBackground(normalBg);
            setForeground(Color.WHITE);
            setFont(new Font("SansSerif", Font.BOLD, 12));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    if (isEnabled()) setBackground(hoverBg);
                }
                @Override
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    if (isEnabled()) setBackground(normalBg);
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            if (isEnabled()) {
                g2d.setColor(getBackground());
            } else {
                g2d.setColor(new Color(55, 55, 62)); // Disabled background
            }
            g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
            
            FontMetrics fm = g2d.getFontMetrics();
            Rectangle r = fm.getStringBounds(getText(), g2d).getBounds();
            int textX = (getWidth() - r.width) / 2;
            int textY = (getHeight() - r.height) / 2 + fm.getAscent();
            
            if (isEnabled()) {
                g2d.setColor(getForeground());
            } else {
                g2d.setColor(TEXT_MUTED); // Disabled text
            }
            g2d.drawString(getText(), textX, textY);
            g2d.dispose();
        }
    }
}
