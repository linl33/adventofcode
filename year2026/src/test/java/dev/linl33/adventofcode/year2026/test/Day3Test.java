package dev.linl33.adventofcode.year2026.test;

import dev.linl33.adventofcode.lib.solution.AdventSolution;
import dev.linl33.adventofcode.testlib.AdventSolutionTest;
import dev.linl33.adventofcode.year2026.Day3;

import java.util.Map;

public class Day3Test implements AdventSolutionTest<Integer, Integer> {
  @Override
  public AdventSolution<Integer, Integer> newSolutionInstance() {
    return new Day3();
  }

  @Override
  public Map<Object, Integer> getPart1Cases() {
    return Map.ofEntries(
      Map.entry(newSolutionInstance().getPart1Resource(), 300),
      Map.entry("day3test1", 1),
      Map.entry("day3test2", 1),
      Map.entry("day3test3", 1),
      Map.entry("day3test4", 1),
      Map.entry("day3test5", 2),
      Map.entry("day3test6", 2),
      Map.entry("day3test7", 2),
      Map.entry("day3test8", 2),
      Map.entry("day3test9", 5),
      Map.entry("day3test10", 30)
    );
  }

  @Override
  public Map<Object, Integer> getPart2Cases() {
    return Map.ofEntries(
      Map.entry(newSolutionInstance().getPart1Resource(), 1219),
      Map.entry("day3test11", 1),
      Map.entry("day3test12", 1),
      Map.entry("day3test13", 1),
      Map.entry("day3test14", 1),
      Map.entry("day3test15", 6),
      Map.entry("day3test16", 6),
      Map.entry("day3test17", 5),
      Map.entry("day3test18", 196)
    );
  }
}
