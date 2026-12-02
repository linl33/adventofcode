package dev.linl33.adventofcode.year2026;

import dev.linl33.adventofcode.lib.solution.DelegatedAdventSolution;
import org.jetbrains.annotations.NotNull;

import java.io.BufferedReader;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Day1 extends AdventSolution2026<Integer, Integer> {
  private static final int MAX_ID = 1 << 10;

  private enum SortDirection { ASC, DESC }

  static void main() {
    new Day1().runAndPrintAll();
  }

  @Override
  public Integer part1(@NotNull BufferedReader reader) {
    return idProduct(reader, SortDirection.DESC);
  }

  @Override
  public Integer part2(@NotNull BufferedReader reader) {
    return idProduct(reader, SortDirection.ASC);
  }

  private static int idProduct(final BufferedReader reader, final SortDirection dir) {
    final var freq = new int[MAX_ID];
    for (var i = 0; i < freq.length; i++) {
      freq[i] = i;
    }
    final var seenBitMask = new long[MAX_ID / Long.SIZE];

    final var lines = reader.lines().toArray(String[]::new);
    for (var i = 0; i < lines.length; i++) {
      final var num = Integer.parseInt(lines[i]);
      freq[num] += MAX_ID;
      seenBitMask[num / Long.SIZE] |= 1L << (num % Long.SIZE);
    }

    var uniqIds = 0;
    if (dir == SortDirection.ASC) {
      for (var i = 0; i < seenBitMask.length; i++) {
        uniqIds += Long.bitCount(seenBitMask[i]);
      }
    }

    Arrays.sort(freq);

    final int top1;
    final int top2;
    final int top3;

    Void _ = switch (dir) {
      case ASC -> {
        top1 = freq[freq.length - uniqIds] & (MAX_ID - 1);
        top2 = freq[freq.length - uniqIds + 1] & (MAX_ID - 1);
        top3 = freq[freq.length - uniqIds + 2] & (MAX_ID - 1);

        yield null;
      }
      case DESC -> {
        top1 = freq[freq.length - 1] & (MAX_ID - 1);
        top2 = freq[freq.length - 2] & (MAX_ID - 1);
        top3 = freq[freq.length - 3] & (MAX_ID - 1);

        yield null;
      }
    };

    return top1 * top2 * top3;
  }

  public static class ByStream extends DelegatedAdventSolution<Integer, Integer> {
    public ByStream() {
      super(new Day1());
    }

    @Override
    public Integer part1(@NotNull BufferedReader reader) {
      return idProduct(reader, SortDirection.DESC);
    }

    @Override
    public Integer part2(@NotNull BufferedReader reader) {
      return idProduct(reader, SortDirection.ASC);
    }

    private static int idProduct(final BufferedReader reader, final SortDirection dir) {
      final var comparator = switch (dir) {
        case ASC -> Comparator.comparingLong(Map.Entry<String, Long>::getValue);
        case DESC -> Comparator.comparingLong(Map.Entry<String, Long>::getValue).reversed();
      };

      return reader
        .lines()
        .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
        .entrySet()
        .stream()
        .sorted(comparator)
        .limit(3)
        .map(Map.Entry::getKey)
        .mapToInt(Integer::parseInt)
        .reduce((a, b) -> a * b)
        .orElseThrow();
    }
  }
}
