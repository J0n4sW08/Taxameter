import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Fahrt {
    private String profilName;
    private String datum;
    private int sek;

    public String getName() {
        return profilName;
    }

    public String getDatum() {
        return datum;
    }

    public int getSek() {
        return sek;
    }

    public double getPreisProMinute() {
        return preisProMinute;
    }

    public double getBetrag() {
        return betrag;
    }

    private double preisProMinute;
    private double betrag;

    public Fahrt(String pName, int pSek, double pPreisProMinute, double pBetrag){
        profilName = pName;
        datum = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
        sek = pSek;
        preisProMinute = pPreisProMinute;
        betrag = pBetrag;
    }
}
