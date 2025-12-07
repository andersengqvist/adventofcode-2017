
class CoProc23 {
    final Map<String, Long> register = new HashMap<>()
    int currInstruction = 0
    int muls = 0
    Long get(String reg) {
        if (reg.isLong()) {
            throw new RuntimeException(reg + " is numeric")
        }
        register.getOrDefault(reg, 0L)
    }

    Long getValue(String key) {
        if (key.isLong()) {
            key as Long
        }
        else {
            get(key)
        }
    }

    def set(String reg, Long value) {
        register.put(reg, value)
    }

    def run(List<String[]> instructions) {
        while (currInstruction >= 0 && currInstruction < instructions.size()) {
            String[] instruction = instructions[currInstruction]
            String op = instruction[0]
            if ("set" == op) {
                def newVal = getValue(instruction[2])
                println("${currInstruction}: Setting ${instruction[1]} to ${newVal}")
                set(instruction[1], newVal)
                ++currInstruction
            }
            else if ("sub" == op) {
                def newVal = get(instruction[1]) - getValue(instruction[2])
                println("${currInstruction}: Subtracting ${getValue(instruction[2])} from ${instruction[1]} to ${newVal}")
                set(instruction[1], newVal)
                ++currInstruction
            }
            else if ("mul" == op) {
                def newVal = get(instruction[1]) * getValue(instruction[2])
                println("${currInstruction}: Multiplying ${getValue(instruction[2])} with ${instruction[1]} to ${newVal}")
                set(instruction[1], newVal)
                ++currInstruction
                ++muls
            }
            else if ("jnz" == op) {
                if (getValue(instruction[1]) != 0) {
                    def prevInstruction = currInstruction
                    currInstruction += getValue(instruction[2])
                    println("${prevInstruction}: Modifying current instruction to ${currInstruction}")
                }
                else {
                    println("${currInstruction}: Increasing instruction")
                    ++currInstruction
                }
            }
            else {
                throw new RuntimeException("Unknown operator: " + op)
            }
        }
    }
}

static List<String[]> parseInstructions(List<String> inst) {
    inst.collect {
        it.split()
    }
}

static def partOne(List<String[]> instructions) {
    CoProc23 target = new CoProc23()
    target.run(instructions)
    println target.muls
}
/*
function is_prime(n)
if n ≤ 1
return false
else if n ≤ 3
return true
else if n mod 2 = 0 or n mod 3 = 0
return false
let i ← 5
while i * i ≤ n
if n mod i = 0 or n mod (i + 2) = 0
return false
i ← i + 6
return true
*/
static boolean isPrime(long n) {
    /*
    if (n <= 1) {
        return false
    }
    else if (n <= 3) {
        return true
    }
    else if (n % 2 == 0 || n % 3 == 0) {
        return false
    }
    else {
        int i = 5
        while (i * i <= n) {
            if (n % i == 0 || n % (i + 2) == 0) {
                return false
            }
            i += 6
        }
        return true
    }
    */
    //for(let i = 2, s = Math.sqrt(num); i <= s; i++)
    //if(num % i === 0) return false;
    //return num !== 1;
    if (n <= 1) {
        return false
    }
    long s = Math.sqrt(n)
    for (int i=2; i<=s; ++i) {
        if (n % i == 0) {
            return false
        }
    }
    return true
}

assert isPrime(2)
assert isPrime(3)
assert !isPrime(4)
assert isPrime(5)
assert !isPrime(6)
assert isPrime(7)
assert !isPrime(7819)
assert isPrime(7919)


static def partTwo() {
    int h = 0
    for (long b=108400; b<=125400; b+=17) {
        if (!isPrime(b)) {
            h = h + 1
        }
    }
    println h
}

List<String[]> instructions = parseInstructions(new File("../resources/dec23.txt").readLines())
partOne(instructions)
partTwo()



/*
h is increased if b is divisible; i.e. not prime
int h = 0
for (int b=108400; b<=125400; b+=17) {
    int f = 1
    for (int d=2; d<b; ++d) {
        for (int e=2; e<b; ++e) {
            int g = d * e
            if (g - b == 0) {
                f = 0
            }
        }
    }
    if (f == 0) {
        h = h + 1
    }
}

set b 84
set c b
jnz a 2
jnz 1 5
mul b 100
sub b -100000
set c b
sub c -17000
set f 1
set d 2
set e 2
set g d
mul g e
sub g b
jnz g 2
set f 0
sub e -1
set g e
sub g b
jnz g -8
sub d -1
set g d
sub g b
jnz g -13
jnz f 2
sub h -1
set g b
sub g c
jnz g 2
jnz 1 3
sub b -17
jnz 1 -23
*/