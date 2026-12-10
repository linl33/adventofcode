package dev.linl33.adventofcode.year2026;

import dev.linl33.adventofcode.lib.graph.GraphUtil;
import dev.linl33.adventofcode.lib.point.Point2D;
import dev.linl33.adventofcode.lib.util.AdventUtil;
import org.jetbrains.annotations.NotNull;

import java.io.BufferedReader;
import java.util.*;
import java.util.function.ToIntFunction;
import java.util.stream.Stream;

public class Day10 extends AdventSolution2026<Long, Long> {
  private static final Point2D[] ORTHOGONAL_VECTORS = {
    new Point2D(0, -1),
    new Point2D(0, 1),
    new Point2D(-1, 0),
    new Point2D(1, 0),
  };

  static void main() {
    new Day10().runAndPrintAll();
  }

  @Override
  public Long part1(@NotNull BufferedReader reader) throws Exception {
    return solve(reader, false);
  }

  @Override
  public Long part2(@NotNull BufferedReader reader) throws Exception {
    return solve(reader, true);
  }

  private static long solve(final BufferedReader reader, final boolean useBroadcast) {
    return AdventUtil
      .readInputGrouped(reader)
      .map((final Stream<String> region) -> region.toArray(String[]::new))
      .mapToLong((final String[] region) -> {
        final var width = region[0].length();
        final var height = region.length;

        final var regionMap = new HashSet<Point2D>();
        final var startingPoints = new ArrayList<Point2D>();
        final var shelters = new ArrayList<Point2D>();

        for (var y = 0; y < height; y++) {
          for (var x = 0; x < width; x++) {
            final var c = region[y].charAt(x);
            if (c == '#') {
              continue;
            }
            final var pt = new Point2D(x, y);
            regionMap.add(pt);

            if (c == '@') {
              startingPoints.add(pt);
            } else if (c == 'S') {
              shelters.add(pt);
            }
          }
        }

        // SSSP from shelters
        final var distances = new HashMap<Point2D, Integer>();
        final var queue = new ArrayDeque<Point2D>();

        shelters.forEach((s) -> {
          queue.offer(s);
          distances.put(s, 0);
        });

        while (!queue.isEmpty()) {
          final var next = queue.poll();
          final var nextDistance = distances.get(next);

          for (final var vector : ORTHOGONAL_VECTORS) {
            final var neighbor = next.translate(vector);
            if (regionMap.contains(neighbor) && !distances.containsKey(neighbor)) {
              distances.put(neighbor, nextDistance + 1);
              queue.add(neighbor);
            }
          }
        }

        int regionDistance;
        if (!useBroadcast) {
          regionDistance = 0;
          for (int i = 0; i < startingPoints.size(); i++) {
            regionDistance += distances.get(startingPoints.get(i));
          }
        } else {
          final var neighborsCache = new HashMap<Point2D, Point2D[]>();

          final var path = GraphUtil.aStar(
            startingPoints,
            shelters,
            (curr) -> {
              final var neighbors = new ArrayList<List<Point2D>>(4);
              for (var i = 0; i < ORTHOGONAL_VECTORS.length; i++) {
                neighbors.add(new ArrayList<>(curr.size()));
              }

              for (var i = 0; i < curr.size(); i++) {
                var ptNeighbors = neighborsCache.computeIfAbsent(curr.get(i), (pt) -> {
                  final var arr = new Point2D[ORTHOGONAL_VECTORS.length];
                  for (var j = 0; j < ORTHOGONAL_VECTORS.length; j++) {
                    final var translated = pt.translate(ORTHOGONAL_VECTORS[j]);
                    arr[j] = regionMap.contains(translated) ? translated : pt;
                  }

                  return arr;
                });

                for (var j = 0; j < ORTHOGONAL_VECTORS.length; j++) {
                  neighbors.get(j).add(ptNeighbors[j]);
                }
              }

              return neighbors;
            },
            (ToIntFunction<List<Point2D>>) (curr) -> {
              var maxH = 0;
              for (var i = 0; i < curr.size(); i++) {
                maxH = Math.max(maxH, distances.get(curr.get(i)));
              }
              return maxH;
            }
          );

          regionDistance = path.orElseThrow().length();
        }

        return regionDistance;
      })
      .reduce((left, right) -> left * right)
      .orElseThrow();
  }
}
