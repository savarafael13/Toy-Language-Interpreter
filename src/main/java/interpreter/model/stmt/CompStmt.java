package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;

import java.util.Optional;

public record CompStmt(IStmt first, IStmt snd) implements IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        var stk = state.getExeStack();
        stk.push(snd);
        stk.push(first);
        return Optional.empty();
    }

    @Override
    public String toString() {
        return "(" + first + ";" + snd + ")";
    }
}