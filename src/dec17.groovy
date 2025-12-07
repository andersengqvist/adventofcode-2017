
class BufferNode {
    BufferNode prev
    BufferNode next
    int value

    BufferNode(int val) {
        this.value = val
        this.next = this
        this.prev = this
    }

    BufferNode append(BufferNode other) {
        def nextNext = next
        this.next = other
        other.prev = this
        other.next = nextNext
        nextNext.prev = other
        other
    }

    BufferNode get(int idx) {
        def node = this
        for (int i=0; i<idx; ++i) {
            node = node.next
        }
        node
    }

    @Override
    boolean equals(Object obj) {
        if (obj instanceof  BufferNode) {
            return false
        }
        BufferNode other = (BufferNode) obj
        value == other.value && prev.is(other.prev) && next.is(other.next)
    }
}

class Buffer {
    BufferNode first = new BufferNode(0)

    @Override
    String toString() {
        def sb = new StringBuilder()
        sb.append('[')
        sb.append(first.value)
        def next = first.next
        while (next != first) {
            sb.append(',')
            sb.append(next.value)
            next = next.next
        }
        sb.append(']')
        sb.toString()
    }
}

def partOne() {
    def stepSize = 314
    def buffer = new Buffer()
    def current = buffer.first
    for (int i = 1; i < 2018; ++i) {
        current = current.get(stepSize)
        current = current.append(new BufferNode(i))
    }
    println current.next.value
}

partOne()

def partTwo() {
    def stepSize = 314
    def buffer = new Buffer()
    def current = buffer.first
    for (int i = 1; i <= 50000000; ++i) {
        current = current.get(stepSize)
        current = current.append(new BufferNode(i))
    }
    println buffer.first.next.value
}

partTwo()