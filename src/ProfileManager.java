import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.File;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ProfileManager {
    private Path ordner = Path.of("profile");
    private Gson gson = new GsonBuilder().setPrettyPrinting().create();

    private List<Profile> profileList = new ArrayList<>();


    public void speichern(Profile profil) throws IOException {
        Files.createDirectories(ordner);
        Files.writeString(datei(profil.getName()), gson.toJson(profil));
    }

    public Profile laden(String name) throws IOException {
        return gson.fromJson(Files.readString(datei(name)), Profile.class);
    }

    private Path datei(String name){
        if (!name.matches("[\\p{L}0-9 _-]+")) {
            throw new IllegalArgumentException("Unvalid name " + name);
        }
        return ordner.resolve(name + ".json");
    }

    public List<Profile> listen() throws IOException {
        List<Profile> profiles = new ArrayList<>();
        if(!Files.exists(ordner)){
            return profiles;
        }
        try (DirectoryStream<Path> datein = Files.newDirectoryStream(ordner, "*.json")){
            for (Path path : datein){
                profiles.add(gson.fromJson(Files.readString(path), Profile.class));
            }
        }
        return profiles;
    }
}
