package save;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectStreamException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.Callable;

public class SaveGameService {

    /**
     * Stack size for the thread that writes and reads save files. A world is
     * one densely linked object graph (student to friends to their friends,
     * and so on) and Java serialization follows it recursively, far deeper
     * than an ordinary thread's stack allows. Only the part of the stack
     * that is actually used gets committed.
     */
    private static final long SAVE_THREAD_STACK_BYTES = 1L << 30;
    private static final int BUFFER_BYTES = 1 << 16;

    private SaveGameService() {
    }

    public static Path getDefaultSaveDirectory() {
        return Paths.get(System.getProperty("user.home"), "generation_y2k", "saves");
    }

    /**
     * Writes a save file. The data goes to a temporary file first and only
     * replaces {@code savePath} once it has been written completely, so a
     * failed save never destroys an earlier one.
     *
     * <p>The caller must make sure the simulation does not advance while
     * this runs; the method returns once the file is in place.</p>
     */
    public static void save(SaveGameData data, Path savePath) throws IOException {
        Path target = savePath.toAbsolutePath();
        Path parent = target.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Path temp = Files.createTempFile(parent, target.getFileName().toString() + ".", ".tmp");
        try {
            onSaveThread("save", () -> {
                try (ObjectOutputStream out = new ObjectOutputStream(
                        new BufferedOutputStream(Files.newOutputStream(temp), BUFFER_BYTES))) {
                    out.writeObject(data);
                }
                return null;
            });
            try {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (ClassNotFoundException e) {
            // Writing never looks classes up.
            throw new IOException(e);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    public static SaveGameData load(Path savePath) throws IOException, ClassNotFoundException {
        Object loaded;
        try {
            loaded = onSaveThread("load", () -> {
                try (ObjectInputStream in = new ObjectInputStream(
                        new BufferedInputStream(Files.newInputStream(savePath), BUFFER_BYTES))) {
                    return in.readObject();
                }
            });
        } catch (ObjectStreamException | EOFException | ClassNotFoundException e) {
            // Not a save file, an incomplete one, or one whose contents do
            // not match the classes of this build.
            throw new IOException("This file is not a save game from this version of the game.", e);
        }
        if (!(loaded instanceof SaveGameData saveData)) {
            throw new IOException("Selected file is not a save game.");
        }
        if (saveData.getFormatVersion() != SaveGameData.FORMAT_VERSION) {
            throw new IOException("Unsupported save format version: " + saveData.getFormatVersion());
        }
        return saveData;
    }

    /**
     * Runs serialization work on a thread with a deep stack and waits for
     * it. Anything that goes wrong, including running out of stack or
     * memory, comes back as an exception the caller can report.
     */
    private static <T> T onSaveThread(String action, Callable<T> work)
            throws IOException, ClassNotFoundException {
        Object[] result = new Object[1];
        Throwable[] failure = new Throwable[1];
        Thread worker = new Thread(null, () -> {
            try {
                result[0] = work.call();
            } catch (Throwable t) {
                failure[0] = t;
            }
        }, "save-game-" + action, SAVE_THREAD_STACK_BYTES);
        worker.start();
        try {
            worker.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted during game " + action + ".", e);
        }
        Throwable thrown = failure[0];
        if (thrown instanceof IOException e) {
            throw e;
        }
        if (thrown instanceof ClassNotFoundException e) {
            throw e;
        }
        if (thrown instanceof StackOverflowError) {
            throw new IOException("The world is too deeply linked to " + action + ".", thrown);
        }
        if (thrown instanceof OutOfMemoryError) {
            throw new IOException("Not enough memory to " + action + " the game.", thrown);
        }
        if (thrown != null) {
            throw new IOException("Unable to " + action + " the game: " + thrown, thrown);
        }
        @SuppressWarnings("unchecked")
        T value = (T) result[0];
        return value;
    }
}
