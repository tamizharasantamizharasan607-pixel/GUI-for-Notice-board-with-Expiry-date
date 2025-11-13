import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

public class NoticeBoardGUI extends JFrame {
    private ArrayList<Notice> notices = new ArrayList<>();
    private DefaultListModel<Notice> listModel = new DefaultListModel<>();
    private JList<Notice> noticeList = new JList<>(listModel);
    private JTextArea contentArea = new JTextArea(15, 35);

    public NoticeBoardGUI() {
        setTitle("📋 Notice Board Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(15, 15));
        getContentPane().setBackground(new Color(240, 245, 255));

        // Header Panel
        JLabel headerLabel = new JLabel("📢 Notice Board System", JLabel.CENTER);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        headerLabel.setForeground(new Color(44, 62, 80));
        headerLabel.setOpaque(true);
        headerLabel.setBackground(new Color(173, 216, 230));
        headerLabel.setBorder(new EmptyBorder(15, 0, 15, 0));
        add(headerLabel, BorderLayout.NORTH);

        // Left panel - Notice list
        JPanel leftPanel = createRoundedPanel(new Color(255, 255, 255));
        leftPanel.setLayout(new BorderLayout(10, 10));

        JLabel noticesLabel = new JLabel("📌 Active Notices");
        noticesLabel.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 17));
        leftPanel.add(noticesLabel, BorderLayout.NORTH);

        noticeList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        noticeList.setBackground(new Color(250, 250, 255));
        noticeList.setSelectionBackground(new Color(173, 216, 230));
        noticeList.setSelectionForeground(Color.BLACK);
        noticeList.setCellRenderer(new NoticeCellRenderer());
        JScrollPane listScroll = new JScrollPane(noticeList);
        leftPanel.add(listScroll, BorderLayout.CENTER);

        JButton addButton = createStyledButton("➕ Add Notice", new Color(76, 175, 80));
        JButton removeExpiredButton = createStyledButton("🗑️ Remove Expired", new Color(244, 67, 54));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setOpaque(false);
        buttonPanel.add(addButton);
        buttonPanel.add(removeExpiredButton);
        leftPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Right panel - Content display
        JPanel rightPanel = createRoundedPanel(new Color(255, 255, 255));
        rightPanel.setLayout(new BorderLayout(10, 10));

        JLabel contentLabel = new JLabel("📄 Notice Content");
        contentLabel.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 17));
        rightPanel.add(contentLabel, BorderLayout.NORTH);

        contentArea.setEditable(false);
        contentArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        contentArea.setBackground(new Color(250, 250, 255));
        contentArea.setBorder(new EmptyBorder(10, 10, 10, 10));
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        JScrollPane contentScroll = new JScrollPane(contentArea);
        rightPanel.add(contentScroll, BorderLayout.CENTER);

        // Add main panels
        add(leftPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);

        // Event listeners
        noticeList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Notice selected = noticeList.getSelectedValue();
                contentArea.setText(selected != null ? selected.getContent() : "");
            }
        });

        addButton.addActionListener(this::addNotice);
        removeExpiredButton.addActionListener(e -> removeExpiredNotices());

        setSize(900, 600);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(700, 500));
    }

    private JPanel createRoundedPanel(Color bg) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        return panel;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 13));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setBorder(new RoundedBorder(10));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });
        return button;
    }

    private void addNotice(ActionEvent e) {
        JTextField titleField = new JTextField(25);
        JTextArea contentField = new JTextArea(6, 25);
        JTextField dateField = new JTextField(LocalDate.now().plusDays(7).toString(), 15);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel("📝 Title:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(titleField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("📄 Content:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.BOTH;
        panel.add(new JScrollPane(contentField), gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("📅 Expiry Date:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(dateField, gbc);

        int result = JOptionPane.showConfirmDialog(this, panel, "➕ Add New Notice", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String title = titleField.getText().trim();
                String content = contentField.getText().trim();
                LocalDate expiryDate = LocalDate.parse(dateField.getText().trim());

                if (!title.isEmpty() && !content.isEmpty()) {
                    Notice notice = new Notice(title, content, expiryDate);
                    notices.add(notice);
                    listModel.addElement(notice);
                }
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "❌ Invalid date format. Please use YYYY-MM-DD", "Date Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void removeExpiredNotices() {
        notices.removeIf(Notice::isExpired);
        listModel.clear();
        notices.forEach(listModel::addElement);
        contentArea.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new NoticeBoardGUI().setVisible(true));
    }

    // Custom rounded border
    static class RoundedBorder extends LineBorder {
        RoundedBorder(int radius) {
            super(Color.GRAY, 1, true);
            this.arcWidth = radius;
            this.arcHeight = radius;
        }
        private int arcWidth, arcHeight;
    }

    // Custom notice list cell renderer
    static class NoticeCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof Notice) {
                Notice notice = (Notice) value;
                label.setText("📜 " + notice.getTitle() + "  (📅 " + notice.getExpiryDate() + ")");
                label.setBorder(new EmptyBorder(5, 10, 5, 10));
                label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            }
            return label;
        }
    }
}

// Example Notice class
class Notice {
    private String title;
    private String content;
    private LocalDate expiryDate;

    public Notice(String title, String content, LocalDate expiryDate) {
        this.title = title;
        this.content = content;
        this.expiryDate = expiryDate;
    }

    public String getTitle() { return title; }
    public String getContent() { return content; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public boolean isExpired() { return expiryDate.isBefore(LocalDate.now()); }

    @Override
    public String toString() {
        return title;
    }
}
