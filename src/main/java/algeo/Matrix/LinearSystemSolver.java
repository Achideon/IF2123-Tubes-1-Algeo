package algeo.Matrix;

import algeo.Matrix.Matrix;
import algeo.Matrix.RowOperation;


public class LinearSystemSolver {

    public static Matrix gaussElimination(Matrix matrix) {
        int rowEff = matrix.getRowEff();
        int colEff = matrix.getColEff();
        Matrix result = matrix.copyMatrix();
        for(int colIdx = 0; colIdx < colEff - 1; colIdx++){
            int leadingOneRowIdx = colIdx;
            boolean goForward = true;
            Matrix reduced = RowOperation.columnReduce(result, colIdx, leadingOneRowIdx, goForward);
            if(reduced != null){
                result = reduced;
            }
        }
        return result;
    }

}