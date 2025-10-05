package algeo.Matrix;

import algeo.Matrix.Matrix;
import javafx.util.Pair;

public class RowOperation {

    /*  @brief Melakukan operasi baris elementer yaitu mengalikan suatu baris dengan skalar
     *
     *  scaleRow(matrix, rowIdx, scale) mengembalikan salinan matrix yang baris ke-rowIdx telah
     *  dikalikan dengan skalar `scale`. Prekondisi 0 <= rowIdx < rowEff dan scale != 0.
     *
     *  @param matrix: matrix yang akan dioperasikan
     *  @param rowIdx: indeks baris yang akan dioperasikan, baris paling atas artinya rowIdx == 0
     *  @param scale: skalar yang akan digunakan
     *  @return matrix baru dengan baris yang telah dioperasikan
     */
    public static Matrix scaleRow(Matrix matrix, int rowIdx, double scale){
        if(Matrix.isElmtEqual(scale, 0)){ /* scale == 0 */
             throw new IllegalArgumentException(String.format(
                "scaleRow: skalar tidak boleh bernilai 0"
            ));
        }
        int rowEff = matrix.getRowEff();
        if(rowIdx < 0 || rowIdx >= rowEff){
            throw new IllegalArgumentException(String.format(
                "scaleRow: Indeks matriks di luar batas 0 <= rowIdx < %d (rowIdx = %d)", rowEff, rowIdx
            ));
        }

        Matrix result = matrix.copyMatrix();
        int colEff = matrix.getColEff();
        for(int colIdx = 0; colIdx < colEff; colIdx++){
            result.setElmt(rowIdx, colIdx, matrix.getElmt(rowIdx, colIdx) * scale);
        }

        return result;
    }

    /*  @brief Melakukan operasi baris elementer yaitu menukar posisi baris
     *
     *  swapRow(matrix, rowIdx1, rowIdx2) akan Menukar posisi baris ke-rowIdx1 dan baris ke-rowIdx2 pada matrix.
     *  Prekondisi 0 <= rowIdx1 < rowEff dan 0 <= rowIdx2 < rowEff.
     * 
     *  @param matrix: matrix yang akan dioperasikan
     *  @param rowIdx1: posisi baris yang akan ditukar
     *  @param rowIdx2: posisi baris yang akan ditukar
     *  @return matriks baru dengan baris yang telah dioperasikan
     */ 
    public static Matrix swapRow(Matrix matrix, int rowIdx1, int rowIdx2){
        int rowEff = matrix.getRowEff();
        if(rowIdx1 < 0 || rowIdx1 >= rowEff){
            throw new IllegalArgumentException(String.format(
                "swapRow: Indeks matriks di luar batas 0 <= rowIdx1 < %d (rowIdx1 = %d)", rowEff, rowIdx1
            ));
        }
        if(rowIdx2 < 0 || rowIdx2 >= rowEff){
            throw new IllegalArgumentException(String.format(
                "swapRow: Indeks matriks di luar batas 0 <= rowIdx2 < %d (rowIdx2 = %d)", rowEff, rowIdx2
            ));
        }
        
        Matrix result = matrix.copyMatrix();
        int colEff = matrix.getColEff();
        for(int colIdx = 0; colIdx < colEff; colIdx++){
            double temp = result.getElmt(rowIdx1, colIdx);
            result.setElmt(rowIdx1, colIdx, result.getElmt(rowIdx2, colIdx));
            result.setElmt(rowIdx2, colIdx, temp);
        }

        return result;
    }

    /*  @brief Melakukan operasi baris elementer yaitu menambahkan kombinasi perkalian skalar baris pada suatu baris lainnya
     *
     *  sumScaledRow(matrix, rowIdx1, rowIdx2, scale) akan mengubah baris ke-rowIdx1 menjadi (baris ke-rowIdx1 + baris ke-rowIdx2 * scale)
     *  relatif terhadap index kolom setiap elemen di kedua baris tersebut. Prekondisi: 0 <= rowIdx1 < rowEff, 0 <= rowIdx2 < rowEff.
     * 
     *  @param matrix: matrix yang akan dioperasikan
     *  @param rowIdx1: posisi baris yang akan dioperasikan
     *  @param rowIdx2: posisi baris yang akan dioperasikan
     *  @param scale: skalar yang akan digunakan, boleh bernilai 0
     *  @return matriks baru dengan baris yang telah dioperasikan
     */
    public static Matrix sumScaledRow(Matrix matrix, int rowIdx1, int rowIdx2, double scale){
        int rowEff = matrix.getRowEff();
        if(rowIdx1 < 0 || rowIdx1 >= rowEff){
            throw new IllegalArgumentException(String.format(
                "swapRow: Indeks matriks di luar batas 0 <= rowIdx1 < %d (rowIdx1 = %d)", rowEff, rowIdx1
            ));
        }
        if(rowIdx2 < 0 || rowIdx2 >= rowEff){
            throw new IllegalArgumentException(String.format(
                "swapRow: Indeks matriks di luar batas 0 <= rowIdx2 < %d (rowIdx2 = %d)", rowEff, rowIdx2
            ));
        }
        
        Matrix result = matrix.copyMatrix();
        int colEff = matrix.getColEff();
        for(int colIdx = 0; colIdx < colEff; colIdx++){
            double a = result.getElmt(rowIdx1, colIdx);
            double b = result.getElmt(rowIdx2, colIdx);
            result.setElmt(rowIdx1, colIdx, a + b * scale);
        }

        return result;
    }

    /*  @brief melakukan operasi baris elementer pada kolom, sehingga dihasilkan leading one yang elemen-elemen dibawahnya bernilai 0
     *
     *  columnReduce(matrix, colIdx, leadingOneRowIdx) akan berusaha "mereduce" kolom ke-colIdx sehingga dihasilkan leading one.
     *  Langkah-langkah yang dilakukan:
     *      1.) Pada kolom tersebut, lakukan iterasi "turun ke bawah" mulai dari baris ke-leadingOneRowIdx
     *      2.) "iterasi turun" dilakukan untuk mencari elemen non-zero pertama (karena hanya itu yang bisa jadi leading one)
     *      3.) Jika ditemukan elemen non-zero, lakukan scaleRow() agar menjadi leading one
     *      4.) Kemudian, jika baris tempat elemen non-zero tersebut bukan di leadingOneRowIdx, lakukan swapRow() sehingga leading one berada di baris yang benar
     *      5.) Kemudian, semua baris "di bawah" leading one akan dijadikan 0 dengan melakukan sumScaledRow()
     *      6.) Jika hingga akhir kolom tidak ditemukan elemen non-zero, maka fungsi gagal membuat leading one sehingga akan return null
     * 
     *  Jika berhasil, matrix yang dihasilkan akan memiliki leading one pada posisi tersebut (matrix[leadingOneRowIdx][colIdx] == 1).
     *  Akan dikembalikan juga jumlah swapRow() yang terjadi dan total perkalian skalar yang dipakai pada scaleRow() dalam bentuk Pair<Integer, Double>.
     *  Jika gagal akan menghasilkan null.
     *  Prekondisi: 0 <= colIdx < colEff, 0 <= leadingOneRowIdx < rowEff.
     *
     *  Contoh:
     *  1.) matrix = [
     *                  [0, 1, 5],
     *                  [3, -6, 9],
     *                  [2, 6, 1]
     *               ]
     * 
     *      columnReduce(matrix, 0, 0) = <[
     *                  [1, -2, 3],
     *                  [0, 1, 5],
     *                  [0, 10, -5]
     *               ], <1, 1/3>>
     * 
     *  2.) matrix = [
     *                  [0, 3, 5],
     *                  [3, 1, 9],
     *                  [2, 0, 1]
     *               ]
     * 
     *      columnReduce(matrix, 1, 2) = null
     * 
     *
     *  @param matrix: matrix yang akan dioperasikan
     *  @param colIdx: kolom yang ingin dioperasikan
     *  @param leadingOneRowIdx: lokasi baris yang ingin ditempati oleh leading one jika operasi berhasil
     *  @return Jika berhasil akan memberi (matrix hasil, (jumlah row swap, total product perkalian skalar)), jika gagal mengembalikan null
     */
    public static Pair<Matrix, Pair<Integer, Double>> columnReduce(Matrix matrix, int colIdx, int leadingOneRowIdx){
        int rowEff = matrix.getRowEff();
        int colEff = matrix.getColEff();

        if(colIdx < 0 || colIdx >= colEff){
            throw new IllegalArgumentException(String.format(
                "columnReduce: Indeks matriks di luar batas 0 <= colIdx < %d (colIdx = %d)", colEff, colIdx
            ));
        }

        if(leadingOneRowIdx < 0 || leadingOneRowIdx >= rowEff){
            throw new IllegalArgumentException(String.format(
                "columnReduce: Indeks matriks di luar batas 0 <= leadingOneRowIdx < %d (leadingOneRowIdx = %d)", rowEff, leadingOneRowIdx
            ));
        }

        Matrix result = matrix.copyMatrix();

        boolean foundNonZero = false;
        int rowsSwapped = 0;
        double scaleRowsProduct = 1;
        for(int rowIdx = leadingOneRowIdx; rowIdx < rowEff; rowIdx++){
            double elmt = result.getElmt(rowIdx, colIdx);
            if(!Matrix.isElmtEqual(elmt, 0)){ /* elmt != 0 */
                foundNonZero = true;

                double scale = (1 / matrix.getElmt(rowIdx, colIdx));
                scaleRowsProduct *= scale;
                result = scaleRow(result, rowIdx, scale);
                if(rowIdx != leadingOneRowIdx){
                    result = swapRow(result, leadingOneRowIdx, rowIdx);
                    rowsSwapped++;
                }
                break;
            }
        }

        if(!foundNonZero) return null;

        for(int rowIdx = leadingOneRowIdx + 1; rowIdx < rowEff; rowIdx++){
            double elmt = result.getElmt(rowIdx, colIdx);
            result = sumScaledRow(result, rowIdx, leadingOneRowIdx, -elmt);
        }

        return new Pair<Matrix, Pair<Integer, Double>>(result, new Pair<Integer, Double>(rowsSwapped, scaleRowsProduct));
    }
}