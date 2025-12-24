package dev.linl33.adventofcode.year2025;

import dev.linl33.adventofcode.jmh.JmhBenchmarkOption;
import dev.linl33.adventofcode.lib.point.Point2D;
import org.jetbrains.annotations.NotNull;

import java.io.BufferedReader;
import java.util.*;

public class Day9 extends AdventSolution2025<Long, Integer> {
  static void main() {
//    new Day9().runAndPrintAll();

//    new Day9().print(SolutionPart.PART_1, new ClasspathResourceIdentifier("day9test1"));
//    new Day9().print(SolutionPart.PART_1, new ClasspathResourceIdentifier("day9"));
//    new Day9().print(SolutionPart.PART_2, new ClasspathResourceIdentifier("day9test1"));
//    new Day9().print(SolutionPart.PART_2, new ClasspathResourceIdentifier("day9"));

//    new Day9().benchmark(JmhBenchmarkOption.PART_2);
    new Day9().benchmark(JmhBenchmarkOption.PART_2, JmhBenchmarkOption.PERF_PROFILE);
//    new Day9().benchmark(JmhBenchmarkOption.PART_2, JmhBenchmarkOption.PROFILE);
  }

  @Override
  public Long part1(@NotNull BufferedReader reader) {
    var lines = reader.lines().toArray(String[]::new);

    var parsed = new ArrayList<Point2D>(lines.length);
    var max = 0L;

    for (var i = 0; i < lines.length; i++) {
      var line = lines[i];
//      System.out.println(line);

      var sep = line.indexOf(',');
      var pt = new Point2D(Integer.parseInt(line, 0, sep, 10), Integer.parseInt(line, sep + 1, line.length(), 10));
      parsed.add(pt);

      for (int j = 0; j < i; j++) {
        var ptOther = parsed.get(j);

        var xExtant = Math.abs(pt.x() - ptOther.x()) + 1;
        var yExtant = Math.abs(pt.y() - ptOther.y()) + 1;
        var area = Math.multiplyFull(xExtant, yExtant);
        max = Math.max(max, area);
      }
    }

    return max;
  }

  @Override
  public Integer part2(@NotNull BufferedReader reader) {
    final var lines = reader.lines().toArray(String[]::new);

    final var parsed = new ArrayList<Point2D>(lines.length);

//    var boundaryV = new LinkedHashSet<Point2D>();
//    var boundaryH = new LinkedHashSet<Point2D>();
//    var toRemove = new HashSet<Point2D>();

//    var rowPoints = new LinkedHashMap<Integer, List<Integer>>();
//    var rowPoints = new HashMap<Integer, List<Integer>>();
    final var rowPointsArr = (List<Integer>[]) new List[100_000];
//    var colPoints = new LinkedHashMap<Integer, List<Integer>>();
//    var colPoints = new HashMap<Integer, List<Integer>>();
    final var colPointsArr = (List<Integer>[]) new List[100_000];

    var minX = Integer.MAX_VALUE;
    var maxX = Integer.MIN_VALUE;
    var minY = Integer.MAX_VALUE;
    var maxY = Integer.MIN_VALUE;

    for (var i = 0; i < lines.length; i++) {
      final var line = lines[i];
      final var sep = line.indexOf(',');
      final var pt = new Point2D(Integer.parseInt(line, 0, sep, 10), Integer.parseInt(line, sep + 1, line.length(), 10));
      parsed.add(pt);

      if (colPointsArr[pt.x()] == null) {
        colPointsArr[pt.x()] = new ArrayList<>();
      }

      if (rowPointsArr[pt.y()] == null) {
        rowPointsArr[pt.y()] = new ArrayList<>();
      }

      minX = Math.min(minX, pt.x());
      maxX = Math.max(maxX, pt.x());
      minY = Math.min(minY, pt.y());
      maxY = Math.max(maxY, pt.y());
    }

//    xSet.forEach(x -> colPointsArr[x] = new ArrayList<>());
//    ySet.forEach(y -> rowPointsArr[y] = new ArrayList<>());

    var start = -1;
    Point2D d;
    Point2D d2;
    do {
      start++;
      d = getDir(parsed.get((start - 1 + lines.length) % lines.length), parsed.get(start));
      d2 = getDir(parsed.get(start), parsed.get((start + 1) % lines.length));
    } while (!isConvex(d, d2));

    for (var i = start; i < lines.length + start; i++) {
      var ptPrev = parsed.get((i - 1 + lines.length) % lines.length);
      var pt = parsed.get(i % lines.length);
      var ptNext = parsed.get((i + 1) % lines.length);

      if (pt.y() == ptNext.y()) {
        final var loops = Math.abs(pt.x() - ptNext.x()) + 1;
        final var delta = Integer.signum(ptNext.x() - pt.x());

        for (int j = 0, x = pt.x(); j < loops; j++, x += delta) {
          if (colPointsArr[x] != null) {
            colPointsArr[x].add(pt.y());
          }
        }
      }

      if (pt.x() == ptNext.x()) {
        final var loops = Math.abs(pt.y() - ptNext.y()) + 1;
        final var delta = Integer.signum(ptNext.y() - pt.y());

        for (int j = 0, y = pt.y(); j < loops; j++, y += delta) {
          if (rowPointsArr[y] != null) {
            rowPointsArr[y].add(pt.x());
          }
        }
      }

      final var dir = getDir(ptPrev, pt);
      final var dirNext = getDir(pt, ptNext);

//      if (dir.equals(dirNext)) {
//        throw new IllegalStateException();
//      }

      if (!isConvex(dir, dirNext)) {
        colPointsArr[pt.x()].removeLast();
        rowPointsArr[pt.y()].removeLast();
      }
    }

//    System.out.println(lines.length);
//    System.out.println(rowPoints.keySet().stream().mapToInt(Integer::intValue).summaryStatistics());
//    System.out.println(colPoints.keySet().stream().mapToInt(Integer::intValue).summaryStatistics());
//
//    var m = new IdentityHashMap<List<Integer>, Void>();
////    var m = new HashMap<List<Integer>, Void>();
//    Arrays.stream(rowPointsArr).forEach(v -> m.put(v, null));
//    System.out.println(m.size());
//
//    m.clear();
//    Arrays.stream(colPointsArr).forEach(v -> m.put(v, null));
//    System.out.println(m.size());

//    rowPoints.forEach((_, v) -> {
//      if (v.size() % 2 != 0) {
//        throw new IllegalStateException();
//      }
////      if (v.size() > 2) {
////        System.out.println(v);
////        for (var i = 0; i < v.size(); i++) {
////          System.out.print(Integer.signum(v.get((i + 1) % v.size()) - v.get(i)) + " ");
////        }
////        System.out.println();
////      }
//    });
//    rowPoints.forEach((k, v) -> Collections.sort(v));
//    rowPoints.replaceAll((_, v) -> v.get(0) < v.get(1) ? v : v.reversed());
    for (int y = minY; y <= maxY; y++) {
      if (rowPointsArr[y] != null && rowPointsArr[y].get(0) > rowPointsArr[y].get(1)) {
        rowPointsArr[y] = rowPointsArr[y].reversed();
      }
    }

//    for (var pt : boundaryH) {
//      colPoints.compute(pt.x(), (k, v) -> v == null ? new ArrayList<>() : v).add(pt.y());
//    }
//    colPoints.forEach((_, v) -> {
//      if (v.size() % 2 != 0) {
//        throw new IllegalStateException();
//      }
//    });
//    colPoints.forEach((k, v) -> Collections.sort(v));
//    colPoints.replaceAll((_, v) -> v.get(0) < v.get(1) ? v : v.reversed());
    for (var x = minX; x <= maxX; x++) {
      if (colPointsArr[x] != null && colPointsArr[x].get(0) > colPointsArr[x].get(1)) {
        colPointsArr[x] = colPointsArr[x].reversed();
      }
    }

    var max = 0;
    for (var i = 0; i < lines.length; i++) {
      var pt = parsed.get(i);

      for (var j = 0; j < i; j++) {
        var ptOther = parsed.get(j);

        var xExtant = Math.abs(pt.x() - ptOther.x()) + 1;
        var yExtant = Math.abs(pt.y() - ptOther.y()) + 1;
        if (Math.multiplyFull(xExtant, yExtant) < max) {
          continue;
        }

        final var xMin = Math.min(pt.x(), ptOther.x());
        final var xMax = xMin ^ pt.x() ^ ptOther.x();
        final var yMin = Math.min(pt.y(), ptOther.y());
        final var yMax = yMin ^ pt.y() ^ ptOther.y();

        final var rowSegmentYMin = rowPointsArr[yMin];
        final var rowSegmentYMax = rowPointsArr[yMax];
        final var colSegmentXMin = colPointsArr[xMin];
        final var colSegmentXMax = colPointsArr[xMax];

        if (rowSegmentYMin == null || rowSegmentYMax == null || colSegmentXMin == null || colSegmentXMax == null) {
          continue;
        }

        var validYMin = false;
        for (int k = 0; k < rowSegmentYMin.size(); k += 2) {
          var segment = rowSegmentYMin.get(k);
          var segment2 = rowSegmentYMin.get(k + 1);
          if (xMin >= segment && xMax <= segment2) {
            validYMin = true;
            break;
          }
        }
        if (!validYMin) {
          continue;
        }

        var validYMax = false;
        for (int k = 0; k < rowSegmentYMax.size(); k += 2) {
          var segment = rowSegmentYMax.get(k);
          var segment2 = rowSegmentYMax.get(k + 1);
          if (xMin >= segment && xMax <= segment2) {
            validYMax = true;
            break;
          }
        }
        if (!validYMax) {
          continue;
        }

        var validXMin = false;
        for (int k = 0; k < colSegmentXMin.size(); k += 2) {
          var segment = colSegmentXMin.get(k);
          var segment2 = colSegmentXMin.get(k + 1);
          if (yMin >= segment && yMax <= segment2) {
            validXMin = true;
            break;
          }
        }
        if (!validXMin) {
          continue;
        }

        var validXMax = false;
        for (int k = 0; k < colSegmentXMax.size(); k += 2) {
          var segment = colSegmentXMax.get(k);
          var segment2 = colSegmentXMax.get(k + 1);
          if (yMin >= segment && yMax <= segment2) {
            validXMax = true;
            break;
          }
        }
        if (!validXMax) {
          continue;
        }

        final var area = xExtant * yExtant;
        max = Math.max(max, area);
      }
    }

    return max;
  }

  private static boolean isConvex(final Point2D inEdge, final Point2D outEdge) {
    return outEdge.x() == -inEdge.y() && outEdge.y() == inEdge.x();
  }

  private static Point2D getDir(final Point2D pt, final Point2D ptNext) {
    return new Point2D(Integer.signum(ptNext.x() - pt.x()), Integer.signum(ptNext.y() - pt.y()));
  }
}
