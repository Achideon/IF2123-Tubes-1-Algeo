package algeo.Matrix;

import javafx.util.Pair;
import java.util.HashMap;
import java.util.ArrayList;

import algeo.Matrix.Matrix;
import algeo.Matrix.MatrixUtils;
import algeo.Matrix.RowOperation;

public class LinearSystemSolver {

    /*  @brief Melakukan operasi eliminasi gauss pada matrix
     * 
     *  Berusaha melakukan columnReduce() pada setiap kolom, mungkin saja terdapat kolom yang gagal tereduksi.
     *  Dipastikan akan terbentuk matriks eselon baris pada matriks hasil, jika yang dikembalikan fungsi bukan null.
     *
     *  @param matrix: matriks yang akan dioperasikan
     *  @return matriks baru yang telah menjadi matriks eselon baris
     */
    public static Matrix gaussElimination(Matrix matrix) {
        int rowEff = matrix.getRowEff();
        int colEff = matrix.getColEff();
        Matrix result = matrix.copyMatrix();

        int leadingOneRowIdx = 0;
        for(int colIdx = 0; colIdx < colEff - 1 && leadingOneRowIdx < rowEff; colIdx++){
            Pair<Matrix, Pair<Integer, Double>> reduced = RowOperation.columnReduce(result, colIdx, leadingOneRowIdx);
            if(reduced != null){ /* Jika berhasil, artinya kita ingin mencari leading one pada baris berikutnya pada kolom berikutnya */
                result = reduced.getKey(); /* Cukup ambil elemen pertama (matrix) dari return value columnReduce */
                leadingOneRowIdx++;
            }
            /* Jika gagal, leading one pada kolom berikutnya tetap akan dicari pada baris sekarang (leadingOneRowIdx tidak di-increment) */
        }
        return result;
    }

    /*  @brief Melakukan operasi eliminasi gauss-jordan pada matrix
     * 
     *  Berusaha melakukan columnReduce() pada setiap kolom, mungkin saja terdapat kolom yang gagal tereduksi.
     *  Dipastikan akan terbentuk matriks eselon baris tereduksi pada matriks hasil, jika yang dikembalikan fungsi bukan null.
     *
     *  @param matrix: matriks yang akan dioperasikan
     *  @return matriks baru yang telah menjadi matriks eselon baris tereduksi
     */
    public static Matrix gaussJordanElimination(Matrix matrix){
        int rowEff = matrix.getRowEff();
        int colEff = matrix.getColEff();
        Matrix result = gaussElimination(matrix); /* Tahap 1: eliminasi gauss */

        /* Tahap 2: reduksi kolom secara "mundur", sehingga semua elemen diatas leading one suatu baris akan bernilai nol */
        for(int rowIdx = rowEff - 1; rowIdx >= 1; rowIdx--){
            int colIdx = 0;
            while(colIdx < colEff - 1 && Matrix.isElmtEqual(result.getElmt(rowIdx, colIdx), 0)) colIdx++;

            if(colIdx < colEff - 1 && Matrix.isElmtEqual(result.getElmt(rowIdx, colIdx), 1)){
                for(int i = rowIdx - 1; i >= 0; i--){
                    result = RowOperation.sumScaledRow(result, i, rowIdx, -result.getElmt(i, colIdx));
                    
                }
            }
        }

        return result;
    }

     /*  @brief Melakukan operasi cramer pada matrix
     * 
     *  Memisahkan matriks koefisien dan konstanta, lalu menghitung determinan utama dari matriks.
     *  Jika determinan dari koefisien bernilai nol, akan mengembalikan matriks kosong.
     *  Jika determinan dari koefisien tidak nol, maka tiap variabel akan diperoleh dengan mengganti kolom dari matriks koefisien
     *  dengan vektor konstanta, lalu determinannya dihitung.
     *
     *  @param matrix: matriks augmented dari SPL
     *  @return matriks kolom yang berisi solusi SPL, atau matriks kosong jika determinan koefisien dari matriks bernilai nol.
     */
    public static Matrix cramerRule(Matrix matrix) {
        int rowEff = matrix.getRowEff();
        int colEff = matrix.getColEff();

        /* Tahap 1: memisahkan matriks koefisien dan matriks konstanta */
        Matrix coeffMatrix = new Matrix(rowEff, rowEff);
        Matrix constMatrix = new Matrix(rowEff, 1);

        for(int i = 0; i < rowEff; i++) {
            for(int j = 0; j < colEff - 1; j++) {
                coeffMatrix.setElmt(i, j, matrix.getElmt(i, j));
            }
            constMatrix.setElmt(i, 0, matrix.getElmt(i, colEff - 1));
        }

        /* Tahap 2: menghitung determinan utama dari matriks koefisien */
        Determinant det = new Determinant();
        double detCoeff = det.cofExpansionMethod(coeffMatrix);

        if(Matrix.isElmtEqual(detCoeff, 0)) return new Matrix(0, 0); /* Jika determinan utamanya bernilai nol, maka akan mengembalikan matriks kosong */

        /* Tahap 3: menghitung nilai dari setiap variabel dengan mengganti kolom pada matriks koefisien dengan vektor konstanta */
        Matrix result = new Matrix(rowEff, 1);
        for(int i = 0; i < rowEff; i++) {
            Matrix tempMatrix = coeffMatrix.copyMatrix();
            tempMatrix.setCol(i, constMatrix.getCol(0));
            double detTemp = det.cofExpansionMethod(tempMatrix);
            result.setElmt(i, 0, detTemp / detCoeff);
        }

        return result;
    }



    /* @brief Melakukan parsing pada matriks eselon baris / matriks eselon baris tereduksi menjadi sebuah solusi SPL
     *
     * Fungsi akan mendapat parameter berupa matriks yang akan diinterpretasikan serta simbol-simbol yang digunakan
     * sebagai variabel, ketentuan simbol yaitu dapat berupa karakter printable apa saja selain whitespace, dapat sepanjang apapun.
     * Prekondisi: jumlah simbol yang diberikan harus sesuai dengan jumlah variabel dari interpretasi matriks
     * 
     * Fungsi dapat melakukan interpretasi bagi SPL dengan solusi unik, solusi tak hingga, dan tidak ada solusi.
     * Jika tidak ada solusi, akan return null. 
     * Selain itu akan mengembalikan interpretasi setiap nilai variabel dalam bentuk String.
     * Solusi parametrik akan diberikan dengan parameter bebas yang disimbolkan dengan t0, t1, t2, ...
     * 
     * 
     * @param result: matrix eselon baris / eselon baris tereduksi yang akan diinterpretasikan
     * @param symbols: simbol-simbol untuk nama variabel hasil interpretasi
     * @return List of String, dimana setiap string adalah interpretasi SPL untuk sebuah variabel. Jika tidak ada solusi, mengembalikan null.
     * 
     */ 
    public static String[] parseSolution(Matrix result, String[] symbols){
        int rowEff = result.getRowEff();
        int colEff = result.getColEff();
        int n = symbols.length;

        MatrixUtils.printMatrix(result);
        
        if(n != colEff - 1){
            throw new IllegalArgumentException(
                String.format("LinearSystemSolver.parseSolution: jumlah simbol variabel (%d) tidak sama dengan jumlah variable pada matriks (%d)", n, colEff)
            );
        }

        ArrayList<HashMap<String, Double>> symbolicValue = new ArrayList<HashMap<String, Double>>(n); 
        for(int i = 0; i < n; i++){
            symbolicValue.add(new HashMap<String, Double>());
        }
        
        int freeVarIdx = 0;
        
        for(int rowIdx = rowEff - 1; rowIdx >= 0; rowIdx--){
            int colIdx = 0;
            while(colIdx < colEff - 1 && Matrix.isElmtEqual(result.getElmt(rowIdx, colIdx), 0)) colIdx++;

            if(colIdx == colEff - 1){
                if(!Matrix.isElmtEqual(result.getElmt(rowIdx, colIdx), 0)) return null;
            }
            else{
                HashMap<String, Double> currVarMap = symbolicValue.get(colIdx);
                currVarMap.put("", result.getElmt(rowIdx, colEff - 1));

                for(int j = colIdx + 1; j < colEff - 1; j++){
                    HashMap<String, Double> otherVarMap = symbolicValue.get(j);
                    double currElmt = result.getElmt(rowIdx, j);
                    if(!Matrix.isElmtEqual(currElmt, 0)){
                        if(otherVarMap.isEmpty()){
                            String newFreeVar = String.format("t%d", freeVarIdx);
                            freeVarIdx++;
                            otherVarMap.put(newFreeVar, 1.0);
                            currVarMap.put(newFreeVar, -currElmt);
                        }
                        else{
                            for(HashMap.Entry<String, Double> entry : otherVarMap.entrySet()) {
                                String symbol = entry.getKey();
                                double otherValue = entry.getValue();
                                if(currVarMap.containsKey(symbol)){
                                    double currValue = currVarMap.get(symbol);
                                    currVarMap.put(symbol, currValue - currElmt * otherValue);
                                }
                                else{
                                    currVarMap.put(symbol, -currElmt * otherValue);
                                }
                            }
                        }
                    }
                }
            }
        }

        for(int colIdx = 0; colIdx < colEff - 1; colIdx++){
            if(symbolicValue.get(colIdx).isEmpty()){
                String newFreeVar = String.format("t%d", freeVarIdx);
                freeVarIdx++;
                symbolicValue.get(colIdx).put(newFreeVar, 1.0);
            }
        }

        String[] solutions = new String[n + 1];
        for(int i = 0; i < n; i++){
            StringBuilder tempString = new StringBuilder();
            tempString.append(String.format("%s =", symbols[i]));
            
            HashMap<String, Double> currMap = symbolicValue.get(i);

            boolean firstTermToWrite = true;
            if(currMap.containsKey("")){
                double constant = currMap.get("");
                if(!Matrix.isElmtEqual(constant, 0)){
                    tempString.append(String.format(" %.3f", constant));
                    currMap.remove("");
                    firstTermToWrite = false;
                }
            }
            
            for(HashMap.Entry<String, Double> entry : currMap.entrySet()){
                String varSymbol = entry.getKey();
                double varCoeff = entry.getValue();

                if(Matrix.isElmtEqual(varCoeff, 0)) continue;
                
                if(firstTermToWrite){
                    if(Matrix.isElmtEqual(varCoeff, 1)){ /* varCoeff == 1 */
                        tempString.append(String.format(" %s", varSymbol));
                    }
                    else if(varCoeff > 0){
                        tempString.append(String.format(" %.3f * %s", varCoeff, varSymbol));
                    }
                    else if(!Matrix.isElmtEqual(varCoeff, -1)){ /* varCoeff != -1 */
                        tempString.append(String.format(" -%.3f * %s", -varCoeff, varSymbol));
                    }
                    else{
                        tempString.append(String.format(" -%s", varSymbol));
                    }
                    firstTermToWrite = false;
                }
                else{
                    if(Matrix.isElmtEqual(varCoeff, 1)){ /* varCoeff == 1 */
                        tempString.append(String.format(" + %s", varSymbol));
                    }
                    else if(varCoeff > 0){
                        tempString.append(String.format(" + %.3f * %s", varCoeff, varSymbol));
                    }
                    else if(!Matrix.isElmtEqual(varCoeff, -1)){ /* varCoeff != -1 */
                        tempString.append(String.format(" - %.3f * %s", -varCoeff, varSymbol));
                    }
                    else{
                        tempString.append(String.format(" - %s", varSymbol));
                    }
                }
            }

            solutions[i] = tempString.toString();
            if(solutions[i].equals(String.format("%s =", symbols[i]))){
                solutions[i] = String.format("%s = 0.000", symbols[i]);
            }
        }

        if(freeVarIdx == 0){
            solutions[n] = null;
        }
        else{
            StringBuilder tempString = new StringBuilder();

            tempString.append("Dengan t0");
            for(int i = 1; i < freeVarIdx; i++){
                tempString.append(String.format(", t%d", i));
            }
            tempString.append(" sembarang bilangan real.");

            solutions[n] = tempString.toString();
        }

        return solutions;
    }
}