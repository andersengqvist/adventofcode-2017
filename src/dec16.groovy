import java.time.LocalDateTime

class Dance {
    private char[] programs
    private int offset = 0

    Dance(char[] programs) {
        this.programs = programs
    }

    def spin(int size) {
        offset = (offset - size) % programs.length
    }

    def swap(int first, int second) {
        int idxA  = (first + offset) % programs.length
        int idxB  = (second + offset) % programs.length
        char tmp = programs[idxA]
        programs[idxA] = programs[idxB]
        programs[idxB] = tmp
    }

    private int indexOf(char c) {
        for (int i=0; i<programs.length; ++i) {
            if (programs[i] == c) {
                return i
            }
        }
        throw new RuntimeException("Char not found" + c)
    }

    def swap(char first, char second) {
        int idxA  = indexOf(first)
        int idxB  = indexOf(second)
        char tmp = programs[idxA]
        programs[idxA] = programs[idxB]
        programs[idxB] = tmp
    }

    char[] result() {
        char[] result = new char[programs.length]
        for (int i=0; i<programs.length; ++i) {
            result[i] = programs[(i+offset)%programs.length]
        }
        result
    }
}

def testDance() {
    Dance d = new Dance("abcde".toCharArray())
    d.spin(1)
    assert d.result().toString() == "eabcd"
    d.swap(3,4)
    assert d.result().toString() == "eabdc"
    d.swap('e' as char, 'b' as char)
    assert d.result().toString() == "baedc"
}

testDance()


//Spin, written sX, makes X programs move from the end to the front, but maintain their order otherwise. (For example, s3 on abcde produces cdeab).
//Exchange, written xA/B, makes the programs at positions A and B swap places.
//Partner, written pA/B, makes the programs named A and B swap places.

static List<Tuple> commands(List<String> commands) {

    commands.collect { command ->
        def match = (command =~ /s(\d+)/)
        if (match) {
            return new Tuple("s", match[0][1].toInteger())
        }
        match = (command =~ /x(\d+)\/(\d+)/)
        if (match) {
            return new Tuple("x", match[0][1].toInteger(), match[0][2].toInteger())
        }
        match = (command =~ /p([a-zA-Z])\/([a-zA-Z])/)
        if (match) {
            return new Tuple("x", match[0][1] as char, match[0][2] as char)
        }
    }
}
def doDance(Dance d, List<Tuple> commands) {

    for (int i=0; i<commands.size(); ++i) {
        def command = commands.get(i)
        if(command.get(0) == "s") {
            d.spin(command.get(1))
        }
        else if(command.get(0) == "x") {
            d.swap(command.get(1), command.get(2))
        }
        else if(command.get(0) == "p") {
            d.swap(command.get(1), command.get(2))
        }
    }
    /*
    commands.each { command ->
        def match = (command =~ /s(\d+)/)
        if (match) {
            d.spin(match[0][1].toInteger())
        }
        match = (command =~ /x(\d+)\/(\d+)/)
        if (match) {
            d.swap(match[0][1].toInteger(), match[0][2].toInteger())
        }
        match = (command =~ /p([a-zA-Z])\/([a-zA-Z])/)
        if (match) {
            d.swap(match[0][1] as char, match[0][2] as char)
        }
    }
    */
}

String input = new File("../resources/dec16.txt").readLines().join("")
Dance d = new Dance("abcdefghijklmnop".toCharArray())
List<String> commandStrings = input.tokenize(',')
List<Tuple> commands = commands(commandStrings)
doDance(d, commands)
println d.result().toString()

int loopCycle = 0
for (int i=1; i<1000; ++i) {
    doDance(d, commands)
    //println d.result().toString()
    if (d.result().toString() == "abcdefghijklmnop") {
        loopCycle = i+1
        println("Back to abc.. after ${loopCycle} permutations")
        i = 1000
    }
}
int loops = (1000000000 % loopCycle)
for (int i=0; i<loops; ++i) {
    doDance(d, commands)
}
println d.result().toString()
//ahemckopfnlbijdg
//ahemckopfnlbijdg