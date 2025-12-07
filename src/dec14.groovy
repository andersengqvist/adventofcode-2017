
static def reverseSublist(List<Integer> list, int begin, int size) {
    int b = begin
    int e = begin + size - 1
    int s = size
    //println("------------")
    while (s > 0) {
        def tmp = list[b]
        int et = e % list.size()
        //println("Reversing ${b}:${list[b]} with ${et}:${list[et]}")
        list[b] = list[et]
        list[et] = tmp
        b = (b + 1) % list.size()
        --e
        s -= 2
    }
    list
}

static List<Integer> inputPartTwo(String baseInput) {
    List<Integer> res = baseInput.collect {
        (int) it
    }
    res.addAll([17, 31, 73, 47, 23])
    res
}

static def hash(List<Integer> list, List<Integer> input, int rounds = 1) {
    def currPos = 0
    def skipSize = 0
    for (int round=0; round<rounds; ++round) {
        input.each {
            reverseSublist(list, currPos, it)
            currPos = (currPos + it + skipSize) % list.size()
            ++skipSize
        }
    }
    list
}

static List<Integer> densen(List<Integer> list, int blockSize) {
    List<Integer> result = []
    int index = 0
    while (index < list.size()) {
        int res = 0
        for (int i=index; i<index+blockSize && i<list.size(); ++i) {
            res ^= list[i]
        }
        result << res
        index += blockSize
    }
    result
}

static String knotHash(List<Integer> list) {
    list.collect {
        def str = Integer.toHexString(it)
        str.size() == 1 ? "0" + str : str
    }.join("")
}

static String knotHash(String input) {
    List<Integer> pTwo = inputPartTwo(input)
    def sparseHash = hash(0..255 as ArrayList, pTwo, 64)
    def denseHash = densen(sparseHash, 16)
    knotHash(denseHash)
}

static String toBinaryString(String input) {
    new BigInteger(input, 16).toString(2).padLeft(input.size()*4, '0')
}

assert toBinaryString("a0c20170") == "10100000110000100000000101110000"
assert toBinaryString("0") == "0000"

static List<String> calculateGrid(String input) {
    List<String> result = new ArrayList<>(128)
    for (int i=0; i<128; ++i) {
        def hashInput = input + "-" + i.toString()
        //println(hashInput)
        result.add(toBinaryString(knotHash(hashInput)))
    }
    result
}

static int countUsed(List<String> input) {
    (Integer) input.inject(0) { result, bin ->
        result + bin.count("1")
    }
}

assert countUsed(["1001001", "1010001", "001110011"]) == 11

static void visit(List<List<Character>> cells, int x, int y) {
    Set<Tuple2<Integer, Integer>> toVisit = new HashSet<>()
    toVisit.add(new Tuple2<Integer, Integer>(x, y))
    while (!toVisit.isEmpty()) {
        def coordinate = toVisit.first()
        toVisit.remove(coordinate)
        if (coordinate.first >= 0
                && coordinate.first < cells.size()
                && coordinate.second >= 0
                && coordinate.second < cells[coordinate.first].size()
                && cells[coordinate.first][coordinate.second] == '1' as char) {
            cells[coordinate.first][coordinate.second] = '0' as char

            toVisit.add(new Tuple2<Integer, Integer>(coordinate.first-1, coordinate.second))
            toVisit.add(new Tuple2<Integer, Integer>(coordinate.first, coordinate.second-1))
            toVisit.add(new Tuple2<Integer, Integer>(coordinate.first, coordinate.second+1))
            toVisit.add(new Tuple2<Integer, Integer>(coordinate.first+1, coordinate.second))
        }
    }
}

static int countRegions(List<String> input) {
    List<List<Character>> cells = input.collect {
        it.toCharArray().toList()
    }
    int numCells = 0

    for (int i=0; i<cells.size(); ++i) {
        List<Character> chars = cells.get(i)
        for (int j=0; j<chars.size(); ++j) {
            if (chars[j] == '1' as char) {
                visit(cells, i, j)
                ++numCells
            }
        }
    }
    numCells
}

def grid = calculateGrid("oundnydw")
//println(grid.join("\n"))
println countUsed(grid)
println countRegions(grid)


