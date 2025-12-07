import advent.Matrix

Matrix m1 = new Matrix(2,2)
assert m1[0][0] == 0
assert m1[0][1] == 0
assert m1[1][0] == 0
assert m1[1][1] == 0

Matrix m2 = new Matrix([[1, 2], [3, 4]] as int[][])
assert m2[0][0] == 1
assert m2[0][1] == 2
assert m2[1][0] == 3
assert m2[1][1] == 4

assert new Matrix([[1,3,5,7],[2,4,6,8]] as int[][]) * new Matrix([[1,8,9],[2,7,10],[3,6,11],[4,5,12]] as int[][]) == new Matrix([[50,94,178],[60,120,220]] as int[][])

assert new Matrix([[1,2,3,4],[5,6,7,8]] as int[][]).rotate90() == new Matrix([[5,1],[6,2],[7,3],[8,4]] as int[][])
assert new Matrix([[1,2,3,4],[5,6,7,8]] as int[][]).rotate180() == new Matrix([[8,7,6,5],[4,3,2,1]] as int[][])
assert new Matrix([[1,2,3,4],[5,6,7,8]] as int[][]).rotate270() == new Matrix([[4,8],[3,7],[2,6],[1,5]] as int[][])

assert new Matrix([[1,2,3,4],[5,6,7,8]] as int[][]).flip() == new Matrix([[4,3,2,1],[8,7,6,5]] as int[][])
