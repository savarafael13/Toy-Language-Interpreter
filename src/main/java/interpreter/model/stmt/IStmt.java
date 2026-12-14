package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;

import java.util.Optional;

// A5 (§2.3): execute returns Optional.of(child) for fork, or Optional.empty() for all other statements
public interface IStmt {
    Optional<PrgState> execute(PrgState state) throws MyException;
}