package algeo.Matrix;

import algeo.Matrix.Matrix;
import javafx.util.Pair;

public class RowOperation {

    public static Matrix scaleRow(Matrix matrix, int rowIdx, double scale){
        if(scale == 0){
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
            if(elmt != 0){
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