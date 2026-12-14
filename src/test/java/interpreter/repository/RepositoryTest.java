package interpreter.repository;

import interpreter.exceptions.MyException;
import interpreter.exceptions.RepositoryException;
import interpreter.model.PrgState;
import interpreter.model.stmt.NopStmt;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// A5 (§2.1, §3.1): Step 3 tests for list-based Repository and defensive copying
class RepositoryTest {

    @TempDir
    Path dir;

    @Test
    void constructorInitializesListWithMainProgramOnly() {
        PrgState main = PrgState.of(new NopStmt());
        var repo = new Repository(main, dir.resolve("log.txt").toString());

        assertEquals(List.of(main), repo.getPrgList());
    }

    @Test
    void getPrgListAndSetPrgListUseDefensiveCopies() {
        PrgState first = PrgState.of(new NopStmt());
        PrgState second = PrgState.of(new NopStmt());
        var repo = new Repository(first, dir.resolve("log.txt").toString());

        List<PrgState> retrieved = repo.getPrgList();
        retrieved.clear();
        assertEquals(1, repo.getPrgList().size());

        List<PrgState> external = new ArrayList<>(List.of(first, second));
        repo.setPrgList(external);
        external.clear();
        assertEquals(List.of(first, second), repo.getPrgList());
    }

    @Test
    void logPrgStateExecWritesGivenStateIncludingItsId() throws Exception, MyException {
        Path logPath = dir.resolve("thread_log.txt");
        PrgState first = PrgState.of(new NopStmt());
        PrgState second = PrgState.of(new NopStmt());
        var repo = new Repository(first, logPath.toString());

        repo.logPrgStateExec(second);

        String content = Files.readString(logPath);
        assertTrue(content.contains("Id: " + second.getId()));
        assertFalse(content.contains("Id: " + first.getId()));
    }

    @Test
    void invalidLogPathThrowsRepositoryException() {
        PrgState main = PrgState.of(new NopStmt());
        var repo = new Repository(main, dir.toString());

        assertThrows(RepositoryException.class, () -> repo.logPrgStateExec(main));
    }
}