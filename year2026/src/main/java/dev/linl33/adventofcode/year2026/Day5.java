package dev.linl33.adventofcode.year2026;

import org.jetbrains.annotations.NotNull;

import java.io.BufferedReader;
import java.util.Arrays;
import java.util.function.IntUnaryOperator;

public class Day5 extends AdventSolution2026<Integer, Integer> {
  private static final int MAX_VALUE = 10_000;

  private static final short[][] APPEND = new short[10][MAX_VALUE];
  private static final short[] OCT = new short[MAX_VALUE];
  private static final short[] BKSP = new short[MAX_VALUE];
  private static final short[][][] REMAP = new short[10][10][MAX_VALUE];

  static {
    for (var i = 1; i < 10; i++) {
      APPEND[i] = new short[MAX_VALUE];
      for (var j = 0; j < MAX_VALUE; j++) {
        APPEND[i][j] = (short) Math.min(10 * j + i, MAX_VALUE);
      }
    }

    for (var i = 0; i < MAX_VALUE; i++) {
      OCT[i] = (short) Math.min(toOctal(i), MAX_VALUE);
      BKSP[i] = (short) (i / 10);
    }

    final var map = new int[10];
    for (var i = 0; i < 10; i++) {
      map[i] = i;
    }
    for (var from = 0; from < 10; from++) {
      for (var to = 0; to < 10; to++) {
        REMAP[from][to] = new short[MAX_VALUE];

        map[from] = to;
        for (var i = 0; i < MAX_VALUE; i++) {
          REMAP[from][to][i] = (short) mapDigit(i, map);
        }
        map[from] = from;
      }
    }
  }

  static void main() {
    new Day5().runAndPrintAll();
  }

  @Override
  public Integer part1(@NotNull BufferedReader reader) {
    return solve(reader, 3);
  }

  @Override
  public Integer part2(@NotNull BufferedReader reader) {
    return solve(reader, MAX_VALUE);
  }

  private static int solve(final BufferedReader reader, final int btnPressLimit) {
    final var line = reader.lines().findFirst().orElseThrow();
    final var btns = line.split(" ");
    final var parsed = Arrays.stream(btns).map(Day5::parseBtn).toArray(IntUnaryOperator[]::new);

    return findByBfs(parsed, btnPressLimit);
  }

  private static int findByBfs(final IntUnaryOperator[] btns, final int depthLimit) {
    final var found = new int[MAX_VALUE];
    final var foundSet = new long[Math.ceilDiv(MAX_VALUE, Long.SIZE)];
    var foundCount = 1;
    var start = 0;

    for (var d = 0; d < depthLimit; d++) {
      final var currFoundCount = foundCount;
      for (var btnIdx = 0; btnIdx < btns.length; btnIdx++) {
        for (var i = start; i < currFoundCount; i++) {
          final var nextValue = btns[btnIdx].applyAsInt(found[i]);
          if (nextValue < MAX_VALUE && ((foundSet[nextValue / Long.SIZE] >>> (nextValue % Long.SIZE)) & 1L) == 0L) {
            foundSet[nextValue / Long.SIZE] |= 1L << (nextValue % Long.SIZE);
            found[foundCount++] = nextValue;
          }
        }
      }

      if (currFoundCount == foundCount) {
        break;
      }

      start = currFoundCount;
    }

    var sum = 0;
    for (var i = 0; i < foundCount; i++) {
      sum += found[i];
    }

    return sum;
  }

  private static IntUnaryOperator parseBtn(final String btn) {
    if (btn.equals("[oct]")) {
      return (x) -> OCT[x];
    }

    if (btn.equals("[bksp]")) {
      return (x) -> BKSP[x];
    }

    // [*A] or [/A]
    if (btn.charAt(1) == '*' || btn.charAt(1) == '/') {
      final var operand = btn.charAt(2) - '0';

      if (btn.charAt(1) == '*') {
        if (operand == 2) {
          return (x) -> x * 2;
        } else if (operand == 3) {
          return (x) -> x * 2 + x;
        } else if (operand == 4) {
          return (x) -> x * 4;
        } else if (operand == 5) {
          return (x) -> x * 4 + x;
        } else if (operand == 6) {
          return (x) -> x * 4 + x * 2;
        } else if (operand == 7) {
          return (x) -> x * 8 - x;
        } else if (operand == 8) {
          return (x) -> x * 8;
        } else if (operand == 9) {
          return (x) -> x * 8 + x;
        }
      } else {
        // let compiler optimize divisions
        if (operand == 2) {
          return (x) -> x / 2;
        } else if (operand == 3) {
          return (x) -> x / 3;
        } else if (operand == 4) {
          return (x) -> x / 4;
        } else if (operand == 5) {
          return (x) -> x / 5;
        } else if (operand == 6) {
          return (x) -> x / 6;
        } else if (operand == 7) {
          return (x) -> x / 7;
        } else if (operand == 8) {
          return (x) -> x / 8;
        } else if (operand == 9) {
          return (x) -> x / 9;
        }
      }
    }

    // [A->B]
    if (btn.charAt(2) == '-') {
      final var remap = REMAP[btn.charAt(1) - '0'][btn.charAt(4) - '0'];
      return (x) -> remap[x];
    }

    // [A]
    final var appendMap = APPEND[btn.charAt(1) - '0'];
    return (x) -> appendMap[x];
  }

  private static int toOctal(final int x) {
    var num = 0;
    for (var i = 12; i >= 0; i -= 3) {
      num = num * 10 + ((x >> i) & 0b111);
    }

    return num;
  }

  private static int mapDigit(final int x, final int[] map) {
    var num = 0;

    for (var i = 1000; i > 1; i /= 10) {
      if (x < i) {
        continue;
      }

      num = num * 10 + map[(x / i) % 10];
    }

    return num * 10 + map[x % 10];
  }
}
