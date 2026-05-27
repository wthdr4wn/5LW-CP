package task2lw4.serverlib;

import task2lw4.common.Result;
import java.io.Serializable;

public class ResultImpl implements Result, Serializable {
    private static final long serialVersionUID = 1L;
    private Object output;
    private double completionTime;

    public ResultImpl() {}

    public ResultImpl(Object output, double completionTime) {
        this.output = output;
        this.completionTime = completionTime;
    }

    @Override
    public Object getOutput() { return output; }

    @Override
    public double getCompletionTime() { return completionTime; }

    public void setOutput(Object output) { this.output = output; }
    public void setCompletionTime(double completionTime) { this.completionTime = completionTime; }
}