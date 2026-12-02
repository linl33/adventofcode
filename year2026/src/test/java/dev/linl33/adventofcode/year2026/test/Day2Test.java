package dev.linl33.adventofcode.year2026.test;

import dev.linl33.adventofcode.lib.solution.AdventSolution;
import dev.linl33.adventofcode.testlib.AdventSolutionTest;
import dev.linl33.adventofcode.year2026.Day2;

import java.util.Map;

public class Day2Test implements AdventSolutionTest<Integer, Integer> {
  @Override
  public AdventSolution<Integer, Integer> newSolutionInstance() {
    return new Day2();
  }

  @Override
  public Map<Object, Integer> getPart1Cases() {
    return Map.of(
      newSolutionInstance().getPart1Resource(), 3384,
      "day2test1", 16,
      "day2test2", 16,
      "string:roygbv\n", 11,
      "string:vbgyor\n", 30,
      "string:vvvvvv\n", 35
    );
  }

  @Override
  public Map<Object, Integer> getPart2Cases() {
    return Map.of(
      newSolutionInstance().getPart2Resource(), 5587,
      "day2test2", 32,
      "day2test1", 25,
      "string:vrvbvg\n", 33,
      "string:groovyyoyo\n", 55,
      "string:roygbvroygbvroygbv\n", 103
    );
  }
}
