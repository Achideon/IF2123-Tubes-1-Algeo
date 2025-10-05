package algeo.Matrix;

import javafx.util.Pair;
import java.util.HashMap;
import java.util.ArrayList;

import algeo.Matrix.Inverse.InvSolveMethod;
import algeo.Matrix.Determinant.DetSolveMethod;


public class LinearSystemSolver {

    public enum SolverMethod {
        GAUSS_ELIMINATION,
        GAUSS_JORDAN_ELIMINATION,
        CRAMER_RULE,
        INVERSE_METHOD
    }

    /*  @brief Melakukan operasi eliminasi gauss pada matrix
     * 
     *  Berusaha melakukan columnReduce() pada setiap kolom, mungkin saja terdapat kolom yang gagal tereduksi.
     *  Dipastikan akan terbentuk matriks eselon baris pada matriks hasil, jika yang dikembalikan fungsi bukan null.
     *
     *  @param matrix: matriks yang akan dioperasikan
     *  @return matriks baru yang telah menjadi matriks eselon baris
     */
    protected static Matrix gaussElimination(Matrix matrix) {
        int rowEff = matrix.getRowEff();
        int colEff = matrix.getColEff();
        Matrix result = matrix.copyMatrix();

        int leadingOneRowIdx = 0;
        for(int colIdx = 0; colIdx < colEff - 1 && leadingOneRowIdx < rowEff; colIdx++){
            Pair<Matrix, Pair<Integer, Double>> reduced = RowOperation.columnReduce(result, colIdx, leadingOneRowIdx);
            if(reduced != null){ /* Jika berhasil, artinya kita ingin mencari leading one pada baris berikutnya pada kolom berikutnya */
                result = reduced.getKey(); /* Cukup ambil elemen pertama (matrix) dari return value columnReduce */
                leadingOneRowIdx++;
            }
            /* Jika gagal, leading one pada kolom berikutnya tetap akan dicari pada baris sekarang (leadingOneRowIdx tidak di-increment) */
        }
        return result;
    }

    /*  @brief Melakukan operasi eliminasi gauss-jordan pada matrix
     * 
     *  Berusaha melakukan columnReduce() pada setiap kolom, mungkin saja terdapat kolom yang gagal tereduksi.
     *  Dipastikan akan terbentuk matriks eselon baris tereduksi pada matriks hasil, jika yang dikembalikan fungsi bukan null.
     *
     *  @param matrix: matriks yang akan dioperasikan
     *  @return matriks baru yang telah menjadi matriks eselon baris tereduksi
     */
    protected static Matrix gaussJordanElimination(Matrix matrix){
        int rowEff = matrix.getRowEff();
        int colEff = matrix.getColEff();
        Matrix result = gaussElimination(matrix); /* Tahap 1: eliminasi gauss */

        /* Tahap 2: reduksi kolom secara "mundur", sehingga semua elemen diatas leading one suatu baris akan bernilai nol */
        for(int rowIdx = rowEff - 1; rowIdx >= 1; rowIdx--){
            int colIdx = 0;
            while(colIdx < colEff - 1 && Matrix.isElmtEqual(result.getElmt(rowIdx, colIdx), 0)) colIdx++;

            if(colIdx < colEff - 1 && Matrix.isElmtEqual(result.getElmt(rowIdx, colIdx), 1)){
                for(int i = rowIdx - 1; i >= 0; i--){
                    result = RowOperation.sumScaledRow(result, i, rowIdx, -result.getElmt(i, colIdx));
                    
                }
            }
        }

        return result;
    }

     /*  @brief Melakukan operasi cramer pada matrix untuk menyelesaikan SPL Ax = b
      * 
      *  Determinan matriks A akan dihitung, kemudian matriks kolom b akan dimasukkan ke setiap kolom A, dan dihitung rasio determinannya.
      *  Determinan dari matriks akan dicari berdasarkan masukan dari parameter fungsi.
      *  Prekondisi: A dan b harus merupakan sistem SPL yang valid, dan A haruslah matriks persegi.
      *
      *  @param A: matriks yang merepresentasikan A pada sistem Ax = b
      *  @param b: matriks yang merepresentasikan b pada sistem Ax = b
      *  @param detMethod: metode yang digunakan untuk mencari determinan
      *  @return matriks kolom yang berisi solusi unik dari SPL, atau null jika tidak ada solusi unik.
      */
    protected static Matrix cramerRule(Matrix A, Matrix b, DetSolveMethod detMethod) {
        int rowEff = A.getRowEff();
        int colEffA = A.getColEff();
        int colEffb = b.getColEff();

        double detMain = Determinant.findDet(A, detMethod);
        if(Matrix.isElmtEqual(detMain, 0)){ /* Jika determinan utama bernilai nol, solusi tidak unik */
            return null;
        }

        Matrix result = new Matrix(rowEff, 1);
        for(int rowIdx = 0; rowIdx < rowEff; rowIdx++) {
            Matrix tempMatrix = A.copyMatrix();
            tempMatrix.setCol(rowIdx, b);

            double detTemp = Determinant.findDet(tempMatrix, detMethod);
            result.setElmt(rowIdx, 0, detTemp / detMain);
        }

        return result;
    }


    /*  @brief Melakukan metode inverse pada matrix untuk menyelesaikan SPL Ax = b
     * 
     *  Inverse matriks akan dicari, jika ada maka akan dikalikan pada sebelah kiri matriks b.
     *  Inverse dicari dengan metode yang dispesifikasi pemanggil, jika pencarian inverse membutuhkan pencarian determinan,
     *  maka metode yang digunakan akan dispesifikasi pemanggil (selain itu akan dihiraukan).
     *  Prekondisi: A dan b harus merupakan sistem SPL yang valid, dan A haruslah matriks persegi.
     *
     *  @param A: matriks yang merepresentasikan A pada sistem Ax = b
     *  @param b: matriks yang merepresentasikan b pada sistem Ax = b
     *  @param invMethod: metode yang digunakan untuk mencari inverse
     *  @param detMethod: metode yang digunakan untuk mencari determinan
     *  @return matriks kolom yang berisi solusi unik dari SPL, atau null jika tidak ada solusi unik.
     */
    protected static Matrix inverseMethod(Matrix A, Matrix b, InvSolveMethod invMethod, DetSolveMethod detMethod){
        Matrix invA = Inverse.findInverse(A, invMethod, detMethod);
        if(invA == null){ /* Inverse tidak eksis, solusi tidak unik */
            return null;
        }
        return Matrix.multiplyMatrix(invA, b);
    }

    
}