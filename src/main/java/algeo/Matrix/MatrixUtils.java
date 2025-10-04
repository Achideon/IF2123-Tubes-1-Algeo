package algeo.Matrix;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class MatrixUtils {

    public static Matrix readMatrix(Scanner input) {
        int mRows;
        while (true) {
            System.out.print("Baris: ");
            if (!input.hasNextInt()) {
                System.out.println("Input dari baris harus berupa bilangan bulat positif.");
                input.next();
                continue;
            }
            mRows = input.nextInt();
            if (mRows <= 0) {
                System.out.println("Jumlah dari baris harus > 0.");
                continue;
            }
            break;
        }

        int nCols;
        while (true) {
            System.out.print("Kolom: ");
            if (!input.hasNextInt()) {
                System.out.println("Input dari kolom harus berupa bilangan bulat positif.");
                input.next();
                continue;
            }
            nCols = input.nextInt();
            if (nCols <= 0) {
                System.out.println("Jumlah dari kolom harus > 0.");
                continue;
            }
            break;
        }

        Matrix M = new Matrix(mRows, nCols);
        System.out.println("Elemen matriks:");
        for (int i = 0; i < mRows; i++) {
            for (int j = 0; j < nCols; j++) {
                if (input.hasNextDouble()) {
                    M.setElmt(i, j, input.nextDouble());
                } else {
                    throw new InputMismatchException("Input yang dimasukkan bukan angka.");
                }
            }
        }
        return M;
    }

    public static Matrix readMatrixFromFile(String filename) throws IOException {
        List<double[]> rowsList = new ArrayList<>();

        try (Scanner input = new Scanner(new File(filename))) {
            while (input.hasNextLine()) {
                String line = input.nextLine().trim();
                if (!line.isEmpty()) {
                    String[] tokens = line.split("\\s+");
                    double[] row = new double[tokens.length];
                    for (int i = 0; i < tokens.length; i++) {
                        try {
                            row[i] = Double.parseDouble(tokens[i]);
                        } catch (NumberFormatException e) {
                            throw new IllegalArgumentException("Angka tidak valid di file: " + tokens[i]);
                        }
                    }
                    rowsList.add(row);
                }
            }
        }

        if (rowsList.isEmpty()) {
            throw new IllegalArgumentException("File kosong atau tidak ada data matriks.");
        }

        int cols = rowsList.get(0).length;
        for (double[] row : rowsList) {
            if (row.length != cols) {
                throw new IllegalArgumentException("Jumlah kolom tidak konsisten di file.");
            }
        }

        double[][] data = rowsList.toArray(new double[0][0]);
        return new Matrix(data);
    }

    public static void printMatrix(Matrix M) {
        
        if(M == null) {
            System.out.println("Matriks null.");
            return;
        }

        int mRows = M.getRowEff();
        int nCols = M.getColEff();

        if(mRows == 0 || nCols == 0) {
            System.out.println("Matriks kosong.");
            return;
        }

        for (int i = 0; i < mRows; i++) {
            for (int j = 0; j < nCols; j++) {
                System.out.printf("%10.3f ", M.getElmt(i, j));
            }
            System.out.println();
        }
    }

    public static Matrix importMatrix(Scanner input) throws IOException {
        System.out.print("Masukkan path file: ");
        String filename = input.next();
        return readMatrixFromFile(filename);
    }

    public static void writeMatrixToFile(Matrix M, String filename) throws IOException {
        int mRows = M.getRowEff();
        int nCols = M.getColEff();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            for (int i = 0; i < mRows; i++) {
                StringBuilder sb = new StringBuilder();
                for (int j = 0; j < nCols; j++) {
                    if (j > 0) sb.append(' ');
                    sb.append(String.format(Locale.US, "%.3f", M.getElmt(i, j)));
                }
                writer.write(sb.toString());
                writer.newLine();
            }
        }
    }
}
