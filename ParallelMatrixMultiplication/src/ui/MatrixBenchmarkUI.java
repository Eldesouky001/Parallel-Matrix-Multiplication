package ui;

import benchmark.BenchmarkResult;
import benchmark.BenchmarkRunner;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class MatrixBenchmarkUI extends JFrame {

    // Palette
    private static final Color BG_MAIN = new Color(248, 250, 252);       // #F8FAFC
    private static final Color BG_CARD = Color.WHITE;                    // #FFFFFF
    private static final Color BORDER_COLOR = new Color(226, 232, 240);  // #E2E8F0
    private static final Color PRIMARY = new Color(37, 99, 235);         // #2563EB
    private static final Color PRIMARY_HOVER = new Color(29, 78, 216);   // #1D4ED8
    private static final Color SECONDARY_BG = new Color(241, 245, 249);  // #F1F5F9
    private static final Color SECONDARY_HOVER = new Color(226, 232, 240);
    private static final Color TEXT_DARK = new Color(15, 23, 42);        // #0F172A
    private static final Color TEXT_MUTED = new Color(100, 116, 139);    // #64748B
    private static final Color ROW_ALT = new Color(248, 250, 252);
    private static final Color ROW_SELECT = new Color(219, 234, 254);    // #DBEAFE
    private static final Color SUCCESS_TEXT = new Color(22, 163, 74);    // #16A34A

    // Fonts
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 20);
    private static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 12);
    private static final Font FONT_INPUT = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_TABLE = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_TABLE_HEADER = new Font("Segoe UI", Font.BOLD, 12);

    private final JTextField rowsAField = createStyledTextField("400");
    private final JTextField colsAField = createStyledTextField("400");
    private final JTextField rowsBField = createStyledTextField("400");
    private final JTextField colsBField = createStyledTextField("400");
    private final JTextField thresholdField = createStyledTextField("16");
    private final JTextField threadsField = createStyledTextField("1, 2, 4");
    private final JTextField runsField = createStyledTextField("5");

    private final RoundedButton runButton = new RoundedButton("Run Benchmark", PRIMARY, PRIMARY_HOVER, Color.WHITE);
    private final RoundedButton clearButton = new RoundedButton("Clear Table", SECONDARY_BG, SECONDARY_HOVER, TEXT_DARK);

    private final JLabel statusLabel = new JLabel("Ready");
    private final JProgressBar progressBar = new JProgressBar();
    private final DefaultTableModel tableModel;

    public MatrixBenchmarkUI() {
        super("Matrix Multiplication Benchmark");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(960, 600);
        setMinimumSize(new Dimension(820, 500));
        setLocationRelativeTo(null);

        JPanel rootPanel = new JPanel(new BorderLayout(0, 16));
        rootPanel.setBackground(BG_MAIN);
        rootPanel.setBorder(BorderFactory.createEmptyBorder(20, 24, 16, 24));
        setContentPane(rootPanel);

        // --- TOP SECTION (Header + Controls Card) ---
        JPanel topWrapper = new JPanel();
        topWrapper.setLayout(new BoxLayout(topWrapper, BoxLayout.Y_AXIS));
        topWrapper.setOpaque(false);

        topWrapper.add(createHeaderPanel());
        topWrapper.add(Box.createVerticalStrut(14));
        topWrapper.add(createControlsCard());

        rootPanel.add(topWrapper, BorderLayout.NORTH);

        // --- CENTER SECTION (Table Card) ---
        String[] columns = {
            "Algorithm", "Dimensions", "Threads", "Threshold", " Avg Time (ms)", "Speedup"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = createStyledTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        scrollPane.getViewport().setBackground(BG_CARD);

        rootPanel.add(scrollPane, BorderLayout.CENTER);

        // --- BOTTOM SECTION (Status Bar + Progress) ---
        rootPanel.add(createStatusPanel(), BorderLayout.SOUTH);

        // Listeners
        runButton.addActionListener(e -> startBenchmark());
        clearButton.addActionListener(e -> {
            tableModel.setRowCount(0);
            statusLabel.setText("Table cleared");
        });
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("Matrix Multiplication Benchmark");
        title.setFont(FONT_TITLE);
        title.setForeground(TEXT_DARK);

        JLabel subtitle = new JLabel("Compare single-threaded and multi-threaded performance across matrix dimensions");
        subtitle.setFont(FONT_SUBTITLE);
        subtitle.setForeground(TEXT_MUTED);

        header.add(title);
        header.add(Box.createVerticalStrut(2));
        header.add(subtitle);
        return header;
    }

    private JPanel createControlsCard() {
        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBackground(BG_CARD);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)
        ));

        // Inputs Grid (7 columns nicely aligned)
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        addLabeledField(grid, gbc, 0, "Rows A", rowsAField);
        addLabeledField(grid, gbc, 1, "Cols A", colsAField);
        addLabeledField(grid, gbc, 2, "Rows B", rowsBField);
        addLabeledField(grid, gbc, 3, "Cols B", colsBField);
        addLabeledField(grid, gbc, 4, "Threshold", thresholdField);
        addLabeledField(grid, gbc, 5, "Threads (e.g. 1, 2, 4)", threadsField);
        addLabeledField(grid, gbc, 6, "Runs", runsField);

        // Action Buttons Row
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(clearButton);
        actions.add(runButton);

        card.add(grid, BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private void addLabeledField(JPanel panel, GridBagConstraints gbc, int col, String labelText, JTextField field) {
        int rightPad = (col == 6) ? 0 : 12;

        gbc.gridx = col;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 5, rightPad);
        JLabel label = new JLabel(labelText);
        label.setFont(FONT_LABEL);
        label.setForeground(TEXT_MUTED);
        panel.add(label, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 0, rightPad);
        panel.add(field, gbc);
    }

    private JTextField createStyledTextField(String initialText) {
        JTextField field = new JTextField(initialText);
        field.setFont(FONT_INPUT);
        field.setForeground(TEXT_DARK);
        field.setBackground(Color.WHITE);
        field.setPreferredSize(new Dimension(110, 34));

        Border normalBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)
        );
        Border focusBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY, 2),
                BorderFactory.createEmptyBorder(3, 9, 3, 9)
        );

        field.setBorder(normalBorder);
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(focusBorder);
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(normalBorder);
            }
        });
        return field;
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(FONT_TABLE);
        table.setForeground(TEXT_DARK);
        table.setRowHeight(34);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(BORDER_COLOR);
        table.setSelectionBackground(ROW_SELECT);
        table.setSelectionForeground(TEXT_DARK);
        table.setFillsViewportHeight(true);
        table.setIntercellSpacing(new Dimension(0, 1));

        // Header styling
        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_TABLE_HEADER);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 38));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                lbl.setBackground(SECONDARY_BG);
                lbl.setForeground(TEXT_MUTED);
                lbl.setFont(FONT_TABLE_HEADER);
                lbl.setHorizontalAlignment(col >= 2 ? SwingConstants.CENTER : SwingConstants.LEFT);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)
                ));
                return lbl;
            }
        });

        // Cell renderer (zebra striping + alignment + green speedup)
        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                lbl.setHorizontalAlignment(col >= 2 ? SwingConstants.CENTER : SwingConstants.LEFT);

                if (!isSelected) {
                    lbl.setBackground(row % 2 == 0 ? BG_CARD : ROW_ALT);
                }

                // Highlight algorithm name & speedup
                if (col == 0) {
                    lbl.setFont(FONT_TABLE.deriveFont(Font.BOLD));
                    lbl.setForeground(TEXT_DARK);
                } else if (col == 5 && value != null) {
                    lbl.setFont(FONT_TABLE.deriveFont(Font.BOLD));
                    String text = value.toString().replace("x", "").trim();
                    try {
                        double sp = Double.parseDouble(text);
                        lbl.setForeground(sp > 1.05 ? SUCCESS_TEXT : TEXT_DARK);
                    } catch (NumberFormatException ignored) {
                        lbl.setForeground(TEXT_DARK);
                    }
                } else {
                    lbl.setFont(FONT_TABLE);
                    lbl.setForeground(TEXT_DARK);
                }
                return lbl;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }

        // Better column proportions
        table.getColumnModel().getColumn(0).setPreferredWidth(210);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(90);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(120);
        table.getColumnModel().getColumn(5).setPreferredWidth(110);

        return table;
    }

    private JPanel createStatusPanel() {
        JPanel statusPanel = new JPanel(new BorderLayout(12, 0));
        statusPanel.setOpaque(false);

        statusLabel.setFont(FONT_SUBTITLE);
        statusLabel.setForeground(TEXT_MUTED);

        progressBar.setIndeterminate(true);
        progressBar.setVisible(false);
        progressBar.setPreferredSize(new Dimension(180, 14));

        statusPanel.add(statusLabel, BorderLayout.WEST);
        statusPanel.add(progressBar, BorderLayout.EAST);
        return statusPanel;
    }

    private void startBenchmark() {
        try {
            int rowsA = Integer.parseInt(rowsAField.getText().trim());
            int colsA = Integer.parseInt(colsAField.getText().trim());
            int rowsB = Integer.parseInt(rowsBField.getText().trim());
            int colsB = Integer.parseInt(colsBField.getText().trim());
            int threshold = Integer.parseInt(thresholdField.getText().trim());
            int runs = Integer.parseInt(runsField.getText().trim());
            int[] threads = parseThreads(threadsField.getText().trim());

            if (rowsA <= 0 || colsA <= 0 || rowsB <= 0 || colsB <= 0 || threshold <= 0 || runs <= 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "All numeric parameters must be greater than 0.",
                        "Invalid Input",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            if (colsA != rowsB) {
                JOptionPane.showMessageDialog(
                        this,
                        "Invalid Matrix Multiplication!\n"
                        + "Columns of A must equal Rows of B.\n\n"
                        + "Matrix A: " + rowsA + " x " + colsA + "\n"
                        + "Matrix B: " + rowsB + " x " + colsB,
                        "Incompatible Matrix Dimensions",
                        JOptionPane.ERROR_MESSAGE
                );
                statusLabel.setText("Invalid matrix dimensions");
                return;
            }

            setRunningState(true);

            SwingWorker<List<BenchmarkResult>, Void> worker = new SwingWorker<>() {
                @Override
                protected List<BenchmarkResult> doInBackground() {
                    BenchmarkRunner runner = new BenchmarkRunner(2, runs);
                    return runner.runSuite(rowsA, colsA, colsB, threshold, threads, 1L, 2L);
                }

                @Override
                protected void done() {
                    try {
                        List<BenchmarkResult> results = get();
                        for (BenchmarkResult r : results) {
                            String thresholdText = r.getThreshold() > 0
                                    ? String.valueOf(r.getThreshold())
                                    : "-";
                            tableModel.addRow(new Object[]{
                                r.getAlgorithmName(),
                                r.getDimensionsLabel(),
                                r.getThreads(),
                                thresholdText,
                                String.format(Locale.US, "%.2f", r.getExecutionTimeMs()),
                                String.format(Locale.US, "%.2fx", r.getSpeedup())
                            });
                        }
                        statusLabel.setText("Benchmark completed (" + results.size() + " rows added)");
                    } catch (Exception ex) {
                        statusLabel.setText("Error during benchmark");
                        JOptionPane.showMessageDialog(
                                MatrixBenchmarkUI.this,
                                ex.getMessage(),
                                "Execution Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    } finally {
                        setRunningState(false);
                    }
                }
            };

            worker.execute();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter valid integers for dimensions, threshold, runs, and threads.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void setRunningState(boolean running) {
        runButton.setEnabled(!running);
        clearButton.setEnabled(!running);
        rowsAField.setEnabled(!running);
        colsAField.setEnabled(!running);
        rowsBField.setEnabled(!running);
        colsBField.setEnabled(!running);
        thresholdField.setEnabled(!running);
        threadsField.setEnabled(!running);
        runsField.setEnabled(!running);
        progressBar.setVisible(running);
        if (running) {
            statusLabel.setText("Running benchmark... Please wait");
        }
    }

    private int[] parseThreads(String raw) {
        if (raw.isEmpty()) {
            throw new NumberFormatException("Empty threads input");
        }
        String[] parts = raw.split(",");
        List<Integer> parsed = new ArrayList<>();
        for (String part : parts) {
            int val = Integer.parseInt(part.trim());
            if (val <= 0) {
                throw new NumberFormatException("Thread count must be positive");
            }
            parsed.add(val);
        }
        return parsed.stream().mapToInt(Integer::intValue).toArray();
    }

    // Custom modern rounded button (looks identical on Windows, macOS, and Linux)
    private static class RoundedButton extends JButton {
        private final Color normalBg;
        private final Color hoverBg;
        private boolean hovered = false;

        public RoundedButton(String text, Color normalBg, Color hoverBg, Color textColor) {
            super(text);
            this.normalBg = normalBg;
            this.hoverBg = hoverBg;
            setFont(FONT_BUTTON);
            setForeground(textColor);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(145, 36));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (isEnabled()) {
                        hovered = true;
                        repaint();
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (!isEnabled()) {
                g2.setColor(new Color(203, 213, 225));
            } else if (hovered) {
                g2.setColor(hoverBg);
            } else {
                g2.setColor(normalBg);
            }

            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new MatrixBenchmarkUI().setVisible(true));
    }
}