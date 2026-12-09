import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.TreeSet;
import java.util.function.BiConsumer;

public class Main {
    private static final int WARMUP_RUNS = 15;
    private static final int MEASURED_RUNS = 31;
    private static final int LINEAR_SEARCH_LIMIT = 10_000;

    private enum Method {
        ArrayList(Main::removeUsingArrayList),
        HashMap(Main::removeUsingHashMap),
        TreeSet(Main::removeUsingTreeSet);

        private final BiConsumer<ArrayList<Integer>, List<Integer>> remove;

        Method(BiConsumer<ArrayList<Integer>, List<Integer>> remove) {
            this.remove = remove;
        }
    }

    private static void removeUsingArrayList(ArrayList<Integer> first, List<Integer> second) {
        // Вторая коллекция уже представлена ArrayList.
        first.removeIf(second::contains);
    }

    private static void removeUsingHashMap(ArrayList<Integer> first, List<Integer> second) {
        Map<Integer, Boolean> valuesToRemove = new HashMap<>();
        for (int value : second) {
            valuesToRemove.put(value, Boolean.TRUE);
        }
        first.removeIf(valuesToRemove::containsKey);
    }

    private static void removeUsingTreeSet(ArrayList<Integer> first, List<Integer> second) {
        TreeSet<Integer> valuesToRemove = new TreeSet<>(second);
        first.removeIf(valuesToRemove::contains);
    }

    private static void verifyExamples() {
        for (Method method : Method.values()) {
            verifyExample(method, Arrays.asList(4, 2, 4, -1, 5, 2, 5),
                    Arrays.asList(2, 4, 2, 8), Arrays.asList(-1, 5, 5));
            verifyExample(method, Arrays.asList(1, 0), Collections.emptyList(), Arrays.asList(1, 0));
            verifyExample(method, Collections.emptyList(), Arrays.asList(1), Collections.emptyList());
            verifyExample(method, Arrays.asList(1, 1, 2), Arrays.asList(1, 2), Collections.emptyList());
        }
    }

    private static void verifyExample(Method method, List<Integer> first, List<Integer> second,
                                      List<Integer> expected) {
        ArrayList<Integer> actual = new ArrayList<>(first);
        method.remove.accept(actual, second);
        verifyResult(method, actual, expected);
    }

    private static void verifyResult(Method method, List<Integer> actual, List<Integer> expected) {
        if (!actual.equals(expected)) {
            throw new IllegalStateException("Incorrect result: " + method);
        }
    }

    private static ArrayList<Integer> randomValues(Random random, int size) {
        ArrayList<Integer> values = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            values.add(random.nextInt(2 * size));
        }
        return values;
    }

    private static List<Integer> expectedResult(List<Integer> first, List<Integer> second) {
        boolean[] appearsInSecond = new boolean[2 * first.size()];
        for (int value : second) {
            appearsInSecond[value] = true;
        }

        List<Integer> expected = new ArrayList<>();
        for (int value : first) {
            if (!appearsInSecond[value]) {
                expected.add(value);
            }
        }
        return expected;
    }

    private static void measure(Random random, int size) {
        Method[] methods = size <= LINEAR_SEARCH_LIMIT
                ? Method.values()
                : new Method[]{Method.HashMap, Method.TreeSet};
        long[][] times = new long[methods.length][MEASURED_RUNS];

        for (int run = 0; run < WARMUP_RUNS + MEASURED_RUNS; run++) {
            List<Integer> first = randomValues(random, size);
            List<Integer> second = randomValues(random, size);
            List<Integer> expected = expectedResult(first, second);

            for (int i = 0; i < methods.length; i++) {
                int index = (i + run) % methods.length;
                Method method = methods[index];
                ArrayList<Integer> actual = new ArrayList<>(first);

                long start = System.nanoTime();
                method.remove.accept(actual, second);
                long elapsed = System.nanoTime() - start;

                verifyResult(method, actual, expected);
                if (run >= WARMUP_RUNS) {
                    times[index][run - WARMUP_RUNS] = elapsed;
                }
            }
        }

        for (int i = 0; i < methods.length; i++) {
            long[] samples = times[i];
            Arrays.sort(samples);
            int middle = samples.length / 2;
            System.out.printf(Locale.ROOT, "%d,%s,%.6f,%.6f,%.6f%n",
                    size, methods[i], samples[middle] / 1e6,
                    samples[middle / 2] / 1e6, samples[middle + 1 + middle / 2] / 1e6);
        }
    }

    public static void main(String[] args) {
        verifyExamples();
        if (args.length == 1 && "--check".equals(args[0])) {
            System.out.println("All examples passed.");
            return;
        }

        Random random = new Random(7);
        int[] sizes = {100, 1_000, 5_000, 10_000, 50_000, 100_000};
        System.out.println("N,Method,Median_ms,Q1_ms,Q3_ms");
        for (int size : sizes) {
            measure(random, size);
        }
    }
}
