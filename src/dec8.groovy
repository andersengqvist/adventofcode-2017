
Binding createBinding(List<String> lines) {
    Map<String, Integer> variables = [:]
    lines.each { line ->
        def match = (line =~ /^(\w+)\s+.*/)
        if (match) {
            variables.put(match[0][1].toString(), 0)
        }
    }
    new Binding(variables)
}

def evalInstructions(List<String> lines) {
    GroovyShell shell = new GroovyShell(createBinding(lines))
    def maxVal = 0
    lines.each { line ->
        def match = (line =~ /^(.*)\s+if\s+(.*)/)
        if (match) {
            String exp = match[0][1].toString()
            String cond = match[0][2].toString()
            //println("if (${cond}) ${exp}")
            if (shell.evaluate(cond)) {
                // Could probably fix replacement
                def res = shell.evaluate(exp.replace("inc", "+=").replace("dec", "-="))
                if (res > maxVal) {
                    maxVal = res
                }
            }
        }
    }
    new Tuple(shell.context.variables, maxVal)
}

assert evalInstructions([
        "b inc 5 if a > 1",
        "a inc 1 if b < 5",
        "c dec -10 if a >= 1",
        "c inc -20 if c == 10"
]).get(0).values().max() == 1

assert evalInstructions([
        "b inc 5 if a > 1",
        "a inc 1 if b < 5",
        "c dec -10 if a >= 1",
        "c inc -20 if c == 10"
]).get(1) == 10

List<String> lines = new File("../resources/dec8.txt").readLines()
def result = evalInstructions(lines)
println result.get(0).values.max()
println result.get(1)
