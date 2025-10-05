package algeo.Matrix;

import algeo.Matrix.Matrix;
import algeo.Matrix.MatrixUtils;

public class Inverse {

    public static Matrix adjoinMethod(Matrix M){
        // Error handling
        if(!M.isSquareMatrix()) throw new IllegalArgumentException("Inverse.adjoinMethod: Matriks bukan matriks persegi!");
        
        // No inverse exist
        double det = Determinant.rowReductionMethod(M);
        if(Matrix.isElmtEqual(det, 0)){ /* det == 0*/
            return null;  
        } 

        // Calculation
        int row = M.getRowEff();
        Matrix cofactor = new Matrix(row, row);

        for(int i = 0; i < row; i++){
            for(int j = 0; j < row; j++){
                double sign = 1;
                if((i + j) % 2 == 1) sign = -1;

                double value = sign * Determinant.rowReductionMethod(M.minor(i, j));
                cofactor.setElmt(i, j, value);
            }
        } 
        return cofactor.transposeMatrix().scalarMultiplyMatrix(1 / det);
    }

    public static Matrix augmentMethod(Matrix M){
        // Error handling
        if(!M.isSquareMatrix()) throw new IllegalArgumentException("Inverse.adjoinMethod: Matriks bukan matriks persegi!");

        // Calculation
        int row = M.getRowEff();
        Matrix identity = new Matrix(row, row);

        for(int i = 0; i < row; i++){
            identity.setElmt(i, i, 1.0);
        }
        
        Matrix augmentedInverse = LinearSystemSolver.gaussJordanElimination(M.augment(identity)); /* Main calculation */

        Matrix result = new Matrix(row, row);
        Matrix checkIdentity = new Matrix(row, row);
        for(int i = 0; i < row; i++){
            for(int j = 0; j < row; j++){
                checkIdentity.setElmt(i, j, augmentedInverse.getElmt(i, j));
                result.setElmt(i, j, augmentedInverse.getElmt(i, j + row));
            }
        } 

        /* If the "left-half" of augmented result is not an identity matrix, then no inverse exist */
        if(!checkIdentity.isIdentityMatrix()){
            return null;
        }
        return result;
    }
}
