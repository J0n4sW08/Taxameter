import com.google.gson.annotations.SerializedName;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Ride {
    public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    @SerializedName(value = "profileName", alternate = "profilName")
    private String profileName;
    @SerializedName(value = "date", alternate = "datum")
    private String date;
    @SerializedName(value = "seconds", alternate = "sek")
    private int seconds;
    @SerializedName(value = "pricePerMinute", alternate = "preisProMinute")
    private double pricePerMinute;
    @SerializedName(value = "amount", alternate = "betrag")
    private double amount;

    public Ride(String profileName, int seconds, double pricePerMinute, double amount) {
        this.profileName = profileName;
        this.date = LocalDateTime.now().format(DATE_FORMAT);
        this.seconds = seconds;
        this.pricePerMinute = pricePerMinute;
        this.amount = amount;
    }

    public String getProfileName() {
        return profileName;
    }

    public String getDate() {
        return date;
    }

    public int getSeconds() {
        return seconds;
    }

    public double getPricePerMinute() {
        return pricePerMinute;
    }

    public double getAmount() {
        return amount;
    }
}
