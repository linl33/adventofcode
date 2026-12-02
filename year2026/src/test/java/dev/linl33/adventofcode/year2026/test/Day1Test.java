package dev.linl33.adventofcode.year2026.test;

import dev.linl33.adventofcode.lib.solution.AdventSolution;
import dev.linl33.adventofcode.testlib.AdventSolutionTest;
import dev.linl33.adventofcode.year2026.Day1;
import org.junit.jupiter.params.Parameter;
import org.junit.jupiter.params.ParameterizedClass;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Map;

@ParameterizedClass
@ValueSource(classes = { Day1.class, Day1.ByStream.class })
public class Day1Test implements AdventSolutionTest<Integer, Integer> {
  @Parameter
  Class<AdventSolution<Integer, Integer>> clazz;

  @Override
  public AdventSolution<Integer, Integer> newSolutionInstance() {
    try {
      return clazz.getConstructor().newInstance();
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  @Override
  public Map<Object, Integer> getPart1Cases() {
    return Map.of(
      newSolutionInstance().getPart1Resource(), 225441216,
      "day1test1", 186276
    );
  }

  @Override
  public Map<Object, Integer> getPart2Cases() {
    return Map.of(
      newSolutionInstance().getPart2Resource(), 62025920,
      "day1test1", 193050
    );
  }
}
