public class Fahrtenmanager extends Manager<Fahrt> {

    public Fahrtenmanager() {
        super("fahrten", Fahrt.class);
    }

    @Override
    protected String dateiName(Fahrt fahrt) {
        return fahrt.getDatum();
    }
}
