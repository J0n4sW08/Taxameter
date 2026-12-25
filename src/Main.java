import javax.swing.*;
import java.awt.*;
public class Main {
    public static void main(String[] args) {
        ProfileManager manager = new ProfileManager();
        Fahrtenmanager fahrtenManager = new Fahrtenmanager();
        Window fenster = new Window(manager, fahrtenManager);


        fenster.verbindeButton();
        fenster.changePreis();
        fenster.ladeProfile();

    }

}
