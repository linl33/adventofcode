package dev.linl33.adventofcode.year2026;

import dev.linl33.adventofcode.lib.solution.ByteBufferAdventSolution;
import dev.linl33.adventofcode.lib.solution.NullBufferedReaderSolution;
import dev.linl33.adventofcode.lib.solution.ResourceIdentifier;
import dev.linl33.adventofcode.lib.util.VectorIoUtil;
import org.jetbrains.annotations.NotNull;

import java.nio.ByteBuffer;

public class Day8 extends AdventSolution2026<String, String> implements ByteBufferAdventSolution<String, String>, NullBufferedReaderSolution<String, String> {
  static void main() {
    new Day8().runAndPrintAll();
  }

  @Override
  public String part1(@NotNull ResourceIdentifier identifier) throws Exception {
    return ByteBufferAdventSolution.super.part1(identifier);
  }

  @Override
  public String part2(@NotNull ResourceIdentifier identifier) throws Exception {
    return ByteBufferAdventSolution.super.part2(identifier);
  }

  @Override
  public String part1(@NotNull ByteBuffer byteBuffer) {
    return solve(byteBuffer, 0L);
  }

  @Override
  public String part2(@NotNull ByteBuffer byteBuffer) {
    return solve(byteBuffer, 100000000000000L);
  }

  private static String solve(final ByteBuffer byteBuffer, final long startOffset) {
    final var lines = new CharSequence[3];
    final var lineCount = new int[] { 0 };
    VectorIoUtil.readLines(byteBuffer, (line) -> {
      lines[lineCount[0]++] = line;
    });

    final var seed = lines[0].subSequence(6, lines[0].length());
    final var start = Integer.parseInt(lines[1], 16, lines[1].length(), 10);
    final var length = Integer.parseInt(lines[2], 17, lines[2].length(), 10);

    return generatePassword(seed, start + startOffset, length);
  }

  private static String generatePassword(final CharSequence seed, final long pwdStart, final int pwdLength) {
    final var password = new char[pwdLength];

    for (var i = 0; i < pwdLength; i++) {
      var n = pwdStart + i;
      while (n > seed.length()) {
        final var nStep = inverseTriangularNumber(n - seed.length());
        final var t = triangularNumber(nStep);
        final var stepReadLo = nStep;
        final var stepWriteHi = seed.length() + t;

        final var stepRevIdx = stepWriteHi - n;
        n = stepReadLo + stepRevIdx;
      }

      password[i] = seed.charAt((int) (n - 1));
    }

    return new String(password);
  }

  private static long triangularNumber(int n) {
    return Math.multiplyFull(n, n + 1) / 2;
  }

  private static int inverseTriangularNumber(long n) {
    return (int) Math.ceil((Math.sqrt(1 + 4 * 2 * n) - 1) / 2);
  }
}
