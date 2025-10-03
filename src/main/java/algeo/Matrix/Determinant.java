package algeo.Matrix;

import javafx.util.Pair;

public class Determinant{
    public double cofExpansionMethod(Matrix M){
        if(!M.isSquareMatrix()) return 0; // kalo gak square
        if(M.getColEff() == 1) return M.getElmt(0, 0); // basis
        else{
            int sign = 1;
            int result = 0;
            for(int j = 0; j < M.getColEff(); j++){
                Matrix Mcof = M.minor(0, j);
                result += sign * M.getElmt(0, j) * cofExpansionMethod(Mcof);
                sign *= -1;
            }
            return result;
        }
    }
    public double rowReductionMethod(Matrix M){
        if(!M.isSquareMatrix()) return 0; // kalo gak square
        int row = M.getRowEff();
        Matrix modifiable = M.copyMatrix();
        double result = 1;

        int leadingOneRowIdx = 0;
        for(int i = 0; i < row - 1; i++){
            Pair<Matrix, Pair<Integer, Double>> reduceResult = RowOperation.columnReduce(modifiable, i, leadingOneRowIdx); /* Cukup ambil elemen pertama (matrix) dari return value columnReduce */
            Matrix reduced = reduceResult.getKey();
            if(reduced != null){ /* Jika berhasil, artinya kita ingin mencari leading one pada baris berikutnya pada kolom berikutnya */
                modifiable = reduced;
                leadingOneRowIdx++;
                int sign = 1;
                if(reduceResult.getValue().getKey() % 2 == 1) sign = -1;
                result *= reduceResult.getValue().getValue() * sign;
            }
            else return 0;
            /* Jika gagal, leading one pada kolom berikutnya tetap akan dicari pada baris sekarang (leadingOneRowIdx tidak di-increment) */
        }
        return result;
    }
}