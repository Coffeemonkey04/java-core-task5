import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class ParallelRunner {
    static Callable<TestResult> fakeTest(String name, long durationMs, Status status) {
        return () -> {
            Thread.sleep(durationMs);
            return new TestResult(name, status, durationMs);
        };
    }
}
