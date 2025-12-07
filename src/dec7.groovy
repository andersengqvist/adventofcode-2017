import groovy.transform.TupleConstructor

class Node<T> {
    Node<T> parent
    List<Node<T>> children = new ArrayList<>()
    T data

    Node<T>  getRoot() {
        if (this.parent == null) {
            this
        }
        else {
            parent.getRoot()
        }
    }
}

@TupleConstructor
class Program {
    String name
    int weight
}

static def parse(String line) {
    def match = (line =~ /(\w+)\s*\((\d+)\)\s*(->\s*(.+))?/)
    if (match) {
        String name = match[0][1]
        int weight = Integer.parseInt(match[0][2])
        List<String> children = []
        if (match[0][4]) {
            children = match[0][4].tokenize(",")*.trim()
        }
        //println "........"
        //println match.groupCount()
        //match[0].each {
        //    println it
        //}
        new Tuple(name, weight, children)
    }
}

assert parse("pbga (66)") == new Tuple("pbga", 66, [])
assert parse("fwft (72) -> ktlj, cntj, xhth") == new Tuple("fwft", 72, ["ktlj", "cntj", "xhth"])

static  Node<Program> buildTree(List<String> lines) {

    def nodeMap = new HashMap<String, Node<Program>>()
    lines.each { line ->
        def data = parse(line)

        Program program = new Program(data[0], data[1])
        Node<Program> node = nodeMap.getOrDefault(data[0], new Node<Program>())
        if (node.data != null) {
            throw new RuntimeException("${data[0]} already exist")
        }
        node.data = program
        nodeMap.putIfAbsent(program.name, node)
        data[2].each { String childName ->
            Node<Program> child = nodeMap.getOrDefault(childName, new Node<Program>())
            child.parent = node
            node.children.add(child)
            nodeMap.putIfAbsent(childName, child)
        }
    }

    nodeMap.values().head().getRoot()
}

assert buildTree([
        "pbga (66)",
        "xhth (57)",
        "ebii (61)",
        "havc (66)",
        "ktlj (57)",
        "fwft (72) -> ktlj, cntj, xhth",
        "qoyq (66)",
        "padx (45) -> pbga, havc, qoyq",
        "tknk (41) -> ugml, padx, fwft",
        "jptl (61)",
        "ugml (68) -> gyxo, ebii, jptl",
        "gyxo (61)",
        "cntj (57)"

]).data.name == "tknk"

def programTower = buildTree(new File("../resources/dec7.txt").readLines())
println programTower.data.name

static int sumWeight(Node<Program> tree) {
    tree.data.weight + tree.children.collect { sumWeight(it) }.sum(0)
}

assert sumWeight(buildTree([
        "pbga (66)",
        "xhth (57)",
        "ebii (61)",
        "havc (66)",
        "ktlj (57)",
        "fwft (72) -> ktlj, cntj, xhth",
        "qoyq (66)",
        "padx (45) -> pbga, havc, qoyq",
        "tknk (41) -> ugml, padx, fwft",
        "jptl (61)",
        "ugml (68) -> gyxo, ebii, jptl",
        "gyxo (61)",
        "cntj (57)"

])) == 778

static Node<Program> findAnomaly(Node<Program> tree) {
    if (tree.children.size() < 3) {
        // Cannot find anomalies with less than 3 children
        return null
    }
    List<Node<Program>> children = tree.children
    int w0 = sumWeight(children[0])
    int w1 = sumWeight(children[1])
    if (w0 == w1) {
        for (int i=2; i<children.size(); ++i) {
            if (sumWeight(children[i]) != w0) {
                return children[i]
            }
        }
    }
    else {
        if (sumWeight(children[2]) == w0) {
            return children[1]
        }
        else {
            return children[0]
        }
    }
    null
}

static Node<Program> findRootAnomaly(Node<Program> tree) {
    def child = findAnomaly(tree)
    if (child == null) {
        tree
    }
    else {
        findRootAnomaly(child)
    }
}

// Diff is 8, manually inspection
programTower.children.each { it ->
    println(sumWeight(it))
    if (sumWeight(it) == 64507) {
        it.children.each { it2 ->
            //println(sumWeight(it2))
        }
    }
}

println "Anomaly " + findRootAnomaly(programTower).data.weight - 8