
class SoundCard {
    final Map<String, Long> register = new HashMap<String, Long>()
    long freq = 0
        
    long get(String reg) {
        register.getOrDefault(reg, 0)
    }
    
}

static long getValue(def prg, String y) {
    if (y.isLong()) {
        y as Long
    }
    else {
        prg.get(y)
    }
}

static List<String[]> parseInstructions(List<String> inst) {
    inst.collect {
        it.split()
    }
}

def partOne(List<String[]> instructions) {
    SoundCard mp = new SoundCard()
    
    int currInstruction = 0
    while (currInstruction >= 0 && currInstruction < instructions.size()) {
        String[] instruction = instructions[currInstruction]
        String op = instruction[0]
        if ("snd" == op) {
            mp.freq = getValue(mp, instruction[1])
            //println("Playing frequenzy " + mp.freq)
            ++currInstruction
        }
        else if ("set" == op) {
            def newVal = getValue(mp, instruction[2])
            //println("Setting ${instruction[1]} to ${newVal}")
            mp.register.put(instruction[1], newVal)
            ++currInstruction
        }
        else if ("add" == op) {
            def newVal = mp.register.getOrDefault(instruction[1], 0) + getValue(mp, instruction[2])
            //println("Setting ${instruction[1]} to ${newVal}")
            mp.register.put(instruction[1], newVal)
            ++currInstruction
        }
        else if ("mul" == op) {
            def newVal = mp.register.getOrDefault(instruction[1], 0) * getValue(mp, instruction[2])
            //println("Setting ${instruction[1]} to ${newVal}")
            mp.register.put(instruction[1], newVal)
            ++currInstruction
        }
        else if ("mod" == op) {
            def newVal = mp.register.getOrDefault(instruction[1], 0) % getValue(mp, instruction[2])
            //println("Setting ${instruction[1]} to ${newVal}")
            mp.register.put(instruction[1], newVal)
            ++currInstruction
        }
        else if ("rcv" == op) {
            if (mp.register.getOrDefault(instruction[1], 0) != 0) {
                mp.register.put(instruction[1], mp.freq)
                println("Receiving frequenzy " + mp.freq)
                currInstruction = -1
            }
            else {
                ++currInstruction
            }
        }
        else if ("jgz" == op) {
            if (mp.register.getOrDefault(instruction[1], 0) > 0) {
                currInstruction += (int) getValue(mp, instruction[2])
            }
            else {
                ++currInstruction
            }
        }
        else {
            throw new RuntimeException("Unknown operator: " + op)
        }
    }
}

List<String[]> instructions = parseInstructions(new File("../resources/dec18.txt").readLines())
partOne(instructions)

class Program18 {
    BigInteger id
    final Map<String, BigInteger> register = new HashMap<>()
    final Queue<BigInteger> inbox = new LinkedList<>()
    BigInteger currInstruction = 0
    int numSent = 0
    
    Program18(long id) {
        this.id = id
    }

    BigInteger get(String reg) {
        if (reg.isBigInteger()) {
            throw new RuntimeException(reg + " is numeric")
        }
        if ('p' == reg) {
            register.getOrDefault(reg, id)
        }
        else {
            register.getOrDefault(reg, BigInteger.ZERO)
        }
    }

    BigInteger getValue(String key) {
        if (key.isBigInteger()) {
            key as BigInteger
        }
        else {
            get(key)
        }
    }
    
    def set(String reg, BigInteger value) {
        register.put(reg, value)
    }
}

static def run(List<String[]> instructions, Program18 target, Program18 other) {
    boolean locked = false
    while (!locked && target.currInstruction >= 0 && target.currInstruction < instructions.size()) {
        String[] instruction = instructions[target.currInstruction]
        String op = instruction[0]
        if ("snd" == op) {
            other.inbox.add(target.getValue(instruction[1]))
            //println("${target.currInstruction}: Sending ${target.getValue(instruction[1])} from ${target.id}")
            ++target.numSent
            ++target.currInstruction
        }
        else if ("set" == op) {
            def newVal = target.getValue(instruction[2])
            //println("${target.currInstruction}: Setting ${instruction[1]} to ${newVal} in ${target.id}")
            target.set(instruction[1], newVal)
            ++target.currInstruction
        }
        else if ("add" == op) {
            def newVal = target.get(instruction[1]) + target.getValue(instruction[2])
            target.set(instruction[1], newVal)
            //println("${target.currInstruction}: Setting ${instruction[1]} to ${newVal} in ${target.id}")
            ++target.currInstruction
        }
        else if ("mul" == op) {
            def newVal = target.get(instruction[1]) * target.getValue(instruction[2])
            target.set(instruction[1], newVal)
            //println("${target.currInstruction}: Setting ${instruction[1]} to ${newVal} in ${target.id}")
            ++target.currInstruction
        }
        else if ("mod" == op) {
            def newVal = target.get(instruction[1]) % target.getValue(instruction[2])
            target.set(instruction[1], newVal)
            //println("${target.currInstruction}: Setting ${instruction[1]} to ${newVal} in ${target.id}")
            ++target.currInstruction
        }
        else if ("rcv" == op) {
            if (target.inbox.isEmpty()) {
                locked = true
                //println("${target.currInstruction}: ${target.id} is locked")
            }
            else {
                def val = target.inbox.remove()
                //println("Receiving ${val} in ${target.id}, inbox: ${target.inbox.size()}")
                target.set(instruction[1],val)
                ++target.currInstruction
            }
        }
        else if ("jgz" == op) {
            if (target.getValue(instruction[1]) > 0) {
                def prevInstruction = target.currInstruction
                target.currInstruction += target.getValue(instruction[2])
                //println("${prevInstruction}: Modifying current instruction to ${target.currInstruction}")
            }
            else {
                //println("${target.currInstruction}: Increasing instruction")
                ++target.currInstruction
            }
        }
        else {
            throw new RuntimeException("Unknown operator: " + op)
        }
    }
}

def partTwo(List<String[]> instructions) {
    Program18 p0 = new Program18(0)
    Program18 p1 = new Program18(1)
    run(instructions, p0, p1)
    run(instructions, p1, p0)
    while (!(p0.inbox.isEmpty() || p0.currInstruction < 0 || p0.currInstruction >= instructions.size()) ||
           !(p1.inbox.isEmpty() || p1.currInstruction < 0 || p1.currInstruction >= instructions.size())) {
        run(instructions, p0, p1)
        run(instructions, p1, p0)
    }
    println p1.numSent
}

partTwo(instructions)