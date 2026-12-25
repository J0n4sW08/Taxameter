import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Manager<T> {
    private final Path folder;
    private final Class<T> type;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final List<String> unreadableFiles = new ArrayList<>();

    protected Manager(String folder, Class<T> type) {
        this.folder = findFolder(folder);
        this.type = type;
    }

    protected abstract String getFileName(T object);

    public void save(T object) throws IOException {
        Files.createDirectories(folder);
        Files.writeString(resolveFile(getFileName(object)), gson.toJson(object));
    }

    public List<T> loadAll() throws IOException {
        unreadableFiles.clear();
        List<T> objects = new ArrayList<>();
        if (!Files.exists(folder)) {
            return objects;
        }

        List<Path> files = new ArrayList<>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(folder, "*.json")) {
            stream.forEach(files::add);
        }
        Collections.sort(files);

        for (Path file : files) {
            try {
                T object = gson.fromJson(Files.readString(file), type);
                if (object == null || getFileName(object) == null) {
                    unreadableFiles.add(file.toString());
                } else {
                    objects.add(object);
                }
            } catch (IOException | JsonParseException e) {
                unreadableFiles.add(file.toString());
            }
        }
        return objects;
    }

    public boolean exists(String name) {
        return Files.exists(resolveFile(name));
    }

    public void delete(T object) throws IOException {
        Files.deleteIfExists(resolveFile(getFileName(object)));
    }

    public List<String> getUnreadableFiles() {
        return List.copyOf(unreadableFiles);
    }

    private static Path findFolder(String name) {
        Path local = Path.of(name);
        if (Files.isDirectory(local)) {
            return local;
        }
        return Path.of(System.getProperty("user.home"), "Taxameter", name);
    }

    private Path resolveFile(String name) {
        if (!name.matches("[\\p{L}0-9 _-]+")) {
            throw new IllegalArgumentException("Invalid name: " + name);
        }
        return folder.resolve(name + ".json");
    }
}
