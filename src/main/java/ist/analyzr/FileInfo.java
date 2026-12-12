package ist.analyzr;

import java.util.List;

public record FileInfo(
        String name,
        long size,
        String creationDate,
        String owner,
        boolean isItDir,
        List<FileInfo> children) {

    @Override
    public String creationDate() {
        return DateFormatter.format(creationDate);
    }
}
