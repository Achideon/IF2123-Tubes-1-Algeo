package algeo.Matrix;

import algeo.Matrix.Matrix;
import algeo.Matrix.RowOperation;


public class LinearSystemSolver {

    public static Matrix gaussElimination(Matrix matrix) {
        int rowEff = matrix.getRowEff();
        int colEff = matrix.getColEff();
        Matrix result = matrix.copyMatrix();

        int leadingOneRowIdx = 0;
        for(int colIdx = 0; colIdx < colEff - 1; colIdx++){
            Matrix reduced = RowOperation.columnReduce(result, colIdx, leadingOneRowIdx).getKey();
            if(reduced != null){
                result = reduced;
                leadingOneRowIdx++;
            }
        }
        return result;
    }

    public static Matrix gaussJordanElimination(Matrix matrix){
        int rowEff = matrix.getRowEff();
        int colEff = matrix.getColEff();
        Matrix result = gaussElimination(matrix);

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

}