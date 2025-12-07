/**
 * Returns the pair [index, chars] where
 * index - the index after the closing >
 * chars - number of characters in garbage (not escape char or what it is escaping, not opening and closing <>)
 * @param stream The string stream
 * @param beginIndex the begin index of the garbage
 * @return
 */
static Tuple2<Integer, Integer> indexAfterGarbage(String stream, int beginIndex) {
    if (stream.charAt(beginIndex) != '<' as char) {
        throw new IllegalArgumentException("Invalid begin index ${beginIndex}")
    }
    int idx = beginIndex + 1
    int chars = 0
    while (stream.charAt(idx) != '>' as char) {
        if (stream.charAt(idx) == '!' as char) {
            idx = idx + 2
        }
        else {
            ++idx
            ++chars
        }
    }
    new Tuple2(idx + 1, chars)
}

assert indexAfterGarbage("<><><>>>", 0) == new Tuple2(2, 0)
assert indexAfterGarbage("<random characters>some more>", 0) == new Tuple2(19, 17)
assert indexAfterGarbage("<<<<> hello", 0) == new Tuple2(5, 3)
assert indexAfterGarbage("<{!>}> world", 0) == new Tuple2(6, 2)
assert indexAfterGarbage("<!!>>", 0) == new Tuple2(4, 0)
assert indexAfterGarbage("<!!!>>>", 0) == new Tuple2(6, 0)
assert indexAfterGarbage("<{o\"i!a,!><{i<a>>", 0) == new Tuple2(16, 10)

/**
 * Returns the pair [index, chars] where
 * index - the index after the closing } of the group
 * chars - total number of characters of garbage in group
 * @param stream the stream
 * @param beginIndex the begin indewx
 * @param level the current level of the group
 * @param c closure to call with params beginIndex, endIndex, level of group, will be called for this group and all subgroups
 * @return
 */
static Tuple2<Integer, Integer> indexAfterGroup(String stream, int beginIndex, int level, Closure c = { begin, end, lvl -> }) {
    if (stream.charAt(beginIndex) != '{' as char) {
        throw new IllegalArgumentException("Invalid begin index ${beginIndex}")
    }
    int idx = beginIndex + 1
    int chars = 0
    char currChar = stream.charAt(idx)
    while (currChar != '}' as char) {
        if (currChar == '{') {
            def result = indexAfterGroup(stream, idx, level + 1, c)
            idx = result.first
            chars += result.second
        }
        else if (currChar == '<') {
            def result =  indexAfterGarbage(stream, idx)
            idx = result.first
            chars += result.second
        }
        else if (currChar == ',') {
            ++idx
        }
        else {
            throw new IllegalArgumentException("Unexpected char '${currChar}' at index ${idx}")
        }
        currChar = stream.charAt(idx)
    }
    c(beginIndex, idx, level)
    new Tuple2(idx + 1, chars)
}

assert indexAfterGroup("{}", 0, 1) == new Tuple2(2, 0)
assert indexAfterGroup("{{{}}}", 0, 1) == new Tuple2(6, 0)
assert indexAfterGroup("{{},{}}", 0, 1) == new Tuple2(7, 0)
assert indexAfterGroup("{{{},{},{{}}}}", 0, 1) == new Tuple2(14, 0)
assert indexAfterGroup("{<{},{},{{}}>}", 0, 1) == new Tuple2(14, 10)
assert indexAfterGroup("{<a>,<a>,<a>,<a>}", 0, 1) == new Tuple2(17, 4)
assert indexAfterGroup("{{<a>},{<a>},{<a>},{<a>}}", 0, 1) == new Tuple2(25, 4)
assert indexAfterGroup("{{<!>},{<!>},{<!>},{<a>}}", 0, 1) == new Tuple2(25, 13)

/**
 * Counts the points in the stream.
 * Returns a pair [ponts, characters] where
 * points - the sum of all levels
 * characters - total number of characters in stream
 * @param stream the stream
 * @return
 */
static Tuple2<Integer, Integer>  countPoints(String stream){
    int points = 0
    def result = indexAfterGroup(stream, 0, 1) { begin, end, lvl ->
        points += lvl
    }
    new Tuple2(points, result.second)
}

assert countPoints("{}")  == new Tuple2(1, 0)
assert countPoints("{{{}}}")  == new Tuple2(6, 0)
assert countPoints("{{},{}}")  == new Tuple2(5, 0)
assert countPoints("{{{},{},{{}}}}")  == new Tuple2(16, 0)
assert countPoints("{<a>,<a>,<a>,<a>},")  == new Tuple2(1, 4)
assert countPoints("{{<ab>},{<ab>},{<ab>},{<ab>}}")  == new Tuple2(9, 8)
assert countPoints("{{<!!>},{<!!>},{<!!>},{<!!>}}")  == new Tuple2(9, 0)
assert countPoints("{{<a!>},{<a!>},{<a!>},{<ab>}}")  == new Tuple2(3, 17)


String stream = new File("../resources/dec9.txt").readLines().join("")
println countPoints(stream)