package communityapp.presentation;

import communityapp.business.TransportationService;
import communityapp.model.TransportationRoute;
import communityapp.model.User;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class TransportationUI extends JFrame {
    private final TransportationService transportationService;
    private final User citizen;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Route", "Type", "Stops", "Schedule", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public TransportationUI(TransportationService transportationService, User citizen) {
        this.transportationService = transportationService;
        this.citizen = citizen;
        setTitle("City Transportation");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JButton refreshButton = new JButton("Refresh");
        JButton closeButton = new JButton("Close");
        refreshButton.addActionListener(e -> loadRoutes());
        closeButton.addActionListener(e -> dispose());

        JPanel buttons = new JPanel();
        buttons.add(refreshButton);
        buttons.add(closeButton);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        root.add(new JLabel("Current routes and schedules"), BorderLayout.NORTH);
        root.add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);
        setSize(900, 520);
        setLocationRelativeTo(null);
        loadRoutes();
    }

    private void loadRoutes() {
        model.setRowCount(0);
        for (TransportationRoute route : transportationService.listRoutes(citizen)) {
            model.addRow(new Object[]{
                    route.getRouteName(), route.getRouteType(), route.getStops(),
                    route.getSchedule(), route.getServiceStatus()
            });
        }
    }
}
