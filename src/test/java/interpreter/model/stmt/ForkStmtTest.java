package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// A5 (§3.1, §3.2): Step 5 tests for ForkStmt (Rule S14)
class ForkStmtTest {

    @Test
    void forkCreatesAChildWithACopyOfTheSymTableAndTheSharedStructures() throws MyException {
        PrgState parent = PrgState.of(new NopStmt());
        new VarDeclStmt("v", new IntType()).execute(parent);

        var body = new AssignStmt("v", new ValueExp(new IntValue(32)));
        PrgState child = new ForkStmt(body).execute(parent).orElseThrow();

        assertNotEquals(parent.getId(), child.getId());
        assertSame(parent.getHeap(), child.getHeap());
        assertSame(parent.getOut(), child.getOut());
        assertSame(parent.getFileTable(), child.getFileTable());
        assertNotSame(parent.getSymTable(), child.getSymTable());
        assertEquals(List.of(body), child.getExeStack().toList());

        child.oneStep(); // v = 32 in the child
        assertEquals(new IntValue(32), child.getSymTable().lookup("v"));
        assertEquals(new IntValue(0), parent.getSymTable().lookup("v"));
    }

    @Test
    void parentVariableUpdatesAfterForkDoNotAffectChildSymTable() throws MyException {
        PrgState parent = PrgState.of(new NopStmt());
        new VarDeclStmt("x", new IntType()).execute(parent);
        new AssignStmt("x", new ValueExp(new IntValue(10))).execute(parent);

        PrgState child = new ForkStmt(new NopStmt()).execute(parent).orElseThrow();
        new AssignStmt("x", new ValueExp(new IntValue(99))).execute(parent);

        assertEquals(new IntValue(99), parent.getSymTable().lookup("x"));
        assertEquals(new IntValue(10), child.getSymTable().lookup("x"));
    }
}