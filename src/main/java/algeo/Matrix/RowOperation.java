package algeo.Matrix;

import algeo.Matrix.Matrix;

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
                "scaleRow: Indeks matriks di luar batas 0 <= rowIdx <= %d (rowIdx = %d)", rowEff, rowIdx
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
                "swapRow: Indeks matriks di luar batas 0 <= rowIdx1 <= %d (rowIdx1 = %d)", rowEff, rowIdx1
            ));
        }
        if(rowIdx2 < 0 || rowIdx2 >= rowEff){
            throw new IllegalArgumentException(String.format(
                "swapRow: Indeks matriks di luar batas 0 <= rowIdx2 <= %d (rowIdx2 = %d)", rowEff, rowIdx2
            ));
        }
        
        Matrix result = matrix.copyMatrix();
        int colEff = matrix.getColEff();
        for(int colIdx = 0; colIdx < colEff; colIdx++){
            double temp = result.getElmt(rowIdx1, colIdx);
            result.setElmt(rowIdx1, colIdx, result.getElmt(rowIdx2, colIdx));
            result.setElmt(rowIdx1, colIdx, temp);
        }

        return result;
    }

    public static Matrix sumScaledRow(Matrix matrix, int rowIdx1, int rowIdx2, double scale){
        int rowEff = matrix.getRowEff();
        if(rowIdx1 < 0 || rowIdx1 >= rowEff){
            throw new IllegalArgumentException(String.format(
                "swapRow: Indeks matriks di luar batas 0 <= rowIdx1 <= %d (rowIdx1 = %d)", rowEff, rowIdx1
            ));
        }
        if(rowIdx2 < 0 || rowIdx2 >= rowEff){
            throw new IllegalArgumentException(String.format(
                "swapRow: Indeks matriks di luar batas 0 <= rowIdx2 <= %d (rowIdx2 = %d)", rowEff, rowIdx2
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

    public static Matrix columnReduce(Matrix matrix, int colIdx, int leadingOneRowIdx, boolean goForward){
        Matrix result = matrix.copyMatrix();
        int rowEff = matrix.getRowEff();
        int colEff = matrix.getColEff();
        
        boolean foundNonZero = false;
        for(int rowIdx = leadingOneRowIdx; rowIdx < rowEff; rowIdx++){
            double elmt = result.getElmt(rowIdx, colIdx);
            if(elmt != 0){
                foundNonZero = true;
                result = scaleRow(result, rowIdx, (1 / matrix.getElmt(rowIdx, colIdx)));
                if(rowIdx != leadingOneRowIdx){
                    result = swapRow(result, leadingOneRowIdx, rowIdx);
                }
                break;
            }
        }

        if(!foundNonZero) return null;

        if(goForward){
            for(int rowIdx = leadingOneRowIdx + 1; rowIdx < rowEff; rowIdx++){
                double elmt = result.getElmt(rowIdx, colIdx);
                result = sumScaledRow(result, rowIdx, leadingOneRowIdx, -elmt);
            }
        }
        else{
           for(int rowIdx = leadingOneRowIdx - 1; rowIdx >= 0; rowIdx--){
                double elmt = result.getElmt(rowIdx, colIdx);
                result = sumScaledRow(result, rowIdx, leadingOneRowIdx, -elmt);
            } 
        }

        return result;
    }
}