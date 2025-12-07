def doRun(def instructions, Closure c) {
    def inst = new ArrayList(instructions)
    def steps = 0
    def index = 0
    while (index < inst.size()) {
        def step = inst[index]
        inst[index] = c(inst[index])
        index += step
        ++steps
    }
    steps
}

def run(def instructions) {
    doRun(instructions) {
        it + 1
    }
}

assert run([0, 3, 0, 1, -3]) == 5

def run2(def instructions) {
    doRun(instructions) {
        if (it >= 3) {
            it -1
        }
        else {
            it + 1
        }
    }
}

assert run2([0, 3, 0, 1, -3]) == 10


def lines = new File("../resources/dec5.txt").readLines()
def instructions = lines.collect { Integer.valueOf(it) }
println(run(instructions))
println(run2(instructions))