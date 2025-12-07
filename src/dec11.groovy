
Map<String, Integer> splitSteps(List<String> list) {
    def result = ["s": 0, "se": 0, "ne": 0, "n": 0, "nw": 0, "sw": 0]
    list.each {
        result[it]++
    }
    result
}

assert splitSteps(["s"]) == ["s": 1, "se": 0, "ne": 0, "n": 0, "nw": 0, "sw": 0]
assert splitSteps(["s", "s", "sw"]) == ["s": 2, "se": 0, "ne": 0, "n": 0, "nw": 0, "sw": 1]

Map<String, Integer> reduce(Map<String, Integer> steps) {
    def result = new HashMap<String, Integer>(steps)
    def reductions = [
        new Tuple("s", "n"),
        new Tuple("se", "nw"),
        new Tuple("sw", "ne")
    ]
    def substitutions = [
        new Tuple("s", "nw", "sw"),
        new Tuple("s", "ne", "se"),
        new Tuple("n", "se", "ne"),
        new Tuple("n", "sw", "nw"),
        new Tuple("sw", "se", "s"),
        new Tuple("ne", "nw", "n")
    ]
    boolean changed = true
    while (changed) {
        changed = false
        reductions.each { reduction ->
            if (result[reduction[0]] > 0 && result[reduction[1]] > 0) {
                int dec = Math.min(result[reduction[0]], result[reduction[1]])
                result[reduction[0]] = result[reduction[0]] - dec
                result[reduction[1]] = result[reduction[1]] - dec
                changed = true
            }
        }
        substitutions.each { substitution ->
            if (result[substitution[0]] > 0 && result[substitution[1]] > 0) {
                int dec = Math.min(result[substitution[0]], result[substitution[1]])
                result[substitution[0]] = result[substitution[0]] - dec
                result[substitution[1]] = result[substitution[1]] - dec
                result[substitution[2]] = result[substitution[2]] + dec
                changed = true
            }
        }
    }
    result
}

assert reduce(["s": 0, "se": 0, "ne": 3, "n": 0, "nw": 0, "sw": 0]) == ["s": 0, "se": 0, "ne": 3, "n": 0, "nw": 0, "sw": 0]
assert reduce(["s": 0, "se": 0, "ne": 2, "n": 0, "nw": 0, "sw": 2]) == ["s": 0, "se": 0, "ne": 0, "n": 0, "nw": 0, "sw": 0]
assert reduce(["s": 2, "se": 0, "ne": 2, "n": 0, "nw": 0, "sw": 0]) == ["s": 0, "se": 2, "ne": 0, "n": 0, "nw": 0, "sw": 0]
assert reduce(["s": 0, "se": 2, "ne": 0, "n": 0, "nw": 0, "sw": 3]) == ["s": 2, "se": 0, "ne": 0, "n": 0, "nw": 0, "sw": 1]
assert reduce(["s": 1, "se": 2, "ne": 4, "n": 2, "nw": 2, "sw": 2]) == ["s": 0, "se": 0, "ne": 2, "n": 1, "nw": 0, "sw": 0]

def countLongest(List<String> list) {
    def currSteps = splitSteps([])
    def longest = 0;
    list.each { step ->
        currSteps[step]++
        currSteps = reduce(currSteps)
        def distance = currSteps.values().sum()
        if (distance > longest) {
            longest = distance
        }
    }
    longest
}

def line = new File("../resources/dec11.txt").readLines().join("")
def steps = line.tokenize(",")
def reduced = reduce(splitSteps(steps))
//println reduced
println reduced.values().sum()
println countLongest(steps)