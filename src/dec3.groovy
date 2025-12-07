import advent.Point

/**
 * Really slow...
 *
 * @param c the closure
 */
static def spiralWalk(Closure c) {
    int bound = 1
    int currX = 0
    int currY = 0
    int step = 1
    if (c(currX, currY, step)) {
        return
    }
    while (bound < 2000) {
        while (currX++ < bound) {
            ++step
            if (c(currX, currY, step)) {
                return
            }
        }
        --currX
        while (currY++ < bound) {
            ++step
            if (c(currX, currY, step)) {
                return
            }
        }
        --currY
        while (currX-- > -bound) {
            ++step
            if (c(currX, currY, step)) {
                return
            }
        }
        ++currX
        while (currY-- > -bound) {
            ++step
            if (c(currX, currY, step)) {
                return
            }
        }
        ++currY
        ++bound
    }
}


static def pointAt(int address) {
    if (address == 1) {
        return new Point(0, 0)
    }
    int bound = 1
    int currX = 0
    int currY = 0
    int value = 1
    while (true) {
        while (currX++ < bound) {
            ++value
            if (value == address) {
                return new Point(currX, currY)
            }
        }
        --currX
        while (currY++ < bound) {
            ++value
            if (value == address) {
                return new Point(currX, currY)
            }
        }
        --currY
        while (currX-- > -bound) {
            ++value
            if (value == address) {
                return new Point(currX, currY)
            }
        }
        ++currX
        while (currY-- > -bound) {
            ++value
            if (value == address) {
                return new Point(currX, currY)
            }
        }
        ++currY
        ++bound
    }

    /*
    int theX = 0
    int theY = 0
    spiralWalk { x, y, step ->
        if (step == address) {
            theX = x
            theY = y
            return false
        }
    }
    return new Point(theX, theY)
    */
}

assert pointAt(1) == new Point(0,0)
assert pointAt(3) == new Point(1,1)
assert pointAt(5) == new Point(-1,1)
assert pointAt(6) == new Point(-1,0)
assert pointAt(7) == new Point(-1,-1)
assert pointAt(8) == new Point(0,-1)
assert pointAt(9) == new Point(1,-1)
assert pointAt(13) == new Point(2,2)
assert pointAt(17) == new Point(-2,2)
assert pointAt(21) == new Point(-2,-2)
assert pointAt(23) == new Point(0,-2)

static def taxiDistance(Point p) {
    Math.abs(p.x) + Math.abs(p.y)
}

assert taxiDistance(new Point(0,0)) == 0
assert taxiDistance(new Point(2,1)) == 3
assert taxiDistance(new Point(-2,0)) == 2
assert taxiDistance(pointAt(1024)) == 31

println(taxiDistance(pointAt(368078)))

class Grid {
    private Map<Point, Integer> values = new HashMap<>()

    def hasValue(Point p) {
        values.containsKey(p)
    }

    def getOrDefault(Point p) {
        if (values.containsKey(p)) {
            return values.get(p)
        }
        0
    }

    def storeValue(Point p, int val) {
        if (!hasValue(p)) {
            values.put(p, val)
        }
        else {
            throw new IllegalArgumentException("Already has value ${values.get(p)} at point ${p}")
        }
    }

    def maxVal() {
        values.values().max()
    }
}

static def sum(Grid grid, Point p) {
    def sum = 0
    for (int x=p.x-1; x<=p.x+1; ++x) {
        for (int y=p.y-1; y<=p.y+1; ++y) {
            sum += grid.getOrDefault(new Point(x, y))
        }
    }
    sum
}

static def createGrid(int toMax) {
    Grid grid = new Grid()
    grid.storeValue(new Point(0,0), 1)
    int bound = 1
    int currX = 0
    int currY = 0
    while (true) {
        while (currX++ < bound) {
            def p = new Point(currX, currY)
            def val = sum(grid, p)
            grid.storeValue(p, val)
            if (val > toMax)
                return grid
        }
        --currX
        while (currY++ < bound) {
            def p = new Point(currX, currY)
            def val = sum(grid, p)
            grid.storeValue(p, val)
            if (val > toMax)
                return grid
        }
        --currY
        while (currX-- > -bound) {
            def p = new Point(currX, currY)
            def val = sum(grid, p)
            grid.storeValue(p, val)
            if (val > toMax)
                return grid
        }
        ++currX
        while (currY-- > -bound) {
            def p = new Point(currX, currY)
            def val = sum(grid, p)
            grid.storeValue(p, val)
            if (val > toMax)
                return grid
        }
        ++currY
        ++bound
    }
}

assert createGrid(806).getOrDefault(new Point(0,0)) == 1
assert createGrid(806).getOrDefault(new Point(0,1)) == 4
assert createGrid(806).getOrDefault(new Point(-1,-1)) == 11
assert createGrid(806).getOrDefault(new Point(1,-1)) == 25
assert createGrid(806).getOrDefault(new Point(2,2)) == 59
assert createGrid(806).getOrDefault(new Point(-2,-2)) == 362

assert createGrid(805).maxVal() == 806

println(createGrid(368078).maxVal())