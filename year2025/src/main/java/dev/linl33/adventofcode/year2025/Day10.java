package dev.linl33.adventofcode.year2025;

import dev.linl33.adventofcode.jmh.JmhBenchmarkOption;
import jdk.incubator.vector.*;
import org.jetbrains.annotations.NotNull;

import java.io.BufferedReader;
import java.util.*;
import java.util.stream.IntStream;

public class Day10 extends AdventSolution2025<Integer, Integer> {
  private static final VectorSpecies<Short> SHORT_SPECIES = ShortVector.SPECIES_256;
  private static final VectorSpecies<Short> SHORT_SPECIES2 = ShortVector.SPECIES_128;

  private static final List<int[]> PATTERNS = List.ofLazy(16, (final int i) -> (
    IntStream
      .range(0, 1 << i)
      .boxed()
      .sorted(Comparator.comparingInt(Integer::bitCount))
      .mapToInt(Integer::intValue)
      .toArray()
  ));

  static void main() {
//    new Day10().runAndPrintAll();

//    new Day10().print(SolutionPart.PART_1, new ClasspathResourceIdentifier("day10test1"));
//    new Day10().print(SolutionPart.PART_1, new ClasspathResourceIdentifier("day10"));
//    new Day10().print(SolutionPart.PART_2, new ClasspathResourceIdentifier("day10test1"));
//    new Day10().print(SolutionPart.PART_2, new ClasspathResourceIdentifier("day10test2"));
//    new Day10().print(SolutionPart.PART_2, new ClasspathResourceIdentifier("day10"));

//    new Day10().benchmark(JmhBenchmarkOption.PART_2);
    new Day10().benchmark(JmhBenchmarkOption.PART_2, JmhBenchmarkOption.PERF_PROFILE);
//    new Day10().benchmark(JmhBenchmarkOption.PART_2, JmhBenchmarkOption.PROFILE);
  }

  @Override
  public Integer part1(@NotNull BufferedReader reader) {
    final var lines = reader.lines().toArray(String[]::new);

    var total = 0;
    for (var i = 0; i < lines.length; i++) {
      final var line = lines[i];
      final var parts = line.split(" ");

      final var desiredStateStr = parts[0];
      var desiredState = 0;
      for (var j = 1; j < desiredStateStr.length() - 1; j++) {
        var c = desiredStateStr.charAt(j);
        var state = c == '#' ? 1 : 0;
        desiredState |= state << (j - 1);
      }

      final var buttonWiring = new int[parts.length - 2];
      for (var j = 1; j < parts.length - 1; j++) {
        final var btnStr = parts[j];
        var btn = 0;

        for (var k = 1; k < btnStr.length(); k += 2) {
          btn |= 1 << (btnStr.charAt(k) - '0');
        }

        buttonWiring[j - 1] = btn;
      }

      for (var j = 1; j < (1 << buttonWiring.length); j++) {
        final var pattern = PATTERNS.get(buttonWiring.length)[j];

        var result = desiredState;
        for (var btn = 0; btn < buttonWiring.length; btn++) {
          result ^= (-(pattern & (1 << btn)) >> 31) & buttonWiring[btn];
        }

        if (result == 0) {
          total += Integer.bitCount(pattern);
          break;
        }
      }
    }

    return total;
  }

  @Override
  public Integer part2(@NotNull BufferedReader reader) {
    // adapted from https://www.reddit.com/r/adventofcode/comments/1pk87hl/2025_day_10_part_2_bifurcate_your_way_to_victory/

    final var lines = reader.lines().toArray(String[]::new);

    var total = 0;
    final var cache = new HashMap<String, Integer>();

    final var combination = new int[1 << 16];
    final var oddArr = new int[1 << 16];
    final var sumArr = new short[(1 << 16) * 16];
    final var metadata = new int[(1 << 10) + 1];
    final var keyTmp = new char[SHORT_SPECIES.length()];
    final var seen = new long[Math.ceilDiv(1 << 10, 64)];
    final var longMasks = new long[SHORT_SPECIES.length()];
    final var currBest = new int[10];

    for (var i = 0; i < lines.length; i++) {
      final var line = lines[i];
      final var parts = line.split(" ");

      Arrays.fill(keyTmp, 0, 10, '\0');
      final var desiredStateStr = parts[parts.length - 1].substring(1, parts[parts.length - 1].length() - 1).split(",");
      for (var j = 0; j < desiredStateStr.length; j++) {
        keyTmp[j] = (char) Integer.parseInt(desiredStateStr[j]);
      }

      Arrays.fill(longMasks, 0, 16, 0L);
      var longSum = 0L;
      for (var j = 1; j < parts.length - 1; j++) {
        final var btnStr = parts[j];
        var btnMask = 0;

        for (var k = 1; k < btnStr.length(); k += 2) {
          final var b = btnStr.charAt(k) - '0';
          btnMask |= 1 << b;
        }

        longSum += (longMasks[j - 1] = Long.expand(btnMask, 0x11_11_11_11_11L));
      }

      var removable = longSum & (~longSum >>> 3) & (~longSum >>> 2) & (~longSum >>> 1) & 0x11_11_11_11_11L;
      var btnWiringCount = parts.length - 2;

      while (removable != 0 && btnWiringCount > 0) {
        var btnWiringCountNext = 0;

        for (var j = 0; j < btnWiringCount; j++) {
          final var btnRemovable = longMasks[j] & removable;
          if (btnRemovable != 0L) {
            final var idx = Long.numberOfTrailingZeros(btnRemovable) / 4;
            final char toRemove = keyTmp[idx];
            total += toRemove;

            longSum -= longMasks[j];
//            for (var k = 0; k < 10; k++) {
//              keyTmp[k] -= (-Long.compress(longMasks[j], 1L << (k * 4))) & toRemove;
//            }

            final var loops = Long.bitCount(longMasks[j]);
            var copy = longMasks[j];
            for (var k = 0; k < loops; k++) {
              keyTmp[Long.numberOfTrailingZeros(copy) / 4] -= toRemove;
              copy &= copy - 1;
            }
          } else {
            longMasks[btnWiringCountNext++] = longMasks[j];
          }
        }

        removable = longSum & (~longSum >>> 3) & (~longSum >>> 2) & (~longSum >>> 1) & 0x11_11_11_11_11L;
        btnWiringCount = btnWiringCountNext;
      }

      if (btnWiringCount == 0) {
        continue;
      }

      cache.clear();
      Arrays.fill(longMasks, btnWiringCount, 16, 0L);
      for (var j = 0; j < 16; j++) {
        sumArr[j] = (short) Long.compress(longMasks[j], 0x11_11_11_11_11L);
      }
      generateCombinations(btnWiringCount, sumArr, combination);
//      genCombinations2(btnWiringCount, btnWiringMasks, combination);
      Arrays.fill(sumArr, 0, 16, (short) 0);


      final var stateLength = parts[0].length() - 2;
      Arrays.fill(metadata, 0, 1 << stateLength, 0);
      generateOddMaskToPatterns(combination, metadata, oddArr, btnWiringCount, stateLength);
      metadata[1 << stateLength] = 1 << btnWiringCount;

//      Arrays.fill(seen, 0, 1 << stateLength, false);
      Arrays.fill(seen, 0, Math.ceilDiv(1 << stateLength, 64), 0L);
//      Arrays.fill(seen, 0, seen.length, 0L);
      final var vDesiredState = ShortVector.fromCharArray(SHORT_SPECIES, keyTmp, 0);
//      System.out.println("line " + (i + 1));
      total += countBtnPresses(vDesiredState, keyTmp, longMasks, cache, oddArr, metadata, sumArr, seen, 0, vDesiredState.reduceLanes(VectorOperators.MAX), currBest);

//      System.out.println(stateLength + " " + btnWiringCount + " " + (stateLength > 8) + " " + cache.size());
    }

    return total;
  }

  private record Holder(char[] keyTmp, long[] btnWiringMasks, Map<String, Integer> cache, int[] oddArr, int[] oddArrMeta, short[] sumArr, long[] seen, int[] currBest) {};

  // TODO: move params to instance variable?
  private static int countBtnPresses(
    final ShortVector vDesiredState,
    final char[] keyTmp,
    final long[] btnWiringMasks,
    final Map<String, Integer> cache,
    final int[] oddArr,
    final int[] oddArrMeta,
    final short[] sumArr,
    final long[] seen,
    final int depth,
    final int lowerBound,
    final int[] currBest
  ) {
    vDesiredState.intoCharArray(keyTmp, 0);
    final var key = new String(keyTmp, 0, 10);

    if (cache.containsKey(key)) {
      return cache.get(key);
    }

    final int oddMask = Short.toUnsignedInt((short) ~vDesiredState.and((short) 1).eq(SHORT_SPECIES.zero()).toLong());

    final var sIdx = oddArrMeta[oddMask];
    final var eIdx = oddArrMeta[oddMask + 1];

    if (Long.compress(seen[oddMask / 64], 1L << (oddMask % 64)) == 0L) {
      seen[oddMask / 64] |= 1L << (oddMask % 64);

      for (var i = sIdx; i < eIdx; i++) {
        final int pattern = oddArr[i] * 16;
        addMasks(pattern, btnWiringMasks, sumArr);
      }
    }

    var min = 0xffff;

    for (var i = eIdx - 1; i >= sIdx; i--) {
      if (Integer.bitCount(oddArr[i]) > min) {
        continue;
      }

      final var vResult = (
        vDesiredState
          .sub(ShortVector.fromArray(SHORT_SPECIES, sumArr, oddArr[i] * 16))
          .lanewise(VectorOperators.ASHR, (short) 1)
      );

      currBest[depth] = min;
      final int maxState = Short.toUnsignedInt(vResult.reduceLanes(VectorOperators.MAX));
      final var estimate = 2 * maxState + Integer.bitCount(oddArr[i]);
      final var rootEstimate = estimate << depth;
      if (estimate >= min || rootEstimate > currBest[0]) {
        continue;
      }

      final var count = switch (Integer.signum(vResult.reduceLanes(VectorOperators.OR))) {
        case -1 -> 0xffff;
        case 0 -> 0;
        default -> countBtnPresses(
          vResult,
          keyTmp,
          btnWiringMasks,
          cache,
          oddArr, oddArrMeta,
          sumArr,
          seen,
          depth + 1,
          maxState,
          currBest
        );
      };

      final var minNext = 2 * count + Integer.bitCount(oddArr[i]);
      if (minNext < min) {
        min = minNext;
      }
      if (minNext == lowerBound) {
        break;
      }
    }

    cache.put(key, min);
    return min;
  }

  private static void generateOddMaskToPatterns(final int[] allBtnCombinations, final int[] metadata, final int[] oddArr, final int btnWiringCount, final int stateLength) {
    for (var i = 0; i < (1 << btnWiringCount); i++) {
      metadata[allBtnCombinations[i]]++;
    }

    for (var i = 1; i < (1 << stateLength); i++) {
      metadata[i] += metadata[i - 1];
    }

    for (var i = 0; i < (1 << btnWiringCount); i++) {
      final var xor = allBtnCombinations[i];
      final var idx = --metadata[xor];
      oddArr[idx] = i;
    }
  }

  private static void generateCombinations(final int btnWiringCount, final short[] btnWiringMasks, final int[] allBtnCombinations) {
    final var vBtnWiringMasks = ShortVector.fromArray(SHORT_SPECIES, btnWiringMasks, 0);
//    final var ints = PATTERNS.get(Integer.numberOfTrailingZeros(allBtnCombinations.length));

    final var one = ShortVector.broadcast(SHORT_SPECIES, (short) 1).lanewise(VectorOperators.LSHL, VectorShuffle.iota(SHORT_SPECIES, 0, 1, false).toVector());

//    final var vI = ShortVector.broadcast(SHORT_SPECIES, (short) (~0));

    for (var i = 0; i < (1 << btnWiringCount); i += 2) {
//      final var pattern = ints[i];

      // convert i to a VectorMask
//      final var vPattern = one.and(vI.sub(i)).compare(VectorOperators.EQ, SHORT_SPECIES.zero());
      final var vPattern = one.and(ShortVector.broadcast(SHORT_SPECIES, (short) ~i)).eq(SHORT_SPECIES.zero());
      final var vPattern2 = one.and(ShortVector.broadcast(SHORT_SPECIES, (short) ~(i + 1))).eq(SHORT_SPECIES.zero());
//      final var vPattern = ONE.and(ShortVector.broadcast(SHORT_SPECIES, (short) ~i)).compare(VectorOperators.EQ, SHORT_SPECIES.zero());
//      final var vPattern = ONE.and(ShortVector.broadcast(SHORT_SPECIES, ~pattern)).compare(VectorOperators.EQ, SHORT_SPECIES.zero());
//      final var vPattern = ONE.and(ShortVector.broadcast(SHORT_SPECIES, (short) ~i)).test(VectorOperators.IS_DEFAULT);
//      final var vPattern = VectorMask.fromLong(SHORT_SPECIES, i);
//      vI = vI.sub(SHORT_ONE);

      allBtnCombinations[i] = Short.toUnsignedInt(vBtnWiringMasks.reduceLanes(VectorOperators.XOR, vPattern));
      allBtnCombinations[i + 1] = Short.toUnsignedInt(vBtnWiringMasks.reduceLanes(VectorOperators.XOR, vPattern2));
    }
  }

  private static void genCombinations2(final int btnWiringCount, final short[] btnWiringMasks, final int[] allBtnCombinations) {
    for (int i = 0; i < (1 << btnWiringCount); i++) {
      var m = 0;

      for (var j = 0; j < 16; j++) {
//        m ^= (-((i >> j) & 1)) & btnWiringMasks[j];
        m ^= -Integer.compress(i, 1 << j) & btnWiringMasks[j];
      }

      allBtnCombinations[i] = m;
    }
  }

  private static void addMasks(final int pattern, final long[] btnWiringMasks, final short[] sums) {
//    var longSum = 0L;
//    for (var i = 0; i < 16; i++) {
////      longSum += (-((pattern >> i) & 1L) >> 63) & btnWiringMasks[i];
//      longSum += -Integer.toUnsignedLong(Integer.compress(pattern, 1 << i)) & btnWiringMasks[i];
//    }

    //noinspection PointlessArithmeticExpression
//    final var longSum = 0L
//      + (-Integer.toUnsignedLong(Integer.compress(pattern, 1 << 0)) & btnWiringMasks[0])
//      + (-Integer.toUnsignedLong(Integer.compress(pattern, 1 << 1)) & btnWiringMasks[1])
//      + (-Integer.toUnsignedLong(Integer.compress(pattern, 1 << 2)) & btnWiringMasks[2])
//      + (-Integer.toUnsignedLong(Integer.compress(pattern, 1 << 3)) & btnWiringMasks[3])
//      + (-Integer.toUnsignedLong(Integer.compress(pattern, 1 << 4)) & btnWiringMasks[4])
//      + (-Integer.toUnsignedLong(Integer.compress(pattern, 1 << 5)) & btnWiringMasks[5])
//      + (-Integer.toUnsignedLong(Integer.compress(pattern, 1 << 6)) & btnWiringMasks[6])
//      + (-Integer.toUnsignedLong(Integer.compress(pattern, 1 << 7)) & btnWiringMasks[7])
//      + (-Integer.toUnsignedLong(Integer.compress(pattern, 1 << 8)) & btnWiringMasks[8])
//      + (-Integer.toUnsignedLong(Integer.compress(pattern, 1 << 9)) & btnWiringMasks[9])
//      + (-Integer.toUnsignedLong(Integer.compress(pattern, 1 << 10)) & btnWiringMasks[10])
//      + (-Integer.toUnsignedLong(Integer.compress(pattern, 1 << 11)) & btnWiringMasks[11])
//      + (-Integer.toUnsignedLong(Integer.compress(pattern, 1 << 12)) & btnWiringMasks[12])
//      + (-Integer.toUnsignedLong(Integer.compress(pattern, 1 << 13)) & btnWiringMasks[13])
//      + (-Integer.toUnsignedLong(Integer.compress(pattern, 1 << 14)) & btnWiringMasks[14])
//      + (-Integer.toUnsignedLong(Integer.compress(pattern, 1 << 15)) & btnWiringMasks[15]);

    //noinspection PointlessArithmeticExpression
//    final var longSum = 0L
//      + (-(Integer.compress(pattern, 1 << 0)) & btnWiringMasks[0])
//      + (-(Integer.compress(pattern, 1 << 1)) & btnWiringMasks[1])
//      + (-(Integer.compress(pattern, 1 << 2)) & btnWiringMasks[2])
//      + (-(Integer.compress(pattern, 1 << 3)) & btnWiringMasks[3])
//      + (-(Integer.compress(pattern, 1 << 4)) & btnWiringMasks[4])
//      + (-(Integer.compress(pattern, 1 << 5)) & btnWiringMasks[5])
//      + (-(Integer.compress(pattern, 1 << 6)) & btnWiringMasks[6])
//      + (-(Integer.compress(pattern, 1 << 7)) & btnWiringMasks[7])
//      + (-(Integer.compress(pattern, 1 << 8)) & btnWiringMasks[8])
//      + (-(Integer.compress(pattern, 1 << 9)) & btnWiringMasks[9])
//      + (-(Integer.compress(pattern, 1 << 10)) & btnWiringMasks[10])
//      + (-(Integer.compress(pattern, 1 << 11)) & btnWiringMasks[11])
//      + (-(Integer.compress(pattern, 1 << 12)) & btnWiringMasks[12])
//      + (-(Integer.compress(pattern, 1 << 13)) & btnWiringMasks[13])
//      + (-(Integer.compress(pattern, 1 << 14)) & btnWiringMasks[14])
//      + (-(Integer.compress(pattern, 1 << 15)) & btnWiringMasks[15]);

    // noinspection PointlessArithmeticExpression
    final var longSum = 0L
      + (-(Integer.compress(pattern, 1 << (0 + 4))) & btnWiringMasks[0])
      + (-(Integer.compress(pattern, 1 << (1 + 4))) & btnWiringMasks[1])
      + (-(Integer.compress(pattern, 1 << (2 + 4))) & btnWiringMasks[2])
      + (-(Integer.compress(pattern, 1 << (3 + 4))) & btnWiringMasks[3])
      + (-(Integer.compress(pattern, 1 << (4 + 4))) & btnWiringMasks[4])
      + (-(Integer.compress(pattern, 1 << (5 + 4))) & btnWiringMasks[5])
      + (-(Integer.compress(pattern, 1 << (6 + 4))) & btnWiringMasks[6])
      + (-(Integer.compress(pattern, 1 << (7 + 4))) & btnWiringMasks[7])
      + (-(Integer.compress(pattern, 1 << (8 + 4))) & btnWiringMasks[8])
      + (-(Integer.compress(pattern, 1 << (9 + 4))) & btnWiringMasks[9])
      + (-(Integer.compress(pattern, 1 << (10 + 4))) & btnWiringMasks[10])
      + (-(Integer.compress(pattern, 1 << (11 + 4))) & btnWiringMasks[11])
      + (-(Integer.compress(pattern, 1 << (12 + 4))) & btnWiringMasks[12])
      + (-(Integer.compress(pattern, 1 << (13 + 4))) & btnWiringMasks[13])
      + (-(Integer.compress(pattern, 1 << (14 + 4))) & btnWiringMasks[14])
      + (-(Integer.compress(pattern, 1 << (15 + 4))) & btnWiringMasks[15]);

//    var copy = pattern >>> 4;
//    final var loops = Integer.bitCount(pattern);
//    var longSum = 0L;
//    for (var i = 0; i < loops; i++) {
//      longSum += btnWiringMasks[Integer.numberOfTrailingZeros(copy)];
//      copy &= copy - 1;
//    }

    //noinspection PointlessArithmeticExpression
//    final var longSum = 0L
//      + ((-((pattern >> 0) & 1)) & btnWiringMasks[0])
//      + ((-((pattern >> 1) & 1)) & btnWiringMasks[1])
//      + ((-((pattern >> 2) & 1)) & btnWiringMasks[2])
//      + ((-((pattern >> 3) & 1)) & btnWiringMasks[3])
//      + ((-((pattern >> 4) & 1)) & btnWiringMasks[4])
//      + ((-((pattern >> 5) & 1)) & btnWiringMasks[5])
//      + ((-((pattern >> 6) & 1)) & btnWiringMasks[6])
//      + ((-((pattern >> 7) & 1)) & btnWiringMasks[7])
//      + ((-((pattern >> 8) & 1)) & btnWiringMasks[8])
//      + ((-((pattern >> 9) & 1)) & btnWiringMasks[9])
//      + ((-((pattern >> 10) & 1)) & btnWiringMasks[10])
//      + ((-((pattern >> 11) & 1)) & btnWiringMasks[11])
//      + ((-((pattern >> 12) & 1)) & btnWiringMasks[12])
//      + ((-((pattern >> 13) & 1)) & btnWiringMasks[13])
//      + ((-((pattern >> 14) & 1)) & btnWiringMasks[14])
//      + ((-((pattern >> 15) & 1)) & btnWiringMasks[15]);

//    for (var i = 0; i < 10; i++) {
////      sums[pattern * 16 + i] = (short) ((longSum >> (i * 4)) & 0b1111L);
//      sums[pattern * 16 + i] = (short) Long.compress(longSum, 0b1111L << (i * 4));
//    }

//    sums[pattern * 16 + 0] = (byte) Long.compress(longSum, 0b1111L << (0 * 4));
//    sums[pattern * 16 + 1] = (byte) Long.compress(longSum, 0b1111L << (1 * 4));
//    sums[pattern * 16 + 2] = (byte) Long.compress(longSum, 0b1111L << (2 * 4));
//    sums[pattern * 16 + 3] = (byte) Long.compress(longSum, 0b1111L << (3 * 4));
//    sums[pattern * 16 + 4] = (byte) Long.compress(longSum, 0b1111L << (4 * 4));
//    sums[pattern * 16 + 5] = (byte) Long.compress(longSum, 0b1111L << (5 * 4));
//    sums[pattern * 16 + 6] = (byte) Long.compress(longSum, 0b1111L << (6 * 4));
//    sums[pattern * 16 + 7] = (byte) Long.compress(longSum, 0b1111L << (7 * 4));
//    sums[pattern * 16 + 8] = (byte) Long.compress(longSum, 0b1111L << (8 * 4));
//    sums[pattern * 16 + 9] = (byte) Long.compress(longSum, 0b1111L << (9 * 4));

//    sums[pattern * 16 + 0] = (short) ((longSum >> (0 * 4)) & 0b1111L);
//    sums[pattern * 16 + 1] = (short) ((longSum >> (1 * 4)) & 0b1111L);
//    sums[pattern * 16 + 2] = (short) ((longSum >> (2 * 4)) & 0b1111L);
//    sums[pattern * 16 + 3] = (short) ((longSum >> (3 * 4)) & 0b1111L);
//    sums[pattern * 16 + 4] = (short) ((longSum >> (4 * 4)) & 0b1111L);
//    sums[pattern * 16 + 5] = (short) ((longSum >> (5 * 4)) & 0b1111L);
//    sums[pattern * 16 + 6] = (short) ((longSum >> (6 * 4)) & 0b1111L);
//    sums[pattern * 16 + 7] = (short) ((longSum >> (7 * 4)) & 0b1111L);
//    sums[pattern * 16 + 8] = (short) ((longSum >> (8 * 4)) & 0b1111L);
//    sums[pattern * 16 + 9] = (short) ((longSum >> (9 * 4)) & 0b1111L);

    sums[pattern + 0] = (short) ((longSum >> (0 * 4)) & 0b1111L);
    sums[pattern + 1] = (short) ((longSum >> (1 * 4)) & 0b1111L);
    sums[pattern + 2] = (short) ((longSum >> (2 * 4)) & 0b1111L);
    sums[pattern + 3] = (short) ((longSum >> (3 * 4)) & 0b1111L);
    sums[pattern + 4] = (short) ((longSum >> (4 * 4)) & 0b1111L);
    sums[pattern + 5] = (short) ((longSum >> (5 * 4)) & 0b1111L);
    sums[pattern + 6] = (short) ((longSum >> (6 * 4)) & 0b1111L);
    sums[pattern + 7] = (short) ((longSum >> (7 * 4)) & 0b1111L);
    sums[pattern + 8] = (short) ((longSum >> (8 * 4)) & 0b1111L);
    sums[pattern + 9] = (short) ((longSum >> (9 * 4)) & 0b1111L);
  }
}
