package algeo;

import java.util.Scanner;

import algeo.Matrix.Matrix;
import algeo.Matrix.MatrixUtils;

import algeo.Matrix.LinearSystem;
import algeo.Matrix.LinearSystemSolver.SolverMethod;
import algeo.Matrix.Inverse.InvSolveMethod;
import algeo.Matrix.Determinant.DetSolveMethod;

public class App {
    public static void main(String[] args) {
        Scanner stdin = new Scanner(System.in);
        Matrix A = MatrixUtils.readMatrix(stdin);

        stdin.nextLine();
        System.out.println("Masukkan simbol variabel (dipisahkan spasi): ");

        String[] symbols = stdin.nextLine().split("\\s+");
        String[] result = LinearSystem.solve(A, symbols, SolverMethod.CRAMER_RULE, InvSolveMethod.AUGMENT_METHOD, DetSolveMethod.COFACTOR_EXPANSION);
        
        if(result == null){
            System.out.println("Sistem persamaan linear tidak konsisten (tidak ada solusi)");
        }
        else{
            for(int i = 0; i < result.length - 1; i++){
                System.out.println(result[i]);
            }
            if(result[result.length - 1] != null){
                System.out.println(result[result.length - 1]);
            }
        }
    }    
}

// ====== MAIN GUI EXAMPLE ======
// Be sure to uncoment the section below and follow the steps written in README

// import javafx.application.Application;
// import javafx.scene.Scene;
// import javafx.scene.control.Label;
// import javafx.stage.Stage;
// public class App extends Application {

//     @Override
//     public void start(Stage stage) {
//         ModuleContoh m = new ModuleContoh();

//         Label label = new Label("Hello JavaFX from Algeo 1!");
//         Scene scene = new Scene(label, 300, 200);

//         stage.setTitle("Matrix Calculator");
//         stage.setScene(scene);
//         stage.show();
//     }

//     public static void main(String[] args) {
//         launch(args);
//     }
// }
