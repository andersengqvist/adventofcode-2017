import advent.Matrix

/**
 * A matrix of matrices.
 */
class Grid21 {
    private final Matrix[][] matrices

    Grid21(Matrix[][] matrx) {
        this.matrices = new Matrix[matrx.length][matrx[0].length]
        for (int row=0; row<matrices.length; ++row) {
            for (int col=0; col<matrices[row].length; ++col) {
                matrices[row][col] = matrx[row][col]
            }
        }
    }

    Grid21(Matrix matrix, int rowSize, int colSize) {
        if (matrix.rows % rowSize != 0) {
            throw new IllegalArgumentException()
        }
        if (matrix.cols % colSize != 0) {
            throw new IllegalArgumentException()
        }
        matrices = new Matrix[matrix.rows / rowSize][matrix.cols / colSize]
        //println "Creating ${matrices.length},${matrices[0].length}"
        for (int i=0; i<this.rows; ++i) {
            for (int j=0; j<this.cols; ++j) {
                def m = new Matrix(rowSize, colSize)
                for (int x=0; x<rowSize; ++x) {
                    for (int y=0; y<colSize; ++y) {
                        m[x][y] = matrix[i*rowSize+x][j*colSize+y]
                    }
                }
                matrices[i][j] = m
            }
        }
    }

    int getRows() {
        matrices.length
    }

    int getCols() {
        matrices[0].length
    }

    Matrix[] getAt(int row) {
        matrices[row]
    }

    Matrix toMatrix() {
        Matrix result = new Matrix(this.rows * this[0][0].rows, this.cols * this[0][0].cols)
        for (int i=0; i<this.rows; ++i) {
            for (int j=0; j<this.cols; ++j) {
                Matrix m = this[i][j]
                for (int x=0; x<m.rows; ++x) {
                    for (int y=0; y<m.cols; ++y) {
                        result[i*m.rows + x][j*m.cols + y] = m[x][y]
                    }
                }
            }
        }
        result
    }

    @Override
    String toString() {
        StringBuilder sb = new StringBuilder()
        for (int i=0; i<this.rows; ++i) {
            for (int j=0; j<this.cols; ++j) {
                sb.append(this[i][j])
                if (j<this.cols-1) {
                    sb.append(',')
                }
            }
            sb.append(System.getProperty('line.separator'))
        }
        sb.toString()
    }

    @Override
    boolean equals(Object other) {
        if (other == null) return false
        if (this.is(other)) return true
        if (!(other instanceof Grid21)) return false
        //if (!other.canEqual(this)) return false
        if (this.rows != other.rows) return false
        if (this.cols != other.cols) return  false
        for (int i=0; i<this.rows; ++i) {
            for (int j=0; j<this.cols; ++j) {
                if (this[i][j] != other[i][j]) return false
            }
        }
        return true
    }

    @Override
    int hashCode() {
        int result = 31
        for (int i=0; i<this.rows; ++i) {
            for (int j=0; j<this.cols; ++j) {
                result *= this[i][j].hashCode()
            }
        }
        result
    }
}

assert new Grid21(new Matrix([[1,2,3,4],[5,6,7,8],[9,10,11,12],[13,14,15,16]] as int[][]),2,2).toMatrix() == new Matrix([[1,2,3,4],[5,6,7,8],[9,10,11,12],[13,14,15,16]] as int[][])

static Matrix toMatrix(String input) {
    String[] rows = input.split('/')*.trim()
    Matrix matrix = new Matrix(rows.length, rows[0].length())
    for (int i=0; i<rows.length; ++i) {
        for (int j=0; j<rows[i].length(); ++j) {
            if (rows[i][j] == '#') {
                matrix[i][j] = 1
            }
            else {
                matrix[i][j] = 0
            }
        }
    }
    matrix
}

assert toMatrix(' .#. / ..# / .##') == new Matrix([[0,1,0],[0,0,1],[0,1,1]] as int[][])

static Map<Matrix, Matrix> parseInput(List<String> input) {
    Map<Matrix, Matrix> result = new HashMap<>()
    input.each { line ->
        String[] a = line.split('=>')
        Matrix f = toMatrix(a[0])
        Matrix t = f.flip()
        Matrix r = toMatrix(a[1])
        result.put(f, r)
        result.put(f.rotate90(), r)
        result.put(f.rotate180(), r)
        result.put(f.rotate270(), r)
        result.put(t, r)
        result.put(t.rotate90(), r)
        result.put(t.rotate180(), r)
        result.put(t.rotate270(), r)
    }
    result
}

static Matrix enchance(Matrix input, Map<Matrix,Matrix> enhancementRules) {
    int size = (input.rows % 2) == 0 ? 2 : 3

    Grid21 grid = new Grid21(input, size, size)
    for (int i=0; i<grid.rows; ++i) {
        for (int j=0; j<grid.cols; ++j) {
            Matrix oldM = grid[i][j]
            Matrix newM = enhancementRules.get(grid[i][j])
            //println "Mapping:\n${oldM}to\n${newM}"
            grid[i][j] = newM
        }
    }
    grid.toMatrix()
}

static def testEnchance() {
    Map<Matrix,Matrix> enhancementRules = parseInput(['../.# => ##./#../...','.#./..#/### => #..#/..../..../#..#'])
    Matrix m1 = new Matrix([[0,1,0],[0,0,1],[1,1,1]] as int[][])
    Matrix m2 = enchance(m1, enhancementRules)
    assert m2 == new Matrix([[1,0,0,1],[0,0,0.0],[0,0,0.0],[1,0,0,1]] as int[][])
    Matrix m3 = enchance(m2, enhancementRules)
    assert m3 == new Matrix([[1,1,0,1,1,0],[1,0,0,1,0,0],[0,0,0.0,0,0],[1,1,0,1,1,0],[1,0,0,1,0,0],[0,0,0.0,0,0]] as int[][])
}

testEnchance()

static def countPixels(Map<Matrix, Matrix> enhancementRules, int iterations) {
    Matrix m = new Matrix([[0,1,0],[0,0,1],[1,1,1]] as int[][])
    for (int i=0; i<iterations; ++i) {
        m = enchance(m, enhancementRules)
    }
    //println m
    int sum = 0
    for (int i=0; i<m.rows; ++i) {
        for (int j=0; j<m.cols; ++j) {
            sum += m[i][j]
        }
    }
    println sum
}

Map<Matrix, Matrix> enhancementRules = parseInput(new File("../resources/dec21.txt").readLines())
countPixels(enhancementRules, 5)
countPixels(enhancementRules, 18)