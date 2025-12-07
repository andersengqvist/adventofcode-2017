@groovy.transform.Canonical
class Particle20 {
    int index
    long[] pos
    long[] vel
    long[] acc

    def tick() {
        vel[0] += acc[0]
        vel[1] += acc[1]
        vel[2] += acc[2]

        pos[0] += vel[0]
        pos[1] += vel[1]
        pos[2] += vel[2]
    }

    long distance() {
        Math.abs(pos[0]) + Math.abs(pos[1]) + Math.abs(pos[2])
    }

    long acceleration() {
        Math.abs(acc[0]) + Math.abs(acc[1]) + Math.abs(acc[2])
    }
}

List<Particle20> parseInput(List<String> lines) {
    int index = 0
    lines.collect { line ->
        // p=<-4004,-873,346>, v=<33,-59,-26>, a=<16,10,1>
        def match = (line =~ /p=<(-?\d+),(-?\d+),(-?\d+)>, v=<(-?\d+),(-?\d+),(-?\d+)>, a=<(-?\d+),(-?\d+),(-?\d+)>/)
        if (match) {
            String name = match[0][1].trim()

            new Particle20(
                    index++,
                    [match[0][1] as long, match[0][2] as long, match[0][3] as long] as long[],
                    [match[0][4] as long, match[0][5] as long, match[0][6] as long] as long[],
                    [match[0][7] as long, match[0][8] as long, match[0][9] as long] as long[]
            )
        }
        else {
            println "wtf: " + line
        }
    }
}



def partOne() {
    List<Particle20> particles = parseInput(new File("../resources/dec20.txt").readLines())

    // Sort by slowest acceleration just to get the picture
    // The one with smallest acc value should be closest in the long run
    particles.sort { it.acceleration() }
    println particles[0]

    // Run simulation til everything have settled
    particles.sort { it.distance() }
    int idx = particles[0].index
    int count = 0
    while (count < 400) {
        particles*.tick()
        particles.sort { it.distance() }
        int newIdx = particles[0].index
        if (newIdx == idx) {
            ++count
        } else {
            idx = newIdx
            count = 0
        }
    }
    println particles[0]
}

//partOne()

static List<Particle20> removeCollisions(List<Particle20> particles) {
    particles.groupBy {
        new Tuple(it.pos[0], it.pos[1], it.pos[2])
    }.values().findAll {
        it.size() == 1
    }.flatten() as List<Particle20>
}

def partTwo() {
    List<Particle20> particles = parseInput(new File("../resources/dec20.txt").readLines())

    println particles.size()

    // Run simulation til everything have settled
    int noHit = 0
    while (noHit < 40000) {
        particles*.tick()
        int sz = particles.size()
        particles = removeCollisions(particles)
        int newSz = particles.size()
        if (sz == newSz) {
            ++noHit
        } else {
            noHit = 0
        }
    }
    println particles.size()
}

partTwo()