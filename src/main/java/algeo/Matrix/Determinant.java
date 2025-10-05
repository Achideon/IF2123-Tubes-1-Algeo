package algeo.Matrix;

import javafx.util.Pair;

public class Determinant {

    public enum DetSolveMethod {
        COFACTOR_EXPANSION,
        ROW_REDUCTION
    }

    public static double findDet(Matrix M, DetSolveMethod method){
        if(!M.isSquareMatrix()){
            throw new IllegalArgumentException("Determinant.findDet: Matriks bukan matriks persegi!");
        }

        switch(method){
            case COFACTOR_EXPANSION:
                return cofExpansionMethod(M);

            case ROW_REDUCTION:
                return rowReductionMethod(M);
                
            default:
                throw new UnsupportedOperationException("Determinant.findDet: metode tidak didukung");
        }
    }
 
    private static double cofExpansionMethod(Matrix M){
        if(M.getColEff() == 1){
            return M.getElmt(0, 0); // Basis
        }
        
        double sign = 1;
        double result = 0;
        for(int j = 0; j < M.getColEff(); j++){
            Matrix Mcof = M.minor(0, j);
            result += sign * M.getElmt(0, j) * cofExpansionMethod(Mcof);
            sign *= -1;
        }
        return result;
    }

    private static double rowReductionMethod(Matrix M){
        int row = M.getRowEff();

        /* Handle triangular form differently, for efficiency */
        if(M.isTriangular()){
            double result = 1;
            for(int i = 0; i < row; i++){
                result *= M.getElmt(i, i);
            }
            return result;
        }

        Matrix modifiable = M.copyMatrix();
        int totalRowSwap = 0;
        double scaleTotalProduct = 1;
        boolean diagonalContainsZero = false;

        for(int i = 0; i < row; i++){
            Pair<Matrix, Pair<Integer, Double>> reduceResult = RowOperation.columnReduce(modifiable, i, i); 
            if(reduceResult != null){ 
                modifiable = reduceResult.getKey(); /* Take the first element of return value, the matrix */
                
                Pair<Integer, Double> info = reduceResult.getValue(); /* Additional information about elementary row operation done */
                totalRowSwap += info.getKey();
                scaleTotalProduct *= info.getValue();
            }
            else{  /* If we fail to make a leading one at (i, i) then at least there will be a zero in the diagonal later */
                diagonalContainsZero = true;
            }
        }

        if(diagonalContainsZero) return 0;

        /* At this point, the main diagonal product must be equal to 1, so just return in terms of total scale and sign */
        double sign = 1.0;
        if(totalRowSwap % 2 == 1) sign = -1.0;
        return sign / scaleTotalProduct;
    }
}