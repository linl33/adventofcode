package dev.linl33.adventofcode.year2026.test;

import dev.linl33.adventofcode.lib.solution.AdventSolution;
import dev.linl33.adventofcode.testlib.AdventSolutionTest;
import dev.linl33.adventofcode.year2026.Day8;

import java.util.Map;

public class Day8Test implements AdventSolutionTest<String, String> {
  @Override
  public AdventSolution<String, String> newSolutionInstance() {
    return new Day8();
  }

  @Override
  public Map<Object, String> getPart1Cases() {
    return Map.of(
      newSolutionInstance().getPart1Resource(), "jbcdhvdfvbcdfnjb",
      "day8test1", "dceacbed"
    );
  }

  @Override
  public Map<Object, String> getPart2Cases() {
    return Map.of(
      newSolutionInstance().getPart2Resource(), "fdhvnjbbvfnjbcdh",
      "day8test1", "edebcaac"
    );
  }
}
