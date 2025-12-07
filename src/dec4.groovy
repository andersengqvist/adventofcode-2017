
def isValid(String passphrase) {
    passphrase.tokenize().countBy {
        it.trim()
    }.values().max() < 2
}

assert isValid("aa bb cc dd ee") == true
assert isValid("aa bb cc dd aa") == false
assert isValid("aa bb cc dd aaa") == true
assert isValid("gio iqklmro noqablo bab jiqc rwebyg rqkloim wzmgs uunl amqs iwj") == true

def isValid2(String passphrase) {
    passphrase.tokenize().countBy {
        it.trim().toList().sort().join("")
    }.values().max() < 2
}

assert isValid2("abcde fghij") == true
assert isValid2("abcde xyz ecdab") == false
assert isValid2("a ab abc abd abf abj") == true
assert isValid2("iiii oiii ooii oooi oooo") == true
assert isValid2("oiii ioii iioi iiio") == false


def countValid(def passphrases) {
    passphrases.count {
        isValid(it)
    }
}

assert countValid(["aa bb cc dd ee", "aa bb cc dd aa", "aa bb cc dd aaa"]) == 2

def countValid2(def passphrases) {
    passphrases.count {
        isValid2(it)
    }
}

def lines = new File("../resources/dec4.txt").readLines()
println countValid(lines)
println countValid2(lines)