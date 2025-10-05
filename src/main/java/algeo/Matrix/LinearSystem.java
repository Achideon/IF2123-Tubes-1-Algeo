package algeo.Matrix;

import javafx.util.Pair;
import java.util.HashMap;
import java.util.ArrayList;

import algeo.Matrix.Inverse.InvSolveMethod;
import algeo.Matrix.Determinant.DetSolveMethod;

public class LinearSystem extends LinearSystemSolver {

    /*  @brief Menyelesaikan sistem SPL dengan metode tertentu dan simbol variabel hasil tertentu.
     *
     *  Jika metode yang digunakan membutuhkan pencarian inverse dan determinan, maka akan digunakan metode pencarian inverse
     *  dan determinan yang dispesifikasikan oleh pemanggil, selain itu parameter metode inverse dan determinan dapat dihiraukan.
     *    
     *  @param augmented: interpretasi sistem SPL dalam bentuk matriks augmented
     *  @param symbols: List of String yang berisi simbol yang digunakan sebagai variabel solusi akhir
     *  @param solverMethod: metode yang digunakan untuk mencari solusi SPL
     *  @param invMethod: metode yang digunakan untuk mencari inverse matriks, jika diperlukan
     *  @param detMethod: metode yang digunakan untuk mencari determinan matriks, jika diperlukan
     * 
     *  @return null jika tidak ada solusi atau tidak dapat diselesaikan dengan metode yang dipilih, 
     *  selain itu berisi List of String interpretasi dari solusi SPL (unik ataupun parametrik), misalnya ["x1 = 1", "x2 = t0", "Dengan t0 sembarang bilangan real"]
     */
    public static String[] solve(Matrix augmented, String[] symbols, SolverMethod solverMethod, InvSolveMethod invMethod, DetSolveMethod detMethod){
        
        int rowEff = augmented.getRowEff();
        int colEff = augmented.getColEff();
        Matrix result, A, b;

        switch(solverMethod){
            case GAUSS_ELIMINATION:
                result = gaussElimination(augmented);
                break;

            case GAUSS_JORDAN_ELIMINATION:
                result = gaussJordanElimination(augmented);
                break;
            
            case CRAMER_RULE:
                /* Bukan matriks persegi, tidak dapat diselesaikan dengan metode ini */
                if(rowEff != colEff - 1){
                    return null;
                }
                
                /* Memisahkan augmented matrix menjadi A dan b representasi Ax = b */
                A = new Matrix(rowEff, colEff - 1);
                for(int rowIdx = 0; rowIdx < rowEff; rowIdx++){
                    for(int colIdx = 0; colIdx < colEff - 1; colIdx++){
                        A.setElmt(rowIdx, colIdx, augmented.getElmt(rowIdx, colIdx));
                    }
                }
                b = augmented.getCol(colEff - 1);

                result = cramerRule(A, b, detMethod);
                break;
            
            case INVERSE_METHOD:
                /* Bukan matriks persegi, tidak dapat diselesaikan dengan metode ini */
                if(rowEff != colEff - 1){
                    return null;
                }

                /* Memisahkan augmented matrix menjadi A dan b representasi Ax = b */
                A = new Matrix(rowEff, colEff - 1);
                for(int rowIdx = 0; rowIdx < rowEff; rowIdx++){
                    for(int colIdx = 0; colIdx < colEff - 1; colIdx++){
                        A.setElmt(rowIdx, colIdx, augmented.getElmt(rowIdx, colIdx));
                    }
                }
                b = augmented.getCol(colEff - 1);

                result = inverseMethod(A, b, invMethod, detMethod);
                break;
            
            default:
                throw new UnsupportedOperationException("LinearSystem.solve: metode tidak didukung"); 
        }

        /* Cramer method or inverse method returns null */
        if(result == null){
            String[] message = new String[1];
            message[0] = "Solusi SPL tidak unik, tidak dapat ditemukan dengan metode ini.";
            return message;
        }

        return parseSolution(result, symbols);
    }


    /* @brief Melakukan parsing pada matriks kolom solusi dan matriks eselon baris / matriks eselon baris tereduksi menjadi sebuah solusi SPL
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
     * @param result: matrix kolom solusi / eselon baris / eselon baris tereduksi yang akan diinterpretasikan
     * @param symbols: simbol-simbol untuk nama variabel hasil interpretasi
     * @return List of String, dimana setiap string adalah interpretasi SPL untuk sebuah variabel. Jika tidak ada solusi, mengembalikan null.
     * 
     */ 
    private static String[] parseSolution(Matrix result, String[] symbols){
        int rowEff = result.getRowEff();
        int colEff = result.getColEff();
        int n = symbols.length;

        /* If result is a solution matrix (column matrix) */
        if(colEff == 1){
            if(n != rowEff){
                throw new IllegalArgumentException(
                    String.format("LinearSystem.parseSolution: jumlah simbol variabel (%d) tidak sama dengan jumlah variable pada matriks (%d)", n, rowEff)
                );
            }
            
            String[] solutions = new String[n];
            for(int i = 0; i < n; i++){
                solutions[i] = String.format("%s = %.3f", symbols[i], result.getElmt(i, 0));
            }
            return solutions;
        }

        /* Otherwise, its an echelon form / reduced echelon form matrix, more complicated parsing needed :( */
        
        /* Error handling */
        if(n != colEff - 1){
            throw new IllegalArgumentException(
                String.format("LinearSystem.parseSolution: jumlah simbol variabel (%d) tidak sama dengan jumlah variable pada matriks (%d)", n, colEff - 1)
            );
        }

        /* Initialize symbolic value map of each variable, for example the map x1 = [('t0', 5), ('t1', 0.2)] means that  x1 = "5 * t0 + 0.2 * t1"    */
        ArrayList<HashMap<String, Double>> symbolicValue = new ArrayList<HashMap<String, Double>>(n); 
        for(int i = 0; i < n; i++){
            symbolicValue.add(new HashMap<String, Double>());
        }
        
        /* Free variable for parametric solution */
        int freeVarIdx = 0;
        
        /* Starting from the bottom row, for each row we find the leading one and interpret its value using all the element on its right  */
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

        /* Edge case for if a column has no leading one */
        for(int colIdx = 0; colIdx < colEff - 1; colIdx++){
            if(symbolicValue.get(colIdx).isEmpty()){
                String newFreeVar = String.format("t%d", freeVarIdx);
                freeVarIdx++;
                symbolicValue.get(colIdx).put(newFreeVar, 1.0);
            }
        }

        /* Turn symbolic map value to a string value */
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

        /* If solution is parametric, added another note at the end to signify the free parametric variable used */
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