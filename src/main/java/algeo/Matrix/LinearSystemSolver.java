package algeo.Matrix;

import algeo.Matrix.Matrix;
import algeo.Matrix.RowOperation;

public class LinearSystemSolver {

    /*  @brief Melakukan operasi eliminasi gauss pada matrix
     * 
     *  Berusaha melakukan columnReduce() pada setiap kolom, mungkin saja terdapat kolom yang gagal tereduksi.
     *  Dipastikan akan terbentuk matriks eselon baris pada matriks hasil, jika yang dikembalikan fungsi bukan null.
     *
     *  @param matrix: matriks yang akan dioperasikan
     *  @return matriks baru yang telah menjadi matriks eselon baris
     */
    public static Matrix gaussElimination(Matrix matrix) {
        int rowEff = matrix.getRowEff();
        int colEff = matrix.getColEff();
        Matrix result = matrix.copyMatrix();

        int leadingOneRowIdx = 0;
        for(int colIdx = 0; colIdx < colEff - 1; colIdx++){
            Matrix reduced = RowOperation.columnReduce(result, colIdx, leadingOneRowIdx).getKey(); /* Cukup ambil elemen pertama (matrix) dari return value columnReduce */
            if(reduced != null){ /* Jika berhasil, artinya kita ingin mencari leading one pada baris berikutnya pada kolom berikutnya */
                result = reduced;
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
    public static Matrix gaussJordanElimination(Matrix matrix){
        int rowEff = matrix.getRowEff();
        int colEff = matrix.getColEff();
        Matrix result = gaussElimination(matrix); /* Tahap 1: eliminasi gauss */

        /* Tahap 2: reduksi kolom secar "mundur", sehingga semua elemen diatas leading one suatu baris akan bernilai nol */
        for(int rowIdx = rowEff - 1; rowIdx >= 1; rowIdx--){
            int colIdx = 0;
            while(colIdx < colEff - 1 && result.getElmt(rowIdx, colIdx) == 0) colIdx++;

            if(colIdx < colEff - 1 && result.getElmt(rowIdx, colIdx) == 1){
                for(int i = rowIdx - 1; i >= 0; i--){
                    result = RowOperation.sumScaledRow(result, i, rowIdx, -result.getElmt(i, colIdx));
                }
            }
        }

        return result;
    }

     /*  @brief Melakukan operasi cramer pada matrix
     * 
     *  Memisahkan matriks koefisien dan konstanta, lalu menghitung determinan utama dari matriks.
     *  Jika determinan dari koefisien bernilai nol, akan mengembalikan matriks kosong.
     *  Jika determinan dari koefisien tidak nol, maka tiap variabel akan diperoleh dengan mengganti kolom dari matriks koefisien
     *  dengan vektor konstanta, lalu determinannya dihitung.
     *
     *  @param matrix: matriks augmented dari SPL
     *  @return matriks kolom yang berisi solusi SPL, atau matriks kosong jika determinan koefisien dari matriks bernilai nol.
     */
    public static Matrix cramerRule(Matrix matrix) {
        int rowEff = matrix.getRowEff();
        int colEff = matrix.getColEff();

        /* Tahap 1: memisahkan matriks koefisien dan matriks konstanta */
        Matrix coeffMatrix = new Matrix(rowEff, rowEff);
        Matrix constMatrix = new Matrix(rowEff, 1);

        for(int i = 0; i < rowEff; i++) {
            for(int j = 0; j < colEff - 1; j++) {
                coeffMatrix.setElmt(i, j, matrix.getElmt(i, j));
            }
            constMatrix.setElmt(i, 0, matrix.getElmt(i, colEff - 1));
        }

        /* Tahap 2: menghitung determinan utama dari matriks koefisien */
        Determinant det = new Determinant();
        double detCoeff = det.cofExpansionMethod(coeffMatrix);

        if(detCoeff == 0) return new Matrix(0, 0); /* Jika determinan utamanya bernilai nol, maka akan mengembalikan matriks kosong */

        /* Tahap 3: menghitung nilai dari setiap variabel dengan mengganti kolom pada matriks koefisien dengan vektor konstanta */
        Matrix result = new Matrix(rowEff, 1);
        for(int i = 0; i < rowEff; i++) {
            Matrix tempMatrix = coeffMatrix.copyMatrix();
            tempMatrix.setCol(i, constMatrix.getCol(0));
            double detTemp = det.cofExpansionMethod(tempMatrix);
            result.setElmt(i, 0, detTemp / detCoeff);
        }

        return result;
    }

}