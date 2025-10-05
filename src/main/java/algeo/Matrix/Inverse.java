package algeo.Matrix;

import algeo.Matrix.Determinant.DetSolveMethod;

public class Inverse extends LinearSystemSolver {
    
    public enum InvSolveMethod {
        ADJOIN_METHOD,
        AUGMENT_METHOD
    }

    public static Matrix findInverse(Matrix M, InvSolveMethod invMethod, DetSolveMethod detMethod){
        if(!M.isSquareMatrix()){
            throw new IllegalArgumentException("Inverse.findInverse: Matriks bukan matriks persegi!");
        }

        switch(invMethod){
            case ADJOIN_METHOD:
                return adjoinMethod(M, detMethod);

            case AUGMENT_METHOD:
                return augmentMethod(M);

            default:
                throw new UnsupportedOperationException("Inverse.findInverse: metode tidak didukung");
        }
    }

    private static Matrix adjoinMethod(Matrix M, DetSolveMethod detMethod){   
        double det = Determinant.findDet(M, detMethod);

        // No inverse exist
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

                double value = sign * Determinant.findDet(M.minor(i, j), detMethod);;
                cofactor.setElmt(i, j, value);
            }
        } 
        return cofactor.transposeMatrix().scalarMultiplyMatrix(1 / det);
    }

    private static Matrix augmentMethod(Matrix M){
        // Calculation
        int row = M.getRowEff();
        Matrix identity = new Matrix(row, row);

        for(int i = 0; i < row; i++){
            identity.setElmt(i, i, 1.0);
        }
        
        Matrix augmentedInverse = gaussJordanElimination(M.augment(identity)); /* Main calculation */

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
