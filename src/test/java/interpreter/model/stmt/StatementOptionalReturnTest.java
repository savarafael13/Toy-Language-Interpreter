package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

// A5 (§3.1): Step 1 verification that all A2-A4 statements return Optional.empty()
class StatementOptionalReturnTest {

    @TempDir
    Path dir;

    @Test
    void allExistingStatementsReturnOptionalEmpty() throws Exception, MyException {
        Path file = dir.resolve("sample.in");
        Files.writeString(file, "42\n");

        PrgState state = PrgState.of(new NopStmt());
        state.getExeStack().pop();

        assertEquals(Optional.empty(), new NopStmt().execute(state));
        assertEquals(Optional.empty(), new CompStmt(new NopStmt(), new NopStmt()).execute(state));
        assertEquals(Optional.empty(), new VarDeclStmt("x", new IntType()).execute(state));
        assertEquals(Optional.empty(), new AssignStmt("x", new ValueExp(new IntValue(5))).execute(state));
        assertEquals(Optional.empty(), new PrintStmt(new VarExp("x")).execute(state));
        assertEquals(Optional.empty(),
                new IfStmt(new ValueExp(new BoolValue(true)), new NopStmt(), new NopStmt()).execute(state));
        assertEquals(Optional.empty(),
                new WhileStmt(new ValueExp(new BoolValue(false)), new NopStmt()).execute(state));

        assertEquals(Optional.empty(), new VarDeclStmt("r", new RefType(new IntType())).execute(state));
        assertEquals(Optional.empty(), new NewStmt("r", new ValueExp(new IntValue(10))).execute(state));
        assertEquals(Optional.empty(), new WriteHeapStmt("r", new ValueExp(new IntValue(20))).execute(state));

        var pathExp = new ValueExp(new StringValue(file.toString()));
        assertEquals(Optional.empty(), new OpenRFileStmt(pathExp).execute(state));
        assertEquals(Optional.empty(), new ReadFileStmt(pathExp, "x").execute(state));
        assertEquals(Optional.empty(), new CloseRFileStmt(pathExp).execute(state));
    }
}