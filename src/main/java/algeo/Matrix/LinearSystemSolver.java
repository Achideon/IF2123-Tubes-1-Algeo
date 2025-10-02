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
            Matrix reduced = RowOperation.columnReduce(result, colIdx, leadingOneRowIdx);
            if(reduced != null){
                result = reduced;
                leadingOneRowIdx++;
            }
        }
        return result;
    }

}