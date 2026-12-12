package ist.analyzr;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import javafx.fxml.FXML;
import javafx.scene.control.TreeView;
import javafx.stage.DirectoryChooser;
import javafx.scene.control.TreeItem;

import java.io.File;
import java.io.IOException;

public class AppController {

    private static final Logger logger = LogManager.getLogger(AppController.class);

    @FXML
    private TreeView<String> fileTreeView;

    @FXML
    public void onChooseDir() {
        DirectoryChooser directoryChooser = new DirectoryChooser();
        directoryChooser.setTitle("Выбор каталога для анализа");

        File rootDir = directoryChooser.showDialog(fileTreeView.getScene().getWindow());
        if (rootDir != null) {
            logger.info("Folder chosen: {}", rootDir.getAbsolutePath());

            TreeItem<String> rootItem = createNodeForDir(rootDir);

            fileTreeView.setRoot(rootItem);
        } else logger.warn("User didn't choose any directory");
    }

    private TreeItem<String> createNodeForDir(File dir) {
        FileSystemAnalyzer analyzer = new FileSystemAnalyzer();
        TreeItem<String> dirNode;

        try {
            FileInfo dirInfo = analyzer.analyzeDir(dir.toPath());

            logger.info("Folder analysis: {}", dir.getAbsolutePath());

            String rootLabel = String.format("%s (Каталог, %d байт, %s дата создания, %s владелец)",
                    dirInfo.name(), dirInfo.size(), dirInfo.creationDate(), dirInfo.owner());

            dirNode = new TreeItem<>(rootLabel);

            for (FileInfo child : dirInfo.children()) {
                if (child.isItDir()) {
                    logger.debug("Adding subfolder: {}", child.name());
                    dirNode.getChildren().add(createNodeForDir(new File(dir, child.name())));
                } else {
                    logger.debug("Adding file: {}", child.name());

                    String fileLabel = String.format("%s (Файл, %d байт, %s дата создания, %s владелец)",
                            child.name(), child.size(), child.creationDate(), child.owner());

                    dirNode.getChildren().add(new TreeItem<>(fileLabel));
                }
            }
        } catch (IOException exception) {
            logger.error("Error while analyzing folder: {}", dir.getAbsolutePath(), exception);

            String errorLabel = String.format("Have no access: %s", dir.getName());

            dirNode = new TreeItem<>(errorLabel);
        }

        return dirNode;
    }
}
