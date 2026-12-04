package dev.linl33.adventofcode.year2026;

import org.jetbrains.annotations.NotNull;

import java.io.BufferedReader;

public class Day4 extends AdventSolution2026<Integer, Integer> {
  private static final int MAX_LENGTH = 20_000;

  static void main() {
    new Day4().runAndPrintAll();
  }

  @Override
  public Integer part1(@NotNull BufferedReader reader) {
    var lines = reader.lines().toArray(String[]::new);
    return countTotalInstructions(lines);
  }

  @Override
  public Integer part2(@NotNull BufferedReader reader) {
    var lines = reader.lines().toArray(String[]::new);
    return countTotalInstructions(new String[] { String.join("", lines) });
  }

  private static int countTotalInstructions(final String[] lines) {
    final var lineArr = new char[MAX_LENGTH];
    final var minInstruction = new char[MAX_LENGTH];
    final var knownIdx = new int[MAX_LENGTH];
    var total = 0;

    for (var i = 0; i < lines.length; i++) {
      final var line = lines[i];
      line.getChars(0, line.length(), lineArr, 0);

      var count = 0;
      for (var j = 0; j < line.length(); j++) {
        if (lineArr[j] != '?') {
          knownIdx[count++] = j;
        }
      }
      final var knownIdxCount = count;

      iLength:
      for (int instructionLength = 1; instructionLength <= line.length(); instructionLength++) {
        System.arraycopy(lineArr, 0, minInstruction, 0, instructionLength);

        for (var j = 0; j < knownIdxCount; j++) {
          final var idx = knownIdx[j];
          final var c = lineArr[idx];

          final var mod = idx % instructionLength;
          if (minInstruction[mod] == '?') {
            minInstruction[mod] = c;
          } else if (minInstruction[mod] != c) {
            continue iLength;
          }
        }

        total += instructionLength;
        break;
      }
    }

    return total;
  }
}
