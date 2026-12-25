public class Profile {
    public String getName() {
        return name;
    }

    public double getPreis() {
        return preis;
    }

    private String name;
    private double preis;

    public Profile(String pName, double pPreis){
        name = pName;
        preis = pPreis;
    }


    public String toString(){
        return name;
    }
}
