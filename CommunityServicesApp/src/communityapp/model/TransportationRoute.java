package communityapp.model;

public class TransportationRoute {
    private final int id;
    private final String routeName;
    private final String routeType;
    private final String stops;
    private final String schedule;
    private final String serviceStatus;

    public TransportationRoute(int id, String routeName, String routeType, String stops,
                               String schedule, String serviceStatus) {
        this.id = id;
        this.routeName = routeName;
        this.routeType = routeType;
        this.stops = stops;
        this.schedule = schedule;
        this.serviceStatus = serviceStatus;
    }

    public int getId() { return id; }
    public String getRouteName() { return routeName; }
    public String getRouteType() { return routeType; }
    public String getStops() { return stops; }
    public String getSchedule() { return schedule; }
    public String getServiceStatus() { return serviceStatus; }
}
