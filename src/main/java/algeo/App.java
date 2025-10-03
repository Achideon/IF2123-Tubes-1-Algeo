package algeo;

import java.util.Scanner;

import algeo.Matrix.LinearSystemSolver;
import algeo.Matrix.Matrix;
import algeo.Matrix.MatrixUtils;

public class App {
    public static void main(String[] args) {
        Scanner stdin = new Scanner(System.in);
        Matrix A = MatrixUtils.readMatrix(stdin);
        Matrix gaussJordanResult = LinearSystemSolver.gaussJordanElimination(A);
        Matrix cramerResult = LinearSystemSolver.cramerRule(A);
        MatrixUtils.printMatrix(gaussJordanResult);
        MatrixUtils.printMatrix(cramerResult);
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
