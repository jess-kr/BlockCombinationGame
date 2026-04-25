package at.game.blockcombinationgame;


import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ScoreBoardPanel extends JPanel {

    private static final Color BG        = new Color(15, 15, 30);
    private static final Color HEADER_BG = new Color(30, 30, 60);
    private static final Color ROW_ODD   = new Color(20, 20, 45);
    private static final Color ROW_EVEN  = new Color(25, 25, 55);
    private static final Color GOLD      = new Color(255, 215, 0);
    private static final Color CYAN      = new Color(0, 230, 230);
    private static final Color WHITE     = Color.WHITE;

    public ScoreBoardPanel(JDBC db) {
        setLayout(new BorderLayout(0, 12));
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Title
        JLabel title = new JLabel("TOP SCORES", SwingConstants.CENTER);
        title.setFont(new Font("Monospaced", Font.BOLD, 22));
        title.setForeground(GOLD);
        add(title, BorderLayout.NORTH);

        // Table
        String[] columns = { "#", "Name", "Score", "Level", "Lines" };
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        List<ScoreEntry> scores = db.getTopScoresList(10);
        int rank = 1;
        for (ScoreEntry e : scores) {
            model.addRow(new Object[]{ rank++, e.name(), e.score(), e.level(), e.lines() });
        }

        JTable table = new JTable(model);
        table.setBackground(ROW_ODD);
        table.setForeground(WHITE);
        table.setFont(new Font("Monospaced", Font.PLAIN, 14));
        table.setRowHeight(28);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFocusable(false);
        table.setSelectionBackground(new Color(50, 50, 100));

        // Header styling
        table.getTableHeader().setBackground(HEADER_BG);
        table.getTableHeader().setForeground(CYAN);
        table.getTableHeader().setFont(new Font("Monospaced", Font.BOLD, 14));
        table.getTableHeader().setReorderingAllowed(false);

        // Column widths
        int[] widths = { 30, 120, 90, 60, 60 };
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        // Alternating row colors + gold #1
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setHorizontalAlignment(col == 1 ? LEFT : CENTER);
                setBackground(row % 2 == 0 ? ROW_EVEN : ROW_ODD);
                setForeground(row == 0 ? GOLD : WHITE);
                setFont(new Font("Monospaced", row == 0 ? Font.BOLD : Font.PLAIN, 14));
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 120)));
        scroll.getViewport().setBackground(BG);
        add(scroll, BorderLayout.CENTER);
    }
}