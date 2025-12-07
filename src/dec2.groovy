
def slurpNumbers() {

    new File("../resources/dec2.txt").readLines().collect { line ->
        line.split().collect {
            Integer.parseInt(it.trim())
        }
    }
}

def difference(def list) {
    list.max() - list.min()
}

assert difference([5, 1, 9, 5]) == 8
assert difference([7, 5, 3]) == 4
assert difference([2, 4, 6, 8]) == 6

def checksum(def spreadsheet) {
    spreadsheet.inject(0) { current, row ->
        current + difference(row)
    }
}

assert checksum([[5, 1, 9, 5], [7, 5, 3], [2, 4, 6, 8]]) == 18

def divisinor(def list) {
    for (int i=0; i<list.size(); ++i) {
        for (int j=i+1; j<list.size(); ++j) {
            def nom = Math.max(list[i], list[j])
            def den = Math.min(list[i], list[j])
            if (nom % den == 0) {
                return nom / den
            }
        }
    }
    return 0
}

assert divisinor([5, 9, 2, 8]) == 4
assert divisinor([9, 4, 7, 3]) == 3
assert divisinor([3, 8, 6, 5]) == 2

def divisinorsum(def spreadsheet) {
    spreadsheet.inject(0) { current, row ->
        current + divisinor(row)
    }
}

assert divisinorsum([[5, 9, 2, 8], [9, 4, 7, 3], [3, 8, 6, 5]]) == 9

def spreadsheet = slurpNumbers()

println(checksum(spreadsheet))
println(divisinorsum(spreadsheet))

