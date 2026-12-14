package interpreter.repository;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;

import java.util.List;

// A5 (§2.1): repository holds a list of PrgStates and logs a specific state
public interface IRepository {
    List<PrgState> getPrgList();

    void setPrgList(List<PrgState> prgList);

    void logPrgStateExec(PrgState state) throws MyException;
}