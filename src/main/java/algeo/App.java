package algeo;

import java.util.Scanner;

import algeo.Matrix.LinearSystemSolver;
import algeo.Matrix.Matrix;
import algeo.Matrix.MatrixUtils;
import algeo.Matrix.Inverse;
import algeo.Matrix.Determinant;

public class App {
    public static void main(String[] args) {
        Scanner stdin = new Scanner(System.in);
        Matrix A = MatrixUtils.readMatrix(stdin);
        System.out.println(Determinant.cofExpansionMethod(A));
        System.out.println(Determinant.rowReductionMethod(A));
        MatrixUtils.printMatrix(Inverse.adjoinMethod(A));
        MatrixUtils.printMatrix(Inverse.augmentMethod(A));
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
