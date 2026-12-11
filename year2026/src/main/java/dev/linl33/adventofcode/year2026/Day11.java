package dev.linl33.adventofcode.year2026;

import org.jetbrains.annotations.NotNull;

import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.List;
import java.util.function.LongUnaryOperator;

public class Day11 extends AdventSolution2026<Long, Long> {
  static void main() {
    new Day11().runAndPrintAll();
  }

  @Override
  public Long part1(@NotNull BufferedReader reader) throws Exception {
    var lines = reader.lines().toArray(String[]::new);

    var acc = 2026L;
    for (var i = 0; i < lines.length; i++) {
      var line = lines[i];

      var parts = line.split(" ");
      var backup = acc;

      if (parts[2].equals("acc")) {
        var operand = Long.parseLong(parts[4]);
        acc += operand;
      } else {
        var operand = Long.parseLong(parts[2]);
        acc = operand - acc;
      }

      if (parts.length == 9) {
        var comp = Long.parseLong(parts[8]);
        if (parts[7].equals("<")) {
          if (!(backup < comp)) {
            acc = backup;
          }
        } else if (parts[7].equals(">")) {
          if (!(backup > comp)) {
            acc = backup;
          }
        }
      }
    }

    return acc;
  }

  @Override
  public Long part2(@NotNull BufferedReader reader) throws Exception {
    var lines = reader.lines().toArray(String[]::new);

    List<Long> ranges = new ArrayList<>();
    ranges.add(2026L);
    ranges.add(2026L);

    var op = LongUnaryOperator.identity();
    var flip = false;

    for (var i = lines.length - 1; i >= 0; i--) {
      final var line = lines[i];
      final var parts = line.split(" ");

      var nullCount = 0;
      var doMerge = false;

      LongUnaryOperator nextOp;
      var nextFlip = false;
      if (parts[2].equals("acc")) {
        final var operand = Long.parseLong(parts[4]);
        nextOp = x -> Math.subtractExact(x, operand);
      } else {
        final var operand = Long.parseLong(parts[2]);
        nextOp = x -> Math.subtractExact(operand, x);
        nextFlip = true;
      }

      if (parts.length == 5) {
        // assume that the final instruction (i.e. the first in the input) is conditional
        op = op.andThen(nextOp);
        flip ^= nextFlip;
      } else if (parts.length == 9) {
        var comp = Long.parseLong(parts[8]);
        var compMin = parts[7].equals(">") ? comp + 1 : Long.MIN_VALUE;
        var compMax = parts[7].equals("<") ? comp - 1 : Long.MAX_VALUE;

        var compInvMin = parts[7].equals(">") ? Long.MIN_VALUE : comp;
        var compInvMax = parts[7].equals("<") ? Long.MAX_VALUE : comp;

        final var rangesSizeCopy = ranges.size();
        for (var j = 0; j < rangesSizeCopy; j += 2) {
          long min = op.applyAsLong(ranges.get(j));
          long max = op.applyAsLong(ranges.get(j + 1));

          if (flip) {
            var tmp = max;
            max = min;
            min = tmp;
          }

          final var minInvert = nextOp.applyAsLong(nextFlip ? max : min);
          final var maxInvert = nextOp.applyAsLong(nextFlip ? min : max);

          // if it takes this branch
          final var invertIntersectionMin = Math.max(minInvert, compMin);
          final var invertIntersectionMax = Math.min(maxInvert, compMax);
          if (invertIntersectionMax >= invertIntersectionMin) {
            doMerge = true;
            ranges.set(j, invertIntersectionMin);
            ranges.set(j + 1, invertIntersectionMax);
          } else {
            nullCount++;
            ranges.set(j, null);
            ranges.set(j + 1, null);
          }

          // if it doesn't take this branch
          final var intersectionMin = Math.max(min, compInvMin);
          final var intersectionMax = Math.min(max, compInvMax);
          if (intersectionMax >= intersectionMin) {
            ranges.add(intersectionMin);
            ranges.add(intersectionMax);
          }
        }

        if (nullCount > 0) {
          final var newRanges = new ArrayList<Long>(ranges.size() - nullCount * 2);
          for (var j = 0; j < ranges.size(); j += 2) {
            var min = ranges.get(j);
            if (min != null) {
              newRanges.add(min);
              newRanges.add(ranges.get(j + 1));
            }
          }

          ranges = newRanges;
        }

        if (doMerge) {
          ranges = mergeRanges(ranges);
        }

        op = LongUnaryOperator.identity();
        flip = false;
      }
    }

    var count = 0L;
    for (var i = 0; i < ranges.size(); i += 2) {
      final long min = ranges.get(i);
      final long max = ranges.get(i + 1);

      count += (max - min) + 1;
    }

    return count;
  }

  private static List<Long> mergeRanges(final List<Long> ranges) {
    // TODO: it doesn't merge some ranges

    final var merged = new ArrayList<Long>(ranges.size());

    long firstMin = ranges.getFirst();
    long firstMax = ranges.get(1);

    var hasMerged = false;

    for (var i = 2; i < ranges.size(); i += 2) {
      final long min = ranges.get(i);
      final long max = ranges.get(i + 1);

      if ((firstMin <= max + 1) && (min <= firstMax + 1)) {
        firstMin = Math.min(firstMin, min);
        firstMax = Math.max(firstMax, max);

        hasMerged = true;
      } else {
        merged.add(min);
        merged.add(max);
      }
    }

    if (hasMerged) {
      merged.add(firstMin);
      merged.add(firstMax);
      return mergeRanges(merged);
    }

    return ranges;
  }
}
