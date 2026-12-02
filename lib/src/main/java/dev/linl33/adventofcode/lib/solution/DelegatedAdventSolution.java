package dev.linl33.adventofcode.lib.solution;

import dev.linl33.adventofcode.lib.benchmark.AdventSolutionBenchmark;
import dev.linl33.adventofcode.lib.benchmark.BenchmarkOption;
import org.jetbrains.annotations.NotNull;

public abstract class DelegatedAdventSolution<T1, T2> extends AbsAdventSolution<T1, T2> implements AdventSolutionBenchmark<T1, T2> {
  private final AbsAdventSolution<T1, T2> target;

  public DelegatedAdventSolution(AbsAdventSolution<T1, T2> target) {
    this.target = target;
  }

  @Override
  public int getYear() {
    return target.getYear();
  }

  @Override
  public int getDay() {
    return target.getDay();
  }

  @Override
  public @NotNull ResourceIdentifier getPart1Resource() {
    return target.getPart1Resource();
  }

  @Override
  public @NotNull ResourceIdentifier getPart2Resource() {
    return target.getPart2Resource();
  }

  @Override
  public ResourceService getResourceService() {
    return target.getResourceService();
  }

  @Override
  public void setResourceService(ResourceService resourceService) {
    target.setResourceService(resourceService);
  }

  @Override
  public void benchmark(BenchmarkOption... options) {
    if (target instanceof AdventSolutionBenchmark<?, ?> targetWithBenchmark) {
      targetWithBenchmark.benchmark(options);
      return;
    }

    throw new UnsupportedOperationException();
  }
}
