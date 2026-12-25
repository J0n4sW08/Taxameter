import javax.swing.*;
import java.awt.*;
public class Main {
    public static void main(String[] args) {
        ProfileManager manager = new ProfileManager();
        Window fenster = new Window(manager);


        fenster.verbindeButton();
        fenster.changePreis();
        fenster.ladeProfile();

    }

}
