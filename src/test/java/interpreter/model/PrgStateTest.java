package interpreter.model;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.exp.ValueExp;
import interpreter.model.stmt.AssignStmt;
import interpreter.model.stmt.CompStmt;
import interpreter.model.stmt.NopStmt;
import interpreter.model.stmt.VarDeclStmt;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

// A5 (§3.1): Step 2 tests for PrgState id, isNotCompleted(), oneStep(), and Id logging
class PrgStateTest {

    @Test
    void idsAreDistinctAcrossProgramStates() {
        PrgState p1 = PrgState.of(new NopStmt());
        PrgState p2 = PrgState.of(new NopStmt());
        assertNotEquals(p1.getId(), p2.getId());
        assertTrue(p2.getId() > p1.getId());
    }

    @Test
    void isNotCompletedReflectsWhetherExeStackHasStatements() throws MyException {
        PrgState state = PrgState.of(new NopStmt());
        assertTrue(state.isNotCompleted());

        assertEquals(Optional.empty(), state.oneStep());
        assertFalse(state.isNotCompleted());
    }

    @Test
    void oneStepExecutesTopStatement() throws MyException {
        PrgState state = PrgState.of(new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new AssignStmt("v", new ValueExp(new IntValue(42)))
        ));

        state.oneStep(); // splits CompStmt
        state.oneStep(); // executes VarDeclStmt
        state.oneStep(); // executes AssignStmt

        assertFalse(state.isNotCompleted());
        assertEquals(new IntValue(42), state.getSymTable().lookup("v"));
    }

    @Test
    void oneStepOnEmptyStackThrowsStatementException() throws MyException {
        PrgState state = PrgState.of(new NopStmt());
        state.oneStep();

        var ex = assertThrows(StatementException.class, state::oneStep);
        assertTrue(ex.getMessage().toLowerCase().contains("empty"));
    }

    @Test
    void toStringAndToLogStringPrintIdFirst() {
        PrgState state = PrgState.of(new NopStmt());
        String expectedFirstLine = "Id: " + state.getId() + "\n";
        assertTrue(state.toString().startsWith(expectedFirstLine));
        assertTrue(state.toLogString().startsWith(expectedFirstLine));
    }
}