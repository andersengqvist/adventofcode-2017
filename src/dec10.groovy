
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
assert reverseSublist( 0 .. 4 as ArrayList, 0, 3) == [2, 1, 0, 3, 4]
assert reverseSublist([2, 1, 0, 3, 4], 3, 4) == [4, 3, 0, 1, 2]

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

assert hash( 0 .. 4 as ArrayList, [3, 4, 1, 5]) == [3, 4, 2, 1, 0]

def hashed = hash(0 .. 255 as ArrayList, [157,222,1,2,177,254,0,228,159,140,249,187,255,51,76,30])
//println hashed
println hashed[0] * hashed[1]

static List<Integer> inputPartTwo(String baseInput) {
    List<Integer> res = baseInput.collect {
        (int) it
    }
    res.addAll([17, 31, 73, 47, 23])
    res
}

assert inputPartTwo("1,2,3") == [49, 44, 50, 44, 51, 17, 31, 73, 47, 23]

assert (65 ^ 27 ^ 9 ^ 1 ^ 4 ^ 3 ^ 40 ^ 50 ^ 91 ^ 7 ^ 6 ^ 0 ^ 2 ^ 5 ^ 68 ^ 22) == 64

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

assert densen([65,27,9,1,4,3,40,50,91,7,6,0,2,5,68,22], 16) == [64]

static String knotHash(List<Integer> list) {
    list.collect {
        def str = Integer.toHexString(it)
        str.size() == 1 ? "0" + str : str
    }.join("")
}

assert knotHash([64, 7, 255]) == "4007ff"

List<Integer> pTwo = inputPartTwo("157,222,1,2,177,254,0,228,159,140,249,187,255,51,76,30")
def sparseHash = hash(0 .. 255 as ArrayList, pTwo, 64)
def denseHash = densen(sparseHash, 16)
println(knotHash(denseHash))
