public class RideManager extends Manager<Ride> {

    public RideManager() {
        super("fahrten", Ride.class);
    }

    @Override
    protected String getFileName(Ride ride) {
        return ride.getDate();
    }
}
