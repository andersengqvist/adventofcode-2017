
class Packet19 {
    int dirV = 1
    int dirH = 0
    int currV = 0
    int currH = 0
    int steps = 0

    def walk(List<String> map) {
        while (map[currV][currH] == ' ') {
            ++currH
        }

        boolean ws = false
        while (!ws) {
            String symbol = map[currV][currH]
            //print "${currV},${currH}: ${symbol}. "

            if (symbol == '-' || symbol == '|' || symbol == '>') {
                //println "Walkin on"
            }
            else if (symbol == '+') {
                //println "Turning"
                if (dirV != 0) {
                    if (currV < map.size() && currH < map[currV].size() - 1 && map[currV][currH + 1] == '-') {
                        dirH = 1
                    }
                    else if (currH > 0 && map[currV][currH - 1] == '-') {
                        dirH = -1
                    }
                    else {
                        throw new RuntimeException("Do not know where to turn at ${currV},${currH}. Direction ${dirV},${dirH}")
                    }
                    dirV = 0
                }
                else {
                    if (currV + 1 < map.size() && currH < map[currV + 1].size() && map[currV + 1][currH] == '|') {
                        dirV = 1
                    }
                    else if (currV > 0 && currH < map[currV - 1].size() && map[currV - 1][currH] == '|') {
                        dirV = -1
                    }
                    else {
                        throw new RuntimeException("Do not know where to turn at ${currV},${currH}. Direction ${dirV},${dirH}")
                    }
                    dirH = 0
                }
            }
            else if (symbol == ' ') {
                //println "whitespace"
                ws = true
            }
            else {
                print symbol
                //println ""
            }
            currV += dirV
            currH += dirH
            ++steps
            //if (currV == 59 && currH == 115) {
            //    qwer++
            //    if (qwer == 10) {
            //        throw new RuntimeException("Do not know where to turn at ${currV},${currH}. Direction ${dirV},${dirH}")
            //    }
            //}
        }
        println ""
        println steps - 1 // Do not count the whitespace
    }
}

static List<char[]> getMap(List<String> lines) {
    lines.collect { line ->
        line.getChars()
    }
}

List<String> map = new File("../resources/dec19.txt").readLines()
def packet = new Packet19()
packet.walk(map)