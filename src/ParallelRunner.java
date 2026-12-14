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

    public static void main(String[] args) {
        List<Callable<TestResult>> tests = List.of(
                fakeTest("test1", 300, Status.PASSED),
                fakeTest("test2", 376, Status.FAILED),
                fakeTest("test3", 401, Status.PASSED),
                fakeTest("test4", 389, Status.PASSED),
                fakeTest("test5", 500, Status.FAILED),
                fakeTest("test6", 499, Status.PASSED),
                fakeTest("test7", 425, Status.FAILED),
                fakeTest("test8", 457, Status.FAILED)
        );
        ExecutorService pool = Executors.newFixedThreadPool(4);

        try {
            long start = System.nanoTime();
            List<Future<TestResult>> futures = pool.invokeAll(tests);
            long realDuration = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);

            List<TestResult> results = new ArrayList<>();
            for (Future<TestResult> future : futures) {
                results.add(future.get());
            }

            long passed = results.stream()
                    .filter(r -> r.status() == Status.PASSED)
                    .count();
            long failed = results.stream()
                    .filter(r -> r.status() == Status.FAILED)
                    .count();
            long totalDuration = results.stream()
                    .mapToLong(TestResult::durationMs)
                    .sum();

            System.out.println("Прошло: " + passed + ", упало: " + failed);
            System.out.println("Суммарное время тестов: " + totalDuration + " ms");
            System.out.println("Реальное время прогона: " + realDuration + " ms");
            System.out.println("Параллельность сэкономила: " + (totalDuration - realDuration) + " ms");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException e) {
            throw new RuntimeException("catch отработал", e);
        } finally {
            pool.shutdown();
        }
    }
}
