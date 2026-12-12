package ist.analyzr;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.UserPrincipal;
import java.util.ArrayList;
import java.util.List;

public class FileSystemAnalyzer {

    private static final Logger logger = LogManager.getLogger(FileSystemAnalyzer.class);
    private static final String UNKNOWN_OWNER = "<unknown>";
    private static final String UNKNOWN_DATE  = "";

    public FileInfo analyzeDir(Path dir) throws IOException {
        if (!Files.isDirectory(dir))
            throw new IllegalArgumentException("Given path isn't actually a directory: " + dir);

        long totalSize = 0;
        List<FileInfo> children = new ArrayList<>();

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
            for (Path entry : stream) {
                FileInfo child = analyzeEntry(entry);

                totalSize += child.size();

                children.add(child);
            }
        }

        String rootCreation = UNKNOWN_DATE;
        try {
            BasicFileAttributes rootAttrs =
                    Files.readAttributes(dir, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
            if (rootAttrs.creationTime() != null)
                rootCreation = rootAttrs.creationTime().toString();
        } catch (IOException | SecurityException exception) {
            logger.warn("Cannot read attributes for {}: {}", dir, exception.toString());
        }

        return new FileInfo(
                fileNameOf(dir),
                totalSize,
                rootCreation,
                safeOwner(dir),
                true,
                children
        );
    }

    private FileInfo analyzeEntry(Path entry) {
        String name = fileNameOf(entry);
        boolean isDir = false;
        long size = 0;
        String creation = UNKNOWN_DATE;

        try {
            BasicFileAttributes attrs =
                    Files.readAttributes(entry, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);

            isDir = attrs.isDirectory() && !attrs.isSymbolicLink();
            if (attrs.creationTime() != null) {
                creation = attrs.creationTime().toString();
            }

            if (isDir) {
                try {
                    size = calcDirSize(entry);
                } catch (IOException | SecurityException e) {
                    logger.warn("Cannot compute size of {}: {}", entry, e.toString());
                }
            } else {
                size = attrs.size();
            }
        } catch (IOException | SecurityException ignored) {}

        return new FileInfo(name, size, creation, safeOwner(entry), isDir, null);
    }

    private long calcDirSize(Path dir) throws IOException {
        long size = 0;

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
            for (Path entry : stream) {
                try {
                    BasicFileAttributes attrs =
                            Files.readAttributes(entry, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);

                    if (attrs.isDirectory() && !attrs.isSymbolicLink()) {
                        size += calcDirSize(entry);
                    } else {
                        size += attrs.size();
                    }
                } catch (IOException | SecurityException e) {
                    logger.warn("Skipping {} while computing size: {}", entry, e.toString());
                }
            }
        }

        return size;
    }

    private static String fileNameOf(Path path) {
        Path fileName = path.getFileName();

        return fileName != null ? fileName.toString() : path.toString();
    }

    private static String safeOwner(Path path) {
        try {
            UserPrincipal owner = Files.getOwner(path);

            return owner.getName();
        } catch (IOException | SecurityException exception) {
            logger.warn("Cannot read owner for {}: {}", path, exception.toString());

            return UNKNOWN_OWNER;
        }
    }
}
