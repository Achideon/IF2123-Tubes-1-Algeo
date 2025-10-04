package algeo.Matrix;

public class Inverse {
    public static Matrix adjoinMethod(Matrix M){
        int row = M.getRowEff();
        Matrix cofactor = new Matrix(row, row);
        
        // error handling
        if(!M.isSquareMatrix()) throw new IllegalArgumentException("Matriks bukan persegi!");
        if(Determinant.cofExpansionMethod(M) == 0){
            System.out.println("Matriks tidak memiliki invers");
            return null;  
        } 

        // calculation
        for(int i = 0; i < row; i++){
            for(int j = 0; j < row; j++){
                int sign = 1;
                if((i + j) % 2 == 1) sign = -1;

                double value = sign * Determinant.cofExpansionMethod(M.minor(i,j));
                cofactor.setElmt(i, j, value);
            }
        } return cofactor.transposeMatrix().scalarMultiplyMatrix(1 / Determinant.cofExpansionMethod(M));
    }

    public static Matrix augmentMethod(Matrix M){
        int row = M.getRowEff();
        Matrix identity = new Matrix(row, row);
        
        // error handling
        if(!M.isSquareMatrix()) throw new IllegalArgumentException("Matriks bukan persegi!");
        if(Determinant.cofExpansionMethod(M) == 0){
            System.out.println("Matriks tidak memiliki invers");
            return null;  
        } 

        for(int i = 0; i < row; i++){
            for(int j = 0; j < row; j++){
                if(i != j) identity.setElmt(i,j,0);
                else identity.setElmt(i,j,1);
            }
        }
        
        Matrix augmentedInverse = LinearSystemSolver.gaussJordanElimination(M.augment(identity));
        Matrix result = new Matrix(row, row);
        for(int i = 0; i < row; i++){
            for(int j = 0; j < row; j++){
                result.setElmt(i, j, augmentedInverse.getElmt(i, j + row));
            }
        } return result;
    }
}
