package task2lw4.common;

import java.io.Serializable;

public interface Result extends Serializable {
    Object getOutput();
    double getCompletionTime();
}