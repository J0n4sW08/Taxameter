import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public abstract class Manager<T> {
    private final Path ordner;
    private final Class<T> typ;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    protected Manager(String pOrdner, Class<T> pTyp) {
        ordner = Path.of(pOrdner);
        typ = pTyp;
    }

    // Jede Unterklasse legt fest, wie die Datei zu einem Objekt heißt (ohne .json)
    protected abstract String dateiName(T objekt);

    public void speichern(T objekt) throws IOException {
        Files.createDirectories(ordner);
        Files.writeString(datei(dateiName(objekt)), gson.toJson(objekt));
    }

    public T laden(String name) throws IOException {
        return gson.fromJson(Files.readString(datei(name)), typ);
    }

    public List<T> listen() throws IOException {
        List<T> objekte = new ArrayList<>();
        if (!Files.exists(ordner)) {
            return objekte;
        }
        try (DirectoryStream<Path> dateien = Files.newDirectoryStream(ordner, "*.json")) {
            for (Path path : dateien) {
                objekte.add(gson.fromJson(Files.readString(path), typ));
            }
        }
        return objekte;
    }

    private Path datei(String name) {
        if (!name.matches("[\\p{L}0-9 _-]+")) {
            throw new IllegalArgumentException("Unvalid name " + name);
        }
        return ordner.resolve(name + ".json");
    }

    public void loeschen(T objekt) throws IOException{
        Files.deleteIfExists(datei(dateiName(objekt)));
    }

    public boolean existiert(String name) {
        return Files.exists(datei(name));
    }
}
