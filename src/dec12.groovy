
@groovy.transform.Canonical(excludes=['pipes'])
class Program12 {
    String name
    Collection<Program12> pipes
    String toString() {
        return "{${name}:" + pipes.collect{it.name} + "}"
    }
}

static Map<String, Program12> fromList(List<String> input) {
    Map<String, Program12> result = new HashMap<>()
    input.each { line ->
        def match = (line =~ /^(\w+) <-> (.+)/)
        if (match) {
            String name = match[0][1].trim()
            Program12 program = result.getOrDefault(name, new Program12(name))
            result.putIfAbsent(name, program)
            program.pipes = match[0][2].tokenize(",")*.trim().collect { String it ->
                def n = result.getOrDefault(it, new Program12(it))
                result.putIfAbsent(it, n)
                n
            }
        }
        else {
            throw new RuntimeException("No match for " + line)
        }
    }
    result
}

Set<Program12> group(Map<String, Program12> input, String name) {
    Set<String> toVisit = new HashSet<>()
    toVisit.add(name)
    Set<Program12> visited = new ArrayList<>()
    while (!toVisit.isEmpty()) {
        String n = toVisit.first()
        //println("Visiting " + n)
        toVisit.remove(n)
        Program12 program = input.get(n)
        visited.add(program)
        program.pipes.each {
            if (!visited.contains(it)) {
                //println("Will visit " + it.name)
                toVisit.add(it.name)
            }
        }
    }
    visited
}

assert group(fromList([
        "0 <-> 2",
        "1 <-> 1",
        "2 <-> 0, 3, 4",
        "3 <-> 2, 4",
        "4 <-> 2, 3, 6",
        "5 <-> 6",
        "6 <-> 4, 5"
]), "0").size() == 6

List<Set<Program12>> groups(Map<String, Program12> input) {
    Map<String, Program12> progs = new HashMap<>(input)
    List<Set<Program12>> result = new ArrayList<>()
    while (!progs.isEmpty()) {
        def group = group(progs, progs.values().first().name)
        result.add(group)
        group.each {
            progs.remove(it.name)
        }
    }
    result
}

assert groups(fromList([
        "0 <-> 2",
        "1 <-> 1",
        "2 <-> 0, 3, 4",
        "3 <-> 2, 4",
        "4 <-> 2, 3, 6",
        "5 <-> 6",
        "6 <-> 4, 5"
])).size() == 2

List<String> input = new File("../resources/dec12.txt").readLines()
Map<String, Program12> communication = fromList(input)
println group(communication, "0").size()
println groups(communication).size()