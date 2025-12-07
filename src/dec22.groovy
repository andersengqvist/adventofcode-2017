import advent.Matrix
import advent.Point

enum NodeState {
    Clean,
    Weakened,
    Infected,
    Flagged
}

class VirusCarrier {
    private final Matrix leftMatrix = new Matrix([[0,-1],[1,0]] as int[][])
    private final Matrix rightMatrix = new Matrix([[0,1],[-1,0]] as int[][])
    private Matrix direction = new Matrix([[-1],[0]] as int[][])
    int currV
    int currH
    //private int infected = 0
    private Closure burster

    VirusCarrier(v, h, burster) {
        this.currV = v
        this.currH = h
        this.burster = burster
        burster.delegate = this
    }

    def walk() {
        this.currV += direction[0][0]
        this.currH += direction[1][0]
        this
    }

    def turnLeft() {
        direction = leftMatrix * direction
        this
    }

    def turnRight() {
        direction = rightMatrix * direction
        this
    }

    def burst(Map<Point, NodeState> grid) {
        /*
        Point p = new Point(currH, currV)
        NodeState curr = grid.getOrDefault(p, NodeState.Clean)
        if (curr == NodeState.Infected) {
            // Infected
            turnRight()
            //grid.put(p, NodeState.Clean)
            grid.remove(p)
        }
        else {
            turnLeft()
            grid.put(p, NodeState.Infected)
            ++infected
        }
        walk()
        */
        burster(grid)
    }

    //int getInfected() {
    //    infected
    //}
}

static def testWalk() {
    VirusCarrier vc = new  VirusCarrier(4, 4, {})
    assert vc.currV == 4
    assert vc.currH == 4
    vc.walk() // up
    assert vc.currV == 3
    assert vc.currH == 4
    vc.turnLeft().walk() // left
    assert vc.currV == 3
    assert vc.currH == 3
    vc.turnLeft().walk() // down
    assert vc.currV == 4
    assert vc.currH == 3
    vc.turnRight().walk().walk() // left
    assert vc.currV == 4
    assert vc.currH == 1
}

testWalk()

static Map<Point, NodeState> createGrid(List<String> input) {
    Map<Point,NodeState> result = new HashMap<>()
    for (int v=0; v<input.size(); ++v) {
        String r = input[v]
        for (int h=0; h<r.length(); ++h) {
            if (r[h] == '#') {
                result.put(new Point(h,v), NodeState.Infected)
            }
        }
    }
    result
}

class BursterPartOne {
    int infected
    def burstPartOne = {
        Map<Point, NodeState> grid ->
            Point p = new Point(currH, currV)
            NodeState curr = grid.getOrDefault(p, NodeState.Clean)
            if (curr == NodeState.Infected) {
                // Infected
                turnRight()
                //grid.put(p, NodeState.Clean)
                grid.remove(p)
            } else {
                turnLeft()
                grid.put(p, NodeState.Infected)
                ++infected
            }
            walk()
    }
}

def testBurstPartOne() {
    def input = ['..#', '#..', '...']
    Map<Point, NodeState> grid = createGrid(input)
    def burster = new BursterPartOne()
    VirusCarrier vc = new  VirusCarrier(input[0].size() / 2, input.size() / 2, burster.burstPartOne)
    assert vc.currV == 1
    assert vc.currH == 1
    10000.times {
        vc.burst(grid)
    }
    assert burster.infected == 5587
}

testBurstPartOne()

def partOne() {
    def input = new File("../resources/dec22.txt").readLines()
    Map<Point, NodeState> grid = createGrid(input)
    def burster = new BursterPartOne()
    VirusCarrier vc = new  VirusCarrier(input[0].size() / 2, input.size() / 2, burster.burstPartOne)
    10000.times {
        vc.burst(grid)
    }
    println burster.infected
}

partOne()

class BursterPartTwo {
    int infected
    def burstPartTwo = {
        Map<Point, NodeState> grid ->
            Point p = new Point(currH, currV)
            NodeState curr = grid.getOrDefault(p, NodeState.Clean)
            if (curr == NodeState.Clean) {
                turnLeft()
                grid.put(p, NodeState.Weakened)
            }
            else if (curr == NodeState.Weakened) {
                grid.put(p, NodeState.Infected)
                ++infected
            }
            else if (curr == NodeState.Infected) {
                turnRight()
                grid.put(p, NodeState.Flagged)
            }
            else { // Flagged
                turnLeft().turnLeft()
                grid.remove(p)
            }
            walk()
    }
}

// Clean nodes become weakened.
// Weakened nodes become infected.
// Infected nodes become flagged.
// Flagged nodes become clean.


// If it is clean, it turns left.
// If it is weakened, it does not turn, and will continue moving in the same direction.
// If it is infected, it turns right.
// If it is flagged, it reverses direction, and will go back the way it came.

def testBurstPartTwo() {
    def input = ['..#', '#..', '...']
    Map<Point, NodeState> grid = createGrid(input)
    def burster = new BursterPartTwo()
    VirusCarrier vc = new  VirusCarrier(input[0].size() / 2, input.size() / 2, burster.burstPartTwo)
    assert vc.currV == 1
    assert vc.currH == 1
    10000000.times {
        vc.burst(grid)
    }
    assert burster.infected == 2511944
}

//testBurstPartTwo()

def partTwo() {
    def input = new File("../resources/dec22.txt").readLines()
    Map<Point, NodeState> grid = createGrid(input)
    def burster = new BursterPartTwo()
    VirusCarrier vc = new  VirusCarrier(input[0].size() / 2, input.size() / 2, burster.burstPartTwo)
    10000000.times {
        vc.burst(grid)
    }
    println burster.infected
}

partTwo()