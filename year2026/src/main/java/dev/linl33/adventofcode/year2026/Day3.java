package dev.linl33.adventofcode.year2026;

import dev.linl33.adventofcode.lib.point.Point2D;
import org.jetbrains.annotations.NotNull;

import java.io.BufferedReader;

public class Day3 extends AdventSolution2026<Integer, Integer> {
  static void main() {
    new Day3().runAndPrintAll();
  }

  @Override
  public Integer part1(@NotNull final BufferedReader reader) {
    final var lines = reader.lines().toArray(String[]::new);
    final var pointsXArr = new int[lines.length];

    var count = 0;
    for (var y = 0; y < lines.length; y++) {
      final var row = lines[y];
      var rowCount = -1;

      for (var x = 0; x < lines.length; x++) {
        if (row.charAt(x) == '#') {
          pointsXArr[++rowCount] = x;

          for (var i = rowCount - 1; i >= 0; i--) {
            final var pt2X = pointsXArr[i];
            final var dim = x - pt2X;
            final var topY = y - dim;
            if (topY < 0) {
              break;
            }

            if (lines[topY].charAt(pt2X) == '#' && lines[topY].charAt(x) == '#') {
              count++;
            }
          }
        }
      }
    }

    return count;
  }

  @Override
  public Integer part2(@NotNull final BufferedReader reader) {
    final var lines = reader.lines().toArray(String[]::new);
    final var pointsArr = new Point2D[lines.length * lines.length];
    var pointsCount = -1;

    var count = 0;
    for (var y = 0; y < lines.length; y++) {
      final var row = lines[y];

      for (var x = 0; x < lines.length; x++) {
        if (row.charAt(x) == '#') {
          pointsArr[++pointsCount] = new Point2D(x, y);

          for (var i = 0; i < pointsCount; i++) {
            final var pt2 = pointsArr[i];
            if (pt2.x() >= x) {
              continue;
            }

            // note that x and y of v1 are always <= 0
            final var v1 = new Point2D(pt2.x() - x, pt2.y() - y);
            final var v2 = new Point2D(-v1.y(), v1.x());

            final var ptNext = v2.translate(x, y);
            final var ptNextNext = ptNext.translate(v1);

            // in this iteration order, not all 8 bounds checks are necessary
            if ((/* ptNext.x() | ptNext.y() | ptNextNext.x() | */ ptNextNext.y()) >= 0
              && ptNext.x() < lines.length
              /* && ptNext.y() < lines.length */
              /* && ptNextNext.x() < lines.length */
              /* && ptNextNext.y() < lines.length */
              && lines[ptNext.y()].charAt(ptNext.x()) == '#'
              && lines[ptNextNext.y()].charAt(ptNextNext.x()) == '#') {
              count++;
            }
          }
        }
      }
    }

    return count;
  }
}
