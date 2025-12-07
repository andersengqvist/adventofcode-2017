package advent

class Matrix {
    private final int[][] mtrx

    /**
     * Creates a new advent.Matrix zero filled.
     *
     * @param cols
     * @param rows
     */
    Matrix(int rows, int cols) {
        this.mtrx = new int[rows][cols]
    }

    /**
     * Creates a new advent.Matrix which is a copy of the two-d array given as argument.
     * @param matrix
     */
    Matrix(int[][] matrix) {
        this.mtrx = new int[matrix.length][matrix[0].length]
        for (int row=0; row<matrix.length; ++row) {
            for (int col=0; col<matrix[row].length; ++col) {
                mtrx[row][col] = matrix[row][col]
            }
        }
    }

    int getRows() {
        mtrx.length
    }

    int getCols() {
        mtrx[0].length
    }

    int[] getAt(int row) {
        mtrx[row]
    }

    Matrix multiply(Matrix other) {
        if (this.cols != other.rows) {
            throw new IllegalArgumentException("advent.Matrix multiplication of M[${this.rows}][${this.cols}] X M[${other.rows}][${other.cols}] not allowed")
        }
        Matrix result = new Matrix(this.rows, other.cols)
        for (int i=0; i<result.rows; ++i) {
            for (int j=0; j<result.cols; ++j) {
                int sum = 0
                for (int k=0; k<this.cols; ++k) {
                    // C(i,j)=pk=1A(i,k)B(k,j)
                    sum += this[i][k] * other[k][j]
                }
                result[i][j] = sum
            }
        }
        result
    }

    /**
     * Rotates the matrix by 90 degrees clockwise.
     * @return a new advent.Matrix rotated 90 degrees
     */
    Matrix rotate90() {
        Matrix result = new Matrix(this.cols, this.rows)
        for (int i=0; i<result.rows; ++i) {
            for (int j=0; j<result.cols; ++j) {
                result[i][j] = this[this.rows - j - 1][i]
            }
        }
        result
    }

    Matrix rotate180() {
        Matrix result = new Matrix(this.rows, this.cols)
        for (int i=0; i<result.rows; ++i) {
            for (int j=0; j<result.cols; ++j) {
                result[i][j] = this[this.rows - i - 1][this.cols - j - 1]
            }
        }
        result
    }

    Matrix rotate270() {
        Matrix result = new Matrix(this.cols, this.rows)
        for (int i=0; i<result.rows; ++i) {
            for (int j=0; j<result.cols; ++j) {
                result[i][j] = this[j][this.cols - i - 1]
            }
        }
        result
    }

    /**
     * Flips the matrix to create a mirror image.
     * @return a mirror image of this matrix
     */
    Matrix flip() {
        Matrix result = new Matrix(this.rows, this.cols)
        for (int i=0; i<result.rows; ++i) {
            for (int j=0; j<result.cols; ++j) {
                result[i][j] = this[i][this.cols - j - 1]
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
        if (!(other instanceof Matrix)) return false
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
                result *= this[i][j]
            }
        }
        result
    }
}
