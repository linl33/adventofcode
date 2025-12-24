package dev.linl33.adventofcode.year2025.test;

import dev.linl33.adventofcode.lib.solution.AdventSolution;
import dev.linl33.adventofcode.testlib.AdventSolutionTest;
import dev.linl33.adventofcode.year2025.Day9;

import java.util.Map;

public class Day9Test implements AdventSolutionTest<Long, Integer> {
  @Override
  public AdventSolution<Long, Integer> newSolutionInstance() {
    return new Day9();
  }

  @Override
  public Map<Object, Long> getPart1Cases() {
    return Map.of(
      newSolutionInstance().getPart1Resource(), 4771508457L,
      "day9test1", 50L
    );
  }

  @Override
  public Map<Object, Integer> getPart2Cases() {
    return Map.of(
      newSolutionInstance().getPart2Resource(), 1539809693,
      "day9test1", 24
    );
  }
}
