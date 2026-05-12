package utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class PhotoStorage {

    private PhotoStorage() {
    }

    public static String copyMedecinPhoto(Path sourceFile, int medecinId) throws IOException {
        String ext = extension(sourceFile.getFileName().toString());
        Path root = Path.of(System.getProperty("user.dir"));
        Path dir = root.resolve("data").resolve("photos");
        Files.createDirectories(dir);
        String name = "med_" + medecinId + ext;
        Path target = dir.resolve(name);
        Files.copy(sourceFile, target, StandardCopyOption.REPLACE_EXISTING);
        return "data/photos/" + name;
    }

    private static String extension(String filename) {
        int i = filename.lastIndexOf('.');
        if (i > 0 && i < filename.length() - 1) {
            return filename.substring(i).toLowerCase();
        }
        return ".png";
    }
}
