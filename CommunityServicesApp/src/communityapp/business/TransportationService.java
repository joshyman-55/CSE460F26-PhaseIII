package communityapp.business;

import communityapp.dataaccess.TransportationDAO;
import communityapp.model.TransportationRoute;
import communityapp.model.User;
import java.util.List;

public class TransportationService {
    private final TransportationDAO transportationDAO = new TransportationDAO();

    public List<TransportationRoute> listRoutes(User citizen) {
        if (citizen == null || !citizen.isCitizen()) {
            return List.of();
        }
        return transportationDAO.findAll();
    }
}
