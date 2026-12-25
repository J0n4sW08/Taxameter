import com.google.gson.annotations.SerializedName;

public class Profile {
    private String name;
    @SerializedName(value = "pricePerMinute", alternate = "preis")
    private double pricePerMinute;

    public Profile(String name, double pricePerMinute) {
        this.name = name;
        this.pricePerMinute = pricePerMinute;
    }

    public String getName() {
        return name;
    }

    public double getPricePerMinute() {
        return pricePerMinute;
    }

    @Override
    public String toString() {
        return name;
    }
}
