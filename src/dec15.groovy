
class Generator {
    private final long factor
    private final int multiple
    int previous

    Generator(final long factor, final int multiple, final int previous) {
        this.factor = factor
        this.multiple = multiple
        this.previous = previous
    }

    int generateNext() {
        previous = (int) ((previous * factor) % 2147483647L)
        while (previous % multiple != 0) {
            previous = (int) ((previous * factor) % 2147483647L)
        }
        previous
    }
}

static def testGenerateNext() {
    Generator genA = new Generator(16807L, 1, 65)
    Generator genB = new Generator(48271L, 1, 8921)

    assert genA.generateNext() == 1092455
    assert genA.generateNext() == 1181022009
    assert genA.generateNext() == 245556042
    assert genA.generateNext() == 1744312007
    assert genA.generateNext() == 1352636452

    assert genB.generateNext() == 430625591
    assert genB.generateNext() == 1233683848
    assert genB.generateNext() == 1431495498
    assert genB.generateNext() == 137874439
    assert genB.generateNext() == 285222916
}

testGenerateNext()

static int mask16(int number) {
    number & 65535
}

static int countSames(final Generator genA, final Generator genB, final int iterations) {
    int sum = 0
    for (int i=0; i<iterations; ++i) {
        if (mask16(genA.generateNext()) == mask16(genB.generateNext())) {
            ++sum
        }
    }
    sum
}

assert mask16(Integer.parseInt("00000000000100001010101101100111", 2)) == Integer.parseInt("1010101101100111", 2)
assert mask16(Integer.parseInt("00011001101010101101001100110111", 2)) == Integer.parseInt("1101001100110111", 2)
assert mask16(Integer.parseInt("01000110011001001111011100111001", 2)) == Integer.parseInt("1111011100111001", 2)
assert mask16(Integer.parseInt("01001001100010001000010110001000", 2)) == Integer.parseInt("1000010110001000", 2)
assert mask16(Integer.parseInt("00001110101000101110001101001010", 2)) == Integer.parseInt("1110001101001010", 2)
assert mask16(Integer.parseInt("01010101010100101110001101001010", 2)) == Integer.parseInt("1110001101001010", 2)
assert mask16(Integer.parseInt("01100111111110000001011011000111", 2)) == Integer.parseInt("0001011011000111", 2)
assert mask16(Integer.parseInt("00001000001101111100110000000111", 2)) == Integer.parseInt("1100110000000111", 2)
assert mask16(Integer.parseInt("01010000100111111001100000100100", 2)) == Integer.parseInt("1001100000100100", 2)
assert mask16(Integer.parseInt("00010001000000000010100000000100", 2)) == Integer.parseInt("0010100000000100", 2)

static boolean match(Generator genA, Generator genB) {
    mask16(genA.generateNext()) == mask16(genB.generateNext())
}

static def testMatch() {
    Generator genA = new Generator(16807, 1, 65)
    Generator genB = new Generator(48271, 1, 8921)

    assert ! match(genA, genB)
    assert ! match(genA, genB)
    assert   match(genA, genB)
    assert ! match(genA, genB)
    assert ! match(genA, genB)
}

testMatch()

static void test1() {
    final Generator genA = new Generator(16807, 1, 65)
    final Generator genB = new Generator(48271, 1, 8921)
    final int sum = countSames(genA, genB, 40_000_000)
    assert sum == 588
}

test1()

static void partOne() {
    final Generator genA = new Generator(16807, 1, 634)
    final Generator genB = new Generator(48271, 1, 301)
    final int sum = countSames(genA, genB, 40_000_000)
    println(sum)
}

partOne()

static void test2() {
    final Generator genA = new Generator(16807, 4, 65)
    final Generator genB = new Generator(48271, 8, 8921)
    final int sum = countSames(genA, genB, 5_000_000)
    assert sum == 309
}

test2()

static void partTwo() {
    final Generator genA = new Generator(16807, 4, 634)
    final Generator genB = new Generator(48271, 8, 301)
    final int sum = countSames(genA, genB, 5_000_000)
    println(sum)
}

partTwo()
