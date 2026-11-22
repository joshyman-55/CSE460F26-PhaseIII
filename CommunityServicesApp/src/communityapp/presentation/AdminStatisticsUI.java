package communityapp.presentation;

import communityapp.business.AdminStatisticsService;
import communityapp.business.UserAccountService;
import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class AdminStatisticsUI extends JDialog {
    private final UserAccountService accountService;
    private final AdminStatisticsService statisticsService = new AdminStatisticsService();
    private final JLabel eventMetric = new JLabel();
    private final JLabel volunteerMetric = new JLabel();
    private final JLabel requestMetric = new JLabel();
    private final JLabel resolutionMetric = new JLabel();
    private final BarChartPanel chart = new BarChartPanel();

    public AdminStatisticsUI(Frame owner, UserAccountService accountService) {
        super(owner, "Community Statistics", true);
        this.accountService = accountService;

        JPanel metrics = new JPanel(new GridLayout(2, 2, 8, 8));
        metrics.setBorder(BorderFactory.createTitledBorder("Metrics"));
        metrics.add(eventMetric);
        metrics.add(volunteerMetric);
        metrics.add(requestMetric);
        metrics.add(resolutionMetric);

        JButton refreshButton = new JButton("Refresh");
        JButton closeButton = new JButton("Close");
        refreshButton.addActionListener(e -> loadStatistics());
        closeButton.addActionListener(e -> dispose());
        JPanel buttons = new JPanel();
        buttons.add(refreshButton);
        buttons.add(closeButton);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        root.add(metrics, BorderLayout.NORTH);
        root.add(chart, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);
        setSize(760, 520);
        setLocationRelativeTo(owner);
        loadStatistics();
    }

    private void loadStatistics() {
        try {
            AdminStatisticsService.Statistics stats =
                    statisticsService.getStatistics(accountService.getCurrentUser());
            eventMetric.setText("<html><b>Events:</b> " + stats.getEventCount()
                    + " events, " + stats.getEventRegistrations() + " registrations</html>");
            volunteerMetric.setText("<html><b>Volunteers:</b> " + stats.getInitiativeCount()
                    + " initiatives, " + stats.getVolunteerSignups() + " signups</html>");
            requestMetric.setText("<html><b>Service requests:</b> " + stats.getServiceRequestCount()
                    + " received, " + stats.getResolvedRequestCount() + " resolved</html>");
            long hours = stats.getAverageResolutionMinutes() / 60;
            long minutes = stats.getAverageResolutionMinutes() % 60;
            resolutionMetric.setText("<html><b>Average resolution:</b> "
                    + hours + "h " + minutes + "m</html>");
            chart.setValues(stats.getRequestStatuses());
        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Community Statistics", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static class BarChartPanel extends JPanel {
        private Map<String, Integer> values = Map.of();

        public BarChartPanel() {
            setBorder(BorderFactory.createTitledBorder("Service Requests by Status"));
            setPreferredSize(new Dimension(700, 300));
        }

        public void setValues(Map<String, Integer> values) {
            this.values = values;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (values.isEmpty()) {
                return;
            }
            int max = values.values().stream().mapToInt(Integer::intValue).max().orElse(1);
            if (max == 0) {
                max = 1;
            }
            int baseY = getHeight() - 55;
            int chartWidth = getWidth() - 100;
            int slotWidth = chartWidth / values.size();
            int i = 0;
            for (Map.Entry<String, Integer> entry : values.entrySet()) {
                int barWidth = Math.min(100, slotWidth - 30);
                int barHeight = (int) (entry.getValue() * (getHeight() - 130) / (double) max);
                int x = 50 + i * slotWidth + (slotWidth - barWidth) / 2;
                int y = baseY - barHeight;
                g.setColor(new Color(70, 130, 180));
                g.fillRect(x, y, barWidth, barHeight);
                g.setColor(Color.DARK_GRAY);
                g.drawRect(x, y, barWidth, barHeight);
                g.drawString(String.valueOf(entry.getValue()), x + barWidth / 2 - 4, y - 8);
                g.drawString(entry.getKey().replace('_', ' '),
                        x + barWidth / 2 - 35, baseY + 20);
                i++;
            }
        }
    }
}
