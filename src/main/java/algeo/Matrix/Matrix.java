package algeo.Matrix;

import java.lang.Math;

public class Matrix {

    private int rowEff;
    private int colEff;
    private double[][] data;

    public Matrix (int mRows, int nCols) {
        this.rowEff = mRows;
        this.colEff = nCols;
        this.data = new double[mRows][nCols];
    }

    public Matrix (double[][] input) {
        this.rowEff = input.length;
        this.colEff = input[0].length;
        this.data = new double[rowEff][colEff];
        for (int i = 0; i < rowEff; i++) {
            for (int j = 0; j < colEff; j++) {
                this.data[i][j] = input[i][j];
            }
        }
    }

    public int getRowEff() {
        return rowEff;
    }

    public int getColEff() {
        return colEff;
    }

    public double getElmt(int rowIdx, int colIdx) {
        return data[rowIdx][colIdx];
    }

    public void setElmt(int rowIdx, int colIdx, double value) {
        data[rowIdx][colIdx] = value;
    }

    public static boolean isElmtEqual(double a, double b){
        return Math.abs(a - b) < 1e-15;  /* Adjust carefully, too big or too small and everything will be buggy, computer is so stupid */
    }

    public void setCol(int colIdx, Matrix col) {
        if(colIdx < 0 || colIdx >= colEff) {
            throw new IllegalArgumentException("Matrix.setCol: Indeks kolom di luar batas.");
        }
        if(col.getRowEff() != rowEff) {
            throw new IllegalArgumentException("Matrix.setCol: Panjang kolom harus sama dengan jumlah baris.");
        }
        for(int i = 0; i < rowEff; i++) {
            data[i][colIdx] = col.getElmt(i, 0);
        }
    }

    public Matrix getCol(int colIdx) {
        if(colIdx < 0 || colIdx >= colEff) {
            throw new IllegalArgumentException("Matrix.getCol: Indeks kolom di luar batas.");
        }

        Matrix col = new Matrix(rowEff, 1);
        for(int i = 0; i < rowEff; i++) {
            col.setElmt(i, 0, data[i][colIdx]);
        }
        return col;
    }

    
    public double[][] getData() {
        double[][] copy = new double[rowEff][colEff];
        for (int i = 0; i < rowEff; i++) {
            for (int j = 0; j < colEff; j++) {
                copy[i][j] = data[i][j];
            }
        }
        return copy;
    }

    public Matrix copyMatrix() {
        return new Matrix(this.getData());
    }

    public Matrix transposeMatrix() {
        Matrix transpose = new Matrix(colEff, rowEff);
        for (int i = 0; i < rowEff; i++) {
            for (int j = 0; j < colEff; j++) {
                transpose.setElmt(j, i, data[i][j]);
            }
        }
        return transpose;
    }

    public Matrix addMatrix(Matrix M1, Matrix M2) {
        if (M1.getRowEff() != M2.getRowEff() || M1.getColEff() != M2.getColEff()) {
            throw new IllegalArgumentException("Matrix.addMatrix: Matriks harus memiliki ukuran yang sama.");
        }
        Matrix result = new Matrix(M1.getRowEff(), M1.getColEff());
        for (int i = 0; i < M1.getRowEff(); i++) {
            for (int j = 0; j < M1.getColEff(); j++) {
                result.setElmt(i, j, M1.getElmt(i, j) + M2.getElmt(i, j));
            }
        }
        return result;
    }

    public Matrix subMatrix(Matrix M1, Matrix M2) {
        if (M1.getRowEff() != M2.getRowEff() || M1.getColEff() != M2.getColEff()) {
            throw new IllegalArgumentException("Matrix.subMatrix: Matriks harus memiliki ukuran yang sama.");
        }
        Matrix result = new Matrix(M1.getRowEff(), M1.getColEff());
        for (int i = 0; i < M1.getRowEff(); i++) {
            for (int j = 0; j < M1.getColEff(); j++) {
                result.setElmt(i, j, M1.getElmt(i, j) - M2.getElmt(i, j));
            }
        }
        return result;
    }

    public static Matrix multiplyMatrix(Matrix M1, Matrix M2) {
        if (M1.getColEff() != M2.getRowEff()) {
            throw new IllegalArgumentException("Matrix.multiplyMatrix: Kolom dari matriks pertama harus sama dengan jumlah baris matriks kedua.");
        }
        Matrix result = new Matrix(M1.getRowEff(), M2.getColEff());
        for (int i = 0; i < M1.getRowEff(); i++) {
            for (int j = 0; j < M2.getColEff(); j++) {
                double sum = 0;
                for (int k = 0; k < M1.getColEff(); k++) {
                    sum += M1.getElmt(i, k) * M2.getElmt(k, j);
                }
                result.setElmt(i, j, sum);
            }
        }
        return result;
    }

    public Matrix scalarMultiplyMatrix(double scalar) {
        Matrix result = new Matrix(rowEff, colEff);
        for (int i = 0; i < rowEff; i++) {
            for (int j = 0; j < colEff; j++) {
                result.setElmt(i, j, this.data[i][j] * scalar);
            }
        }
        return result;
    }

    public Matrix augment(Matrix other){
        if(this.getRowEff() != other.getRowEff()){
            throw new IllegalArgumentException("Matrix.augment: jumlah baris matriks harus sama");
        }

        int rowEff = this.getRowEff();
        int colEff1 = this.getColEff();
        int colEff2 = other.getColEff();

        Matrix result = new Matrix(rowEff, colEff1 + colEff2);
        for(int i = 0; i < rowEff; i++){
            for(int j = 0; j < colEff1; j++){
                result.setElmt(i, j, this.getElmt(i, j));
            }
        }

        for(int i = 0; i < rowEff; i++){
            for(int j = 0; j < colEff2; j++){
                result.setElmt(i, j + colEff1, other.getElmt(i, j));
            }
        }
        
        return result;
    }


    public boolean isMatrixEqual(Matrix M1, Matrix M2) {
        if (M1.getRowEff() != M2.getRowEff() || M1.getColEff() != M2.getColEff()) {
            return false;
        }
        for (int i = 0; i < M1.getRowEff(); i++) {
            for (int j = 0; j < M1.getColEff(); j++) {
                if (!isElmtEqual(M1.getElmt(i, j), M2.getElmt(i, j))) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean isSquareMatrix() {
        return rowEff == colEff;
    }
    public boolean isSymmetricMatrix() {
        if (!isSquareMatrix()) {
            return false;
        }
        for (int i = 0; i < rowEff; i++) {
            for (int j = 0; j < colEff; j++) {
                if (!isElmtEqual(data[i][j], data[j][i])) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean isIdentityMatrix() {
        if (!isSquareMatrix()) {
            return false;
        }
        for (int i = 0; i < rowEff; i++) {
            for (int j = 0; j < colEff; j++) {
                if (i == j && !isElmtEqual(data[i][j], 1)) {
                    return false;
                } else if (i != j && !isElmtEqual(data[i][j], 0)) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean isZeroMatrix() {
        for (int i = 0; i < rowEff; i++) {
            for (int j = 0; j < colEff; j++) {
                if (!isElmtEqual(data[i][j], 0)) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean isDiagonalMatrix() {
        if (!isSquareMatrix()) {
            return false;
        }
        for (int i = 0; i < rowEff; i++) {
            for (int j = 0; j < colEff; j++) {
                if (i != j && !isElmtEqual(data[i][j], 0)) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean isLowerTriangular(){
        if(!isSquareMatrix()) return false;
        for(int i = 0; i < rowEff; i++){
            for(int j = i + 1; j < colEff; j++){
                if(!isElmtEqual(data[i][j], 0)) return false;
            }
        }
        return true;
    }

    public boolean isUpperTriangular(){
        if(!isSquareMatrix()) return false;
        for(int i = 0; i < rowEff; i++){
            for(int j = 0; j < i; j++){
                if(!isElmtEqual(data[i][j], 0)) return false;
            }
        }
        return true;
    }

    public boolean isTriangular(){
        return isUpperTriangular() || isLowerTriangular();
    }

    public Matrix minor(int row, int col){
        Matrix result = new Matrix(rowEff - 1, colEff - 1);
        int curR = 0, curC;
        for(int i = 0; i < rowEff; i++){
            if(i != row){
                curC = 0;
                for(int j = 0; j < colEff; j++){
                    if(j != col){
                        result.setElmt(curR, curC, data[i][j]);
                        curC++;
                    }
                }
                curR++;
            }
        }
        return result;
    }
}
