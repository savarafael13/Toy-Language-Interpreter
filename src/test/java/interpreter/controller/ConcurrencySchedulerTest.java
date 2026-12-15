package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.stmt.AssignStmt;
import interpreter.model.stmt.ForkStmt;
import interpreter.model.stmt.NewStmt;
import interpreter.model.stmt.NopStmt;
import interpreter.model.stmt.VarDeclStmt;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

// A5 (§1.4, §3.1): Step 6 tests for removeCompletedPrg, multi-thread GC, and EX11
class ConcurrencySchedulerTest {

    @TempDir
    Path dir;

    @Test
    void removeCompletedPrgKeepsOnlyRunningStates() throws MyException {
        PrgState completed = PrgState.of(new NopStmt());
        completed.oneStep();
        PrgState running = PrgState.of(new NopStmt());

        var repo = new Repository(running, dir.resolve("r.txt").toString());
        var controller = new Controller(repo, false);

        List<PrgState> active = controller.removeCompletedPrg(List.of(completed, running));
        assertEquals(List.of(running), active);
    }

    @Test
    void garbageCollectorKeepsLocationReachableOnlyFromChildSymTable() throws MyException, InterruptedException {
        PrgState main = PrgState.of(new NopStmt());
        new VarDeclStmt("v", new RefType(new IntType())).execute(main);
        new NewStmt("v", new ValueExp(new IntValue(77))).execute(main); // allocates 1 -> 77

        // Child copies SymTable (keeping v -> (1, int)); parent then overwrites its own v to null
        PrgState child = new ForkStmt(new NopStmt()).execute(main).orElseThrow();
        new AssignStmt("v", new ValueExp(new RefValue(0, new IntType()))).execute(main);

        var repo = new Repository(main, dir.resolve("gc_child.txt").toString());
        repo.setPrgList(List.of(main, child));
        var controller = new Controller(repo, false);

        controller.allStep();

        // Address 1 was kept alive during execution because child's SymTable still referenced it
        assertEquals(Map.of(1, new IntValue(77)), main.getHeap().getContent());
    }

    @Test
    void example11ProducesExpectedThreadSymTablesHeapAndOutput() throws Exception, MyException {
        Path logPath = dir.resolve("log11.txt");
        PrgState main = PrgState.of(Examples.EX11);
        var repo = new Repository(main, logPath.toString());
        var controller = new Controller(repo, false);

        controller.allStep();

        // Main finishes before the forked child, so only the child remains in the final round
        List<PrgState> finalStates = repo.getPrgList();
        assertEquals(1, finalStates.size());

        PrgState finishedChild = finalStates.getFirst();
        assertNotEquals(main.getId(), finishedChild.getId());

        assertEquals(new IntValue(10), main.getSymTable().lookup("v"));
        assertEquals(new RefValue(1, new IntType()), main.getSymTable().lookup("a"));

        assertEquals(new IntValue(32), finishedChild.getSymTable().lookup("v"));
        assertEquals(new RefValue(1, new IntType()), finishedChild.getSymTable().lookup("a"));

        assertEquals(Map.of(1, new IntValue(30)), main.getHeap().getContent());

        // Out order between parallel print rounds can vary; verify multiset {10, 30, 32, 30}
        Map<IValue, Integer> expectedCounts = Map.of(
                new IntValue(10), 1,
                new IntValue(32), 1,
                new IntValue(30), 2
        );
        Map<IValue, Integer> actualCounts = new HashMap<>();
        for (IValue val : main.getOut().toList()) {
            actualCounts.merge(val, 1, Integer::sum);
        }
        assertEquals(expectedCounts, actualCounts);

        String logContent = Files.readString(logPath);
        assertTrue(logContent.contains("Id: " + main.getId()));
        assertTrue(logContent.contains("Id: " + finishedChild.getId()));
    }
}