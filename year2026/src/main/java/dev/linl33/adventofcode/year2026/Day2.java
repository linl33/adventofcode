package dev.linl33.adventofcode.year2026;

import dev.linl33.adventofcode.lib.solution.ByteBufferAdventSolution;
import dev.linl33.adventofcode.lib.solution.NullBufferedReaderSolution;
import dev.linl33.adventofcode.lib.solution.ResourceIdentifier;
import org.jetbrains.annotations.NotNull;

import java.nio.ByteBuffer;

public class Day2 extends AdventSolution2026<Integer, Integer> implements ByteBufferAdventSolution<Integer, Integer>, NullBufferedReaderSolution<Integer, Integer> {
  private static final String WAYPOINTS_STR = "roygbv";
  private static final char[] WAYPOINTS = WAYPOINTS_STR.toCharArray();
  private static final int[] WAYPOINTS_MAX_ORDER = {
    WAYPOINTS[0] - 'a',
    WAYPOINTS[5] - 'a',
    WAYPOINTS[4] - 'a',
    WAYPOINTS[3] - 'a',
    WAYPOINTS[2] - 'a',
    WAYPOINTS[1] - 'a',
  };

  private static final int[] WAYPOINTS_INDEX = {
    'a',
    4, // b
    'c',
    'd',
    'e',
    'f',
    3, // g
    'h',
    'i',
    'j',
    'k',
    'l',
    'm',
    'n',
    1, // o
    'p',
    'q',
    0, // r
    's',
    't',
    'u',
    5, // v
    'w',
    'x',
    2, // y
    'z',
  };

  static void main() {
    new Day2().runAndPrintAll();
  }

  @Override
  public Integer part1(@NotNull ResourceIdentifier identifier) throws Exception {
    return ByteBufferAdventSolution.super.part1(identifier);
  }

  @Override
  public Integer part2(@NotNull ResourceIdentifier identifier) throws Exception {
    return ByteBufferAdventSolution.super.part2(identifier);
  }

  @Override
  public Integer part1(final @NotNull ByteBuffer byteBuffer) {
    final var length = byteBuffer.limit() - 1;

    var totalDistance = 0;
    var currWaypoint = WAYPOINTS[0] - 'a';
    for (var i = 0; i < length; i++) {
      final var nextWaypoint = byteBuffer.get() - 'a';
      final var nextWaypointIdx = WAYPOINTS_INDEX[nextWaypoint];
      var distance = nextWaypointIdx - WAYPOINTS_INDEX[currWaypoint];
      if (distance <= 0) {
        distance += WAYPOINTS.length;
      }

      totalDistance += distance;
      currWaypoint = nextWaypoint;
    }

    return totalDistance;
  }

  @Override
  public Integer part2(final @NotNull ByteBuffer byteBuffer) {
    final var length = byteBuffer.limit() - 1;

    var instructionSet = 0;
    for (var i = 0; i < length; i++) {
      instructionSet |= 1 << (byteBuffer.get() - 'a');
    }

    var totalDistance = (length - Integer.bitCount(instructionSet)) * WAYPOINTS_MAX_ORDER.length;
    var deltaDistance = WAYPOINTS_MAX_ORDER.length;

    for (int i = 0; i < WAYPOINTS_MAX_ORDER.length; i++) {
      final var w = WAYPOINTS_MAX_ORDER[i];
      if (((instructionSet >>> w) & 1) != 0) {
        totalDistance += deltaDistance;
        deltaDistance = WAYPOINTS_MAX_ORDER.length - 1;
      } else {
        deltaDistance--;
      }
    }

    return totalDistance;
  }
}
