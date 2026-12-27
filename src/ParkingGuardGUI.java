/*
 * SKJ2023 Data Structures Group Mini-Project (CLO3)
 * Topic T15: Faculty Car Park Guard Post (Parking Entry & Exit System)
 * Group 10 - Author (Slot 5 - GUI, File I/O & Benchmark):
 * Muhammad Farid Naufal bin Fadhlullah (1250493)
 */

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Lightweight Java Swing GUI for the T15 Faculty Car Park Guard Post.
 * Uses composition (holds JFrame) to stay free of Swing serialization and this-escape warnings.
 */
public class ParkingGuardGUI {

    private static final Path DEFAULT_DATASET_PATH = Paths.get("data", "faculty_parking_dataset.csv");
    private static final Path DEFAULT_REPORT_PATH = Paths.get("data", "parking_status_report.txt");

    private static final Color OVERSTAY_BG = new Color(255, 224, 224);
    private static final Color OVERSTAY_FG = new Color(170, 0, 0);
    private static final Color HEADER_BG = new Color(28, 53, 94);
    private static final Color STATUS_OK_FG = new Color(18, 107, 46);
    private static final Color STATUS_ERR_FG = new Color(170, 0, 0);

    private final JFrame frame;
    private final ParkingLotManager manager;

    private JLabel metricsLabel;
    private JLabel statusLabel;
    private JTextField plateField;
    private JTextField nameField;
    private JTextField phoneField;
    private JTextField blockField;

    private DefaultTableModel parkedTableModel;
    private JTable parkedTable;
    private DefaultListModel<String> queueListModel;
    private DefaultListModel<String> stackListModel;
    private JTextArea logArea;

    public ParkingGuardGUI() {
        this(true);
    }

    public ParkingGuardGUI(boolean autoLoadDemo) {
        this.frame = new JFrame("T15 - USIM Faculty Car Park Guard Post (Parking Entry & Exit System)");
        this.manager = new ParkingLotManager();

        buildUI();

        if (autoLoadDemo) {
            loadDatasetSilently(12);
        }
        refreshViews();
    }

    private void buildUI() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(1100, 780));
        frame.setSize(1180, 820);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout(8, 8));

        // 1. Top Banner (stacked vertically so title & metrics NEVER overlap or clip)
        JPanel topContainer = new JPanel(new BorderLayout());

        JPanel banner = new JPanel(new BorderLayout(0, 4));
        banner.setBackground(HEADER_BG);
        banner.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        JLabel titleLabel = new JLabel("T15  |  USIM Faculty Car Park Guard Post - Parking Entry & Exit System");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));

        metricsLabel = new JLabel();
        metricsLabel.setForeground(new Color(225, 236, 255));
        metricsLabel.setFont(new Font("Monospaced", Font.BOLD, 12));

        banner.add(titleLabel, BorderLayout.NORTH);
        banner.add(metricsLabel, BorderLayout.SOUTH);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        toolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(210, 215, 224)));

        JButton btnPlus30 = new JButton("+30 Min (Clock)");
        JButton btnLoad12 = new JButton("Load Demo (12)");
        JButton btnLoad35 = new JButton("Load Full (35)");
        JButton btnSave = new JButton("Save Report");
        JButton btnReset = new JButton("Reset");

        btnPlus30.addActionListener(e -> {
            ParkingLotManager.ActionResult res = manager.advanceClock(30);
            setStatus(res.message, res.success);
            refreshViews();
        });
        btnLoad12.addActionListener(e -> loadDatasetWithDialog(12));
        btnLoad35.addActionListener(e -> loadDatasetWithDialog(0));
        btnSave.addActionListener(e -> saveReportWithDialog());
        btnReset.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                    frame,
                    "Clear all parked cars, waiting queue, and undo history?",
                    "Confirm Reset",
                    JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                manager.reset(ParkingLotManager.DEFAULT_START_MINUTE);
                setStatus("System reset. Ready for new entries.", true);
                refreshViews();
            }
        });

        toolbar.add(btnPlus30);
        toolbar.add(btnLoad12);
        toolbar.add(btnLoad35);
        toolbar.add(btnSave);
        toolbar.add(btnReset);

        topContainer.add(banner, BorderLayout.NORTH);
        topContainer.add(toolbar, BorderLayout.CENTER);

        // 2. Vehicle Entry / Action Bar (2 clean rows so NO button or field ever clips)
        JPanel inputPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Guard Post Input (Unique Key: Plate No.)"));

        JPanel fieldsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        plateField = new JTextField(10);
        nameField = new JTextField(16);
        phoneField = new JTextField(12);
        blockField = new JTextField(14);

        fieldsRow.add(new JLabel("Plate:"));
        fieldsRow.add(plateField);
        fieldsRow.add(new JLabel("Driver Name:"));
        fieldsRow.add(nameField);
        fieldsRow.add(new JLabel("Phone:"));
        fieldsRow.add(phoneField);
        fieldsRow.add(new JLabel("Block / Purpose:"));
        fieldsRow.add(blockField);

        JPanel actionsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnEntry = new JButton("Car Entry");
        JButton btnSearch = new JButton("Search Plate");
        JButton btnUndo = new JButton("Undo Last Action (Stack)");
        btnUndo.setFont(btnUndo.getFont().deriveFont(Font.BOLD));

        statusLabel = new JLabel("Ready.");
        statusLabel.setForeground(STATUS_OK_FG);
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));

        btnEntry.addActionListener(e -> handleEntry());
        btnSearch.addActionListener(e -> handleSearch());
        btnUndo.addActionListener(e -> handleUndo());

        actionsRow.add(btnEntry);
        actionsRow.add(btnSearch);
        actionsRow.add(btnUndo);
        actionsRow.add(new JLabel("   |   "));
        actionsRow.add(statusLabel);

        inputPanel.add(fieldsRow);
        inputPanel.add(actionsRow);

        topContainer.add(inputPanel, BorderLayout.SOUTH);
        frame.add(topContainer, BorderLayout.NORTH);

        // 3. Center Table (ParkedVehicleBST In-Order)
        String[] columns = {
                "Plate No.", "Driver Name", "Phone", "Faculty Block / Purpose",
                "Entry Time", "Time Status", "Fine (RM)"
        };
        parkedTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        parkedTable = new JTable(parkedTableModel);
        parkedTable.setRowHeight(24);
        parkedTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        parkedTable.getTableHeader().setReorderingAllowed(false);

        int[] colWidths = {95, 220, 125, 155, 85, 145, 85};
        for (int i = 0; i < colWidths.length; i++) {
            parkedTable.getColumnModel().getColumn(i).setPreferredWidth(colWidths[i]);
        }

        // Fixed renderer: explicitly sets font & colors for BOTH selected and unselected rows
        parkedTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                Object fineVal = table.getValueAt(row, 6);
                boolean isOverstay = fineVal != null && fineVal.toString().contains("50");

                c.setFont(table.getFont().deriveFont(isOverstay ? Font.BOLD : Font.PLAIN));
                if (isSelected) {
                    c.setBackground(table.getSelectionBackground());
                    c.setForeground(table.getSelectionForeground());
                } else if (isOverstay) {
                    c.setBackground(OVERSTAY_BG);
                    c.setForeground(OVERSTAY_FG);
                } else {
                    c.setBackground(Color.WHITE);
                    c.setForeground(Color.DARK_GRAY);
                }
                return c;
            }
        });

        JPanel tableActionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        JLabel legend = new JLabel("Red row = Overstay > 1 hour (RM50 fine)   |");
        legend.setForeground(OVERSTAY_FG);
        legend.setFont(new Font("SansSerif", Font.BOLD, 12));

        JButton btnEditSelected = new JButton("Edit Selected");
        JButton btnExitSelected = new JButton("Exit / Delete Selected");

        btnEditSelected.addActionListener(e -> handleEditSelected());
        btnExitSelected.addActionListener(e -> handleExitSelected());

        tableActionBar.add(legend);
        tableActionBar.add(btnEditSelected);
        tableActionBar.add(btnExitSelected);

        JPanel centerPanel = new JPanel(new BorderLayout(4, 4));
        centerPanel.setBorder(BorderFactory.createTitledBorder(
                "Parked Vehicles - Custom BST In-Order Traversal (Max N = 10 Slots)"));
        centerPanel.add(new JScrollPane(parkedTable), BorderLayout.CENTER);
        centerPanel.add(tableActionBar, BorderLayout.SOUTH);

        frame.add(centerPanel, BorderLayout.CENTER);

        // 4. Bottom 3-Panel Live Data Structure Inspector
        JPanel bottomPanel = new JPanel(new GridLayout(1, 3, 8, 8));
        bottomPanel.setPreferredSize(new Dimension(0, 180));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));

        queueListModel = new DefaultListModel<>();
        JList<String> queueList = new JList<>(queueListModel);
        queueList.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JPanel queuePanel = new JPanel(new BorderLayout());
        queuePanel.setBorder(BorderFactory.createTitledBorder("Waiting Gate Queue - FIFO (FRONT -> REAR)"));
        queuePanel.add(new JScrollPane(queueList), BorderLayout.CENTER);

        stackListModel = new DefaultListModel<>();
        JList<String> stackList = new JList<>(stackListModel);
        stackList.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JPanel stackPanel = new JPanel(new BorderLayout());
        stackPanel.setBorder(BorderFactory.createTitledBorder("Gate Undo Stack - LIFO (TOP -> BOTTOM)"));
        stackPanel.add(new JScrollPane(stackList), BorderLayout.CENTER);

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setBorder(BorderFactory.createTitledBorder("Live Activity Log"));
        logPanel.add(new JScrollPane(logArea), BorderLayout.CENTER);

        bottomPanel.add(queuePanel);
        bottomPanel.add(stackPanel);
        bottomPanel.add(logPanel);

        frame.add(bottomPanel, BorderLayout.SOUTH);
    }

    private void setStatus(String message, boolean ok) {
        String shortMsg = message.length() > 90 ? message.substring(0, 87) + "..." : message;
        statusLabel.setText(shortMsg);
        statusLabel.setForeground(ok ? STATUS_OK_FG : STATUS_ERR_FG);
    }

    private void handleEntry() {
        ParkingLotManager.ActionResult res = manager.enterVehicle(
                plateField.getText(), nameField.getText(), phoneField.getText(), blockField.getText(), null
        );
        setStatus(res.message, res.success);
        if (res.success) {
            plateField.setText("");
            nameField.setText("");
            phoneField.setText("");
            blockField.setText("");
        } else {
            JOptionPane.showMessageDialog(frame, res.message, "Entry Rejected", JOptionPane.WARNING_MESSAGE);
        }
        refreshViews();
    }

    private void handleSearch() {
        String plate = plateField.getText();
        if (plate.trim().isEmpty()) {
            plate = JOptionPane.showInputDialog(frame, "Enter plate number to search:", "Search Vehicle", JOptionPane.PLAIN_MESSAGE);
            if (plate == null) {
                return;
            }
        }
        ParkingLotManager.ActionResult res = manager.searchVehicle(plate);
        setStatus(res.message, res.success);
        JOptionPane.showMessageDialog(
                frame,
                res.message,
                res.success ? "Vehicle Found" : "Not Found",
                res.success ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE
        );
        refreshViews();
    }

    private void handleUndo() {
        ParkingLotManager.ActionResult res = manager.undoLastAction();
        setStatus(res.message, res.success);
        JOptionPane.showMessageDialog(
                frame,
                res.message,
                res.success ? "Undo Complete" : "Undo Unavailable",
                res.success ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE
        );
        refreshViews();
    }

    private void handleEditSelected() {
        int row = parkedTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(frame, "Please select a parked vehicle row to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String plate = parkedTable.getValueAt(row, 0).toString();
        String oldName = parkedTable.getValueAt(row, 1).toString();
        String oldPhone = parkedTable.getValueAt(row, 2).toString();
        String oldBlock = parkedTable.getValueAt(row, 3).toString();

        JTextField editName = new JTextField(oldName, 18);
        JTextField editPhone = new JTextField(oldPhone, 18);
        JTextField editBlock = new JTextField(oldBlock, 18);

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Plate (Key):"));
        form.add(new JLabel(plate));
        form.add(new JLabel("Driver Name:"));
        form.add(editName);
        form.add(new JLabel("Phone:"));
        form.add(editPhone);
        form.add(new JLabel("Faculty Block / Purpose:"));
        form.add(editBlock);

        int confirm = JOptionPane.showConfirmDialog(
                frame, form, "Confirm Edit - " + plate, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (confirm != JOptionPane.OK_OPTION) {
            return;
        }

        ParkingLotManager.ActionResult res = manager.editVehicle(
                plate, editName.getText(), editPhone.getText(), editBlock.getText()
        );
        setStatus(res.message, res.success);
        if (!res.success) {
            JOptionPane.showMessageDialog(frame, res.message, "Edit Failed", JOptionPane.WARNING_MESSAGE);
        }
        refreshViews();
    }

    private void handleExitSelected() {
        int row = parkedTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(frame, "Please select a parked vehicle row to exit/delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String plate = parkedTable.getValueAt(row, 0).toString();
        String fine = parkedTable.getValueAt(row, 6).toString();

        int confirm = JOptionPane.showConfirmDialog(
                frame,
                "Confirm EXIT / DELETE for vehicle " + plate + " (Fine: " + fine + ")?\n"
                        + "If cars are waiting in the Queue, the FRONT vehicle will be auto-admitted.",
                "Confirm Exit / Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        ParkingLotManager.ActionResult res = manager.exitOrDeleteVehicle(plate);
        setStatus(res.message, res.success);
        JOptionPane.showMessageDialog(
                frame,
                res.message,
                res.success ? "Exit Recorded" : "Exit Failed",
                res.success ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE
        );
        refreshViews();
    }

    private void loadDatasetSilently(int limit) {
        try {
            manager.reset(ParkingLotManager.DEFAULT_START_MINUTE);
            DatasetLoader.LoadSummary summary = DatasetLoader.loadFromCsv(manager, DEFAULT_DATASET_PATH, limit);
            setStatus("Loaded demo dataset: " + summary.loadedParked + " parked, "
                    + summary.loadedQueued + " waiting.", true);
        } catch (IOException ex) {
            manager.appendLog("Auto-load skipped: " + ex.getMessage());
            setStatus("Auto-load failed: " + ex.getMessage(), false);
        }
    }

    private void loadDatasetWithDialog(int limit) {
        try {
            manager.reset(ParkingLotManager.DEFAULT_START_MINUTE);
            DatasetLoader.LoadSummary summary = DatasetLoader.loadFromCsv(manager, DEFAULT_DATASET_PATH, limit);
            setStatus("CSV loaded: " + summary.loadedParked + " parked, "
                    + summary.loadedQueued + " queued, " + summary.rejectedFullOrDup + " rejected.", true);
            refreshViews();
            JOptionPane.showMessageDialog(
                    frame,
                    "Loaded " + DEFAULT_DATASET_PATH.getFileName() + ":\n" + summary,
                    "Dataset Loaded",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException ex) {
            setStatus("File error: " + ex.getMessage(), false);
            JOptionPane.showMessageDialog(frame, "Failed to load dataset:\n" + ex.getMessage(),
                    "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveReportWithDialog() {
        try {
            DatasetLoader.saveStatusReport(manager, DEFAULT_REPORT_PATH);
            setStatus("Report saved to " + DEFAULT_REPORT_PATH.getFileName(), true);
            refreshViews();
            JOptionPane.showMessageDialog(
                    frame,
                    "Status report saved to:\n" + DEFAULT_REPORT_PATH.toAbsolutePath(),
                    "Report Saved",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException ex) {
            setStatus("Save error: " + ex.getMessage(), false);
            JOptionPane.showMessageDialog(frame, "Failed to save report:\n" + ex.getMessage(),
                    "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshViews() {
        int now = manager.getCurrentMinute();
        int overstays = manager.getOverstayVehicles().size();

        metricsLabel.setText(String.format(
                "Parked: %d/%d  |  Waiting: %d/%d  |  Overstay (>1 hr): %d  |  Undo Stack: %d  |  Clock: %s",
                manager.getParkedCount(), manager.getMaxParkedCapacity(),
                manager.getWaitingCount(), manager.getWaitingCapacity(),
                overstays, manager.getUndoStackSize(), manager.getCurrentTimeFormatted()
        ));

        parkedTableModel.setRowCount(0);
        for (VehicleRecord v : manager.getParkedVehiclesSorted()) {
            parkedTableModel.addRow(new Object[]{
                    v.getPlateNumber(),
                    v.getDriverName(),
                    v.getPhoneNumber(),
                    v.getFacultyBlock(),
                    v.getEntryTimeFormatted(),
                    v.getStatusText(now),
                    "RM" + v.getFineRM(now)
            });
        }

        queueListModel.clear();
        List<VehicleRecord> waiting = manager.getWaitingVehicles();
        if (waiting.isEmpty()) {
            queueListModel.addElement("(Queue is empty)");
        } else {
            for (int i = 0; i < waiting.size(); i++) {
                String tag = (i == 0) ? "[FRONT] " : (i == waiting.size() - 1 ? "[REAR]  " : "        ");
                VehicleRecord v = waiting.get(i);
                queueListModel.addElement(tag + (i + 1) + ". " + v.getPlateNumber() + " - " + v.getDriverName());
            }
        }

        stackListModel.clear();
        List<GateAction> actions = manager.getUndoHistory();
        if (actions.isEmpty()) {
            stackListModel.addElement("(Undo Stack is empty)");
        } else {
            for (int i = 0; i < actions.size(); i++) {
                String tag = (i == 0) ? "[TOP] " : "      ";
                stackListModel.addElement(tag + actions.get(i).toString());
            }
        }

        StringBuilder sb = new StringBuilder();
        for (String line : manager.getActivityLog()) {
            sb.append(line).append('\n');
        }
        logArea.setText(sb.toString());
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    private void exportScreenshot(Path outPath) throws IOException {
        Path parent = outPath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        frame.addNotify();
        frame.setSize(1180, 820);
        frame.validate();
        Container content = frame.getContentPane();
        layoutRecursive(content);

        int w = content.getWidth();
        int h = content.getHeight();
        if (w <= 0 || h <= 0) {
            w = 1180;
            h = 800;
            content.setSize(w, h);
            layoutRecursive(content);
        }

        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setColor(content.getBackground());
        g2.fillRect(0, 0, w, h);
        content.printAll(g2);
        g2.dispose();

        ImageIO.write(img, "png", outPath.toFile());
    }

    private void layoutRecursive(Component comp) {
        if (comp instanceof Container) {
            Container c = (Container) comp;
            c.doLayout();
            for (Component child : c.getComponents()) {
                layoutRecursive(child);
            }
        }
    }

    public static void main(String[] args) {
        boolean smokeTest = args.length > 0 && "--smoke-test".equals(args[0]);
        String screenshotPath = (args.length >= 2 && "--screenshot".equals(args[0])) ? args[1] : null;

        if ((smokeTest || screenshotPath != null) && GraphicsEnvironment.isHeadless()) {
            ParkingLotManager m = new ParkingLotManager();
            try {
                DatasetLoader.loadFromCsv(m, DEFAULT_DATASET_PATH, 12);
                System.out.println("HEADLESS SMOKE TEST OK: parked=" + m.getParkedCount()
                        + ", overstays=" + m.getOverstayVehicles().size()
                        + ", queue=" + m.getWaitingCount()
                        + ", stack=" + m.getUndoStackSize());
                return;
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        }

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing Look and Feel
        }

        SwingUtilities.invokeLater(() -> {
            ParkingGuardGUI gui = new ParkingGuardGUI(true);
            if (screenshotPath != null) {
                try {
                    gui.exportScreenshot(Paths.get(screenshotPath));
                    System.out.println("SCREENSHOT SAVED: " + screenshotPath);
                } catch (IOException ex) {
                    System.err.println("SCREENSHOT FAILED: " + ex.getMessage());
                    gui.frame.dispose();
                    System.exit(1);
                }
                gui.frame.dispose();
                System.exit(0);
            }
            if (smokeTest) {
                int rows = gui.parkedTableModel.getRowCount();
                int overstays = gui.manager.getOverstayVehicles().size();
                int queue = gui.manager.getWaitingCount();
                int stack = gui.manager.getUndoStackSize();
                gui.frame.dispose();
                if (rows != 10 || overstays != 3 || queue != 2 || stack != 10) {
                    System.err.println("GUI SMOKE TEST FAILED: rows=" + rows
                            + " overstays=" + overstays + " queue=" + queue + " stack=" + stack);
                    System.exit(1);
                }
                System.out.println("GUI SMOKE TEST PASS: rows=" + rows
                        + ", overstays=" + overstays + ", queue=" + queue + ", stack=" + stack);
                System.exit(0);
            }
            gui.frame.setVisible(true);
        });
    }
}
