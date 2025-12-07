
def reallocate(List<Integer> memoryBanks) {
    def mbs = new ArrayList(memoryBanks)
    def memory = mbs.max()
    def index = mbs.indexOf(memory)
    mbs[index] = 0
    while (memory > 0) {
        index = (index + 1) % mbs.size()
        mbs[index]++
        --memory
    }
    mbs
}

assert reallocate([0, 2, 7, 0]) == [2, 4, 1, 2]
assert reallocate([2, 4, 1, 2]) == [3, 1, 2, 3]
assert reallocate([3, 1, 2, 3]) == [0, 2, 3, 4]
assert reallocate([0, 2, 3, 4]) == [1, 3, 4, 1]
assert reallocate([1, 3, 4, 1]) == [2, 4, 1, 2]

def reallocationsUntilDuplicate(List<Integer> memoryBanks) {
    def configurations = new ArrayList<List<Integer>>()
    List<Integer> mb = memoryBanks
    while (!configurations.contains(mb)) {
        configurations.add(mb)
        mb = reallocate(mb)
    }
    configurations
}

assert reallocationsUntilDuplicate([0, 2, 7, 0]).size() == 5


def reallocationsUntilLoop(List<Integer> memoryBanks) {
    def configurations = new ArrayList<List<Integer>>()
    List<Integer> mb = memoryBanks
    configurations.add(mb)
    mb = reallocate(mb)
    while (!mb.equals(memoryBanks)) {
        configurations.add(mb)
        mb = reallocate(mb)
    }
    configurations
}

assert reallocationsUntilLoop([2, 4, 1, 2]).size() == 4

def memoryBanks = [2, 8, 8, 5, 4, 2, 3, 1, 5, 5, 1, 2, 15, 13, 5, 14]

def reallocs = reallocationsUntilDuplicate(memoryBanks)
println reallocs.size()
def duplicate = reallocate(reallocs[-1])
def loops = reallocationsUntilLoop(duplicate)
println loops.size()
