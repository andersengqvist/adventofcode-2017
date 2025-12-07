
class Scanner {
    final int depth
    final int range
    int position = 1
    int direction = 1

    Scanner(int depth, int range) {
        this.depth = depth
        this.range = range
    }

    def stepPosition() {
        position = position + direction
        //println("Scanner ${depth} pos ${position}")
        if (position == range) {
            direction = -1
        }
        else if (position == 1) {
            direction = 1
        }
        if (position < 1) {
            throw new RuntimeException("Oops, i stepped back too far")
        }
        if (position > range) {
            throw new RuntimeException("Oops, i stepped too far")
        }
    }

    def stepPositions(int steps) {
        int round = range * 2 - 2 // Number of steps before back at current position again
        int remainingSteps = steps % round
        
        for (int i=0; i<remainingSteps; ++i) {
            stepPosition()
        }
        this
    }

    def isHit(int pos = 1) {
        //println("Scanner ${depth} position ${position}, hit at ${pos}? ${position == pos}")
        return position == pos
    }

    def reset () {
        this.position = 1
        this.direction = 1
    }
}

assert new Scanner(0, 2).stepPositions(0).position == 1
assert new Scanner(0, 2).stepPositions(1).position == 2
assert new Scanner(0, 2).stepPositions(2).position == 1
assert new Scanner(0, 2).stepPositions(3).position == 2

assert   new Scanner(0, 2).stepPositions(0).isHit()
assert ! new Scanner(0, 2).stepPositions(1).isHit()
assert   new Scanner(0, 2).stepPositions(2).isHit()
assert ! new Scanner(0, 2).stepPositions(3).isHit()

assert new Scanner(0, 5).stepPositions(0).position == 1
assert new Scanner(0, 5).stepPositions(1).position == 2
assert new Scanner(0, 5).stepPositions(2).position == 3
assert new Scanner(0, 5).stepPositions(3).position == 4
assert new Scanner(0, 5).stepPositions(4).position == 5
assert new Scanner(0, 5).stepPositions(5).position == 4
assert new Scanner(0, 5).stepPositions(6).position == 3
assert new Scanner(0, 5).stepPositions(7).position == 2
assert new Scanner(0, 5).stepPositions(8).position == 1
assert new Scanner(0, 5).stepPositions(9).position == 2
assert new Scanner(0, 5).stepPositions(10).position == 3

assert   new Scanner(0, 5).stepPositions(0).isHit()
assert ! new Scanner(0, 5).stepPositions(1).isHit()
assert ! new Scanner(0, 5).stepPositions(2).isHit()
assert ! new Scanner(0, 5).stepPositions(3).isHit()
assert ! new Scanner(0, 5).stepPositions(4).isHit()
assert ! new Scanner(0, 5).stepPositions(5).isHit()
assert ! new Scanner(0, 5).stepPositions(6).isHit()
assert ! new Scanner(0, 5).stepPositions(7).isHit()
assert   new Scanner(0, 5).stepPositions(8).isHit()
assert ! new Scanner(0, 5).stepPositions(9).isHit()
assert ! new Scanner(0, 5).stepPositions(10).isHit()

static List<Scanner> getScanners(List<String> lines) {
    lines.collect { line ->
        def res = line.split(":")
        new Scanner(res[0] as int, res[1] as int)
    }
}

static def firewallSim(List<Scanner> scanners, int delay, Closure c) {
    scanners*.reset()
    for (Scanner s: scanners) {
        s.stepPositions(delay + s.depth)
        if (s.isHit()) {
            if (!c(s)) {
                break
            }
        }
    }
}

static int hitPoints(List<Scanner> scanners) {
    def points = 0
    firewallSim(scanners, 0) { scanner ->
        points += scanner.depth * scanner.range
        true
    }
    points
}

assert hitPoints(getScanners([
    "0: 3",
    "1: 2",
    "4: 4",
    "6: 4"
])) == 24

assert hitPoints([
    new Scanner(0, 3),
    new Scanner(1, 2),
    new Scanner(4, 4),
    new Scanner(6, 4)
]) == 24

static int findDelay(List<Scanner> scanners) {
    /*
    for (int delay=0; delay<10_000_000; ++delay) {
        def hit = false
        firewallSim(scanners, delay) { scanner ->
            //println("Hit at delay ${delay}, pos: ${scanner.depth}")
            hit = true
            !hit
        }

        if (!hit) {
            return delay
        }
    }
    */
    // Much faster:
    for (int delay=0; delay<10_000_000; ++delay) {
        boolean found = false
        for (int i=0; i<scanners.size(); ++i) {
            def scanner = scanners[i]
            if ((delay + scanner.depth) % (scanner.range * 2 - 2) == 0) {
                // Found
                //println("Hit at delay ${delay}, pos: ${scanner.depth}")
                found = true
                i = scanners.size()
            }
        }
        if (!found) {
            return delay
        }
    }
    throw new RuntimeException("Could not find delay")
}

def tst = [
    new Scanner(0, 3),
    new Scanner(1, 2),
    new Scanner(4, 4),
    new Scanner(6, 4)
]
assert hitPoints(tst) == 24
assert hitPoints(tst) == 24
assert findDelay(tst) == 10
assert findDelay(tst) == 10

assert findDelay([
    new Scanner(0, 3),
    new Scanner(1, 2),
    new Scanner(4, 4),
    new Scanner(6, 4)
]) == 10

List<Scanner> scanners = getScanners(new File("../resources/dec13.txt").readLines())
println hitPoints(scanners)
println findDelay(scanners)


