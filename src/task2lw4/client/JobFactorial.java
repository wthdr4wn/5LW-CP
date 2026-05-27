package task2lw4.client;
import task2lw4.common.Executable;
import java.io.Serializable;
import java.math.BigInteger;

public class JobFactorial implements Executable, Serializable {
    private static final long serialVersionUID = 1L;
    private int n;

    public JobFactorial() {}

    public JobFactorial(int n) {
        this.n = n;
    }

    public int getN() { return n; }
    public void setN(int n) { this.n = n; }

    @Override
    public Object execute() {
        BigInteger result = BigInteger.ONE;
        for (int i = 2; i <= n; i++) {
            result = result.multiply(BigInteger.valueOf(i));
        }
        return result;
    }
}