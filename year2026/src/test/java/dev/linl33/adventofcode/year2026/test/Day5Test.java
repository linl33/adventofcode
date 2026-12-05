package dev.linl33.adventofcode.year2026.test;

import dev.linl33.adventofcode.lib.solution.AdventSolution;
import dev.linl33.adventofcode.testlib.AdventSolutionTest;
import dev.linl33.adventofcode.year2026.Day5;

import java.util.Map;

public class Day5Test implements AdventSolutionTest<Integer, Integer> {
  @Override
  public AdventSolution<Integer, Integer> newSolutionInstance() {
    return new Day5();
  }

  @Override
  public Map<Object, Integer> getPart1Cases() {
    return Map.of(
      newSolutionInstance().getPart1Resource(), 27797,
      "day5test1", 4268
    );
  }

  @Override
  public Map<Object, Integer> getPart2Cases() {
    return Map.of(
      newSolutionInstance().getPart2Resource(), 37974037,
      "day5test1", 35332647
    );
  }
}
