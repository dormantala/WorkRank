package ru.workrank.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import ru.workrank.model.WorkRankProject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Local JSON persistence under .minecraft/config/workrank/. */
public final class ProjectStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path directory;
    private final Path projectFile;

    public ProjectStore(Path gameDirectory) {
        this.directory = gameDirectory.resolve("config").resolve("workrank");
        this.projectFile = directory.resolve("project.json");
    }

    public Path screenshotsDirectory() {
        return directory.resolve("screenshots");
    }

    public WorkRankProject load() throws IOException {
        if (!Files.exists(projectFile)) return new WorkRankProject();
        String json = Files.readString(projectFile, StandardCharsets.UTF_8);
        WorkRankProject project = GSON.fromJson(json, WorkRankProject.class);
        return project == null ? new WorkRankProject() : project;
    }

    public void save(WorkRankProject project) throws IOException {
        Files.createDirectories(directory);
        Files.createDirectories(screenshotsDirectory());
        Path temporary = directory.resolve("project.json.tmp");
        Files.writeString(temporary, GSON.toJson(project), StandardCharsets.UTF_8);
        try {
            Files.move(temporary, projectFile,
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                    java.nio.file.StandardCopyOption.ATOMIC_MOVE);
        } catch (java.nio.file.AtomicMoveNotSupportedException ignored) {
            Files.move(temporary, projectFile,
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
