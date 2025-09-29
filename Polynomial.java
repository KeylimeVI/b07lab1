import java.io.*;
import java.util.*;

public class Polynomial {
    private double[] coefficients;
    private int[] exponents;

    public Polynomial() {
        this.coefficients = new double[0];
        this.exponents = new int[0];
    }

    public Polynomial(double[] denseCoefficients) {
        if (denseCoefficients == null) {
            this.coefficients = new double[0];
            this.exponents = new int[0];
            return;
        }
        List<Double> coeffs = new ArrayList<>();
        List<Integer> exps = new ArrayList<>();
        for (int i = 0; i < denseCoefficients.length; i++) {
            double c = denseCoefficients[i];
            if (Math.abs(c) > 0.0) { // keep non-zero only
                coeffs.add(c);
                exps.add(i);
            }
        }
        setFromLists(coeffs, exps);
        normalize();
    }

    public Polynomial(File file) throws IOException {
        this();
        if (file == null) return;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line = br.readLine();
            if (line == null) {
                return;
            }
            parseFromString(line.trim());
        }
    }

    public Polynomial add(Polynomial other) {
        Map<Integer, Double> map = new HashMap<>();
        for (int i = 0; i < this.coefficients.length; i++) {
            int e = this.exponents[i];
            double c = this.coefficients[i];
            map.put(e, map.getOrDefault(e, 0.0) + c);
        }
        if (other != null) {
            for (int i = 0; i < other.coefficients.length; i++) {
                int e = other.exponents[i];
                double c = other.coefficients[i];
                map.put(e, map.getOrDefault(e, 0.0) + c);
            }
        }
        return fromMap(map);
    }

    public Polynomial multiply(Polynomial other) {
        if (other == null || other.coefficients.length == 0 || this.coefficients.length == 0) {
            return new Polynomial();
        }
        Map<Integer, Double> map = new HashMap<>();
        for (int i = 0; i < this.coefficients.length; i++) {
            for (int j = 0; j < other.coefficients.length; j++) {
                int e = this.exponents[i] + other.exponents[j];
                double c = this.coefficients[i] * other.coefficients[j];
                if (c != 0.0) {
                    map.put(e, map.getOrDefault(e, 0.0) + c);
                }
            }
        }
        return fromMap(map);
    }

    public double evaluate(double x) {
        double result = 0.0;
        for (int i = 0; i < coefficients.length; i++) {
            result += coefficients[i] * Math.pow(x, exponents[i]);
        }
        return result;
    }

    public boolean hasRoot(double x) {
        return Math.abs(evaluate(x)) < 1e-10;
    }

    public void saveToFile(String filename) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filename))) {
            bw.write(toCompactString());
            bw.newLine();
        }
    }


    private void setFromLists(List<Double> coeffs, List<Integer> exps) {
        this.coefficients = new double[coeffs.size()];
        this.exponents = new int[exps.size()];
        for (int i = 0; i < coeffs.size(); i++) {
            this.coefficients[i] = coeffs.get(i);
            this.exponents[i] = exps.get(i);
        }
    }

    private void normalize() {
        Map<Integer, Double> map = new HashMap<>();
        for (int i = 0; i < coefficients.length; i++) {
            double c = coefficients[i];
            int e = exponents[i];
            if (c != 0.0) {
                map.put(e, map.getOrDefault(e, 0.0) + c);
            }
        }
        Polynomial normalized = fromMap(map);
        this.coefficients = normalized.coefficients;
        this.exponents = normalized.exponents;
    }

    private static Polynomial fromMap(Map<Integer, Double> map) {
        if (map.isEmpty()) return new Polynomial();
        List<Integer> exps = new ArrayList<>(map.keySet());
        Collections.sort(exps);
        List<Double> coeffs = new ArrayList<>();
        List<Integer> expsOut = new ArrayList<>();
        for (int e : exps) {
            double c = map.getOrDefault(e, 0.0);
            if (c != 0.0) { // skip zeros
                coeffs.add(c);
                expsOut.add(e);
            }
        }
        Polynomial p = new Polynomial();
        p.setFromLists(coeffs, expsOut);
        return p;
    }

    private void parseFromString(String s) {
        if (s == null || s.isEmpty()) {
            this.coefficients = new double[0];
            this.exponents = new int[0];
            return;
        }
        if (s.charAt(0) != '+' && s.charAt(0) != '-') {
            s = "+" + s;
        }
        String[] terms = s.split("(?=[+-])");
        Map<Integer, Double> map = new HashMap<>();
        for (String term : terms) {
            if (term.isEmpty()) continue;
            int sign = 1;
            int idx = 0;
            char ch = term.charAt(0);
            if (ch == '+') { sign = 1; idx = 1; }
            else if (ch == '-') { sign = -1; idx = 1; }

            String rest = term.substring(idx);
            if (rest.isEmpty()) continue;

            double coeff;
            int exp;

            int xPos = rest.indexOf('x');
            if (xPos == -1) {
                coeff = Double.parseDouble(rest) * sign;
                exp = 0;
            } else {
                String coeffPart = rest.substring(0, xPos);
                String expPart = rest.substring(xPos + 1);
                if (coeffPart.isEmpty()) coeff = 1.0 * sign; else coeff = Double.parseDouble(coeffPart) * sign;
                if (expPart.isEmpty()) exp = 1; else exp = Integer.parseInt(expPart);
            }
            if (coeff != 0.0) {
                map.put(exp, map.getOrDefault(exp, 0.0) + coeff);
            }
        }
        Polynomial p = fromMap(map);
        this.coefficients = p.coefficients;
        this.exponents = p.exponents;
    }

    private String toCompactString() {
        if (coefficients.length == 0) return "0";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < coefficients.length; i++) {
            double c = coefficients[i];
            int e = exponents[i];
            String sign = c < 0 ? "-" : "+";
            double abs = Math.abs(c);
            String coeffStr = (Math.floor(abs) == abs) ? String.valueOf((long) abs) : String.valueOf(abs);
            if (i == 0 && sign.equals("+")) {
                sign = "";
            }
            if (e == 0) {
                sb.append(sign).append(coeffStr);
            } else {
                sb.append(sign).append(coeffStr).append('x');
                if (e != 1) sb.append(e);
            }
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return toCompactString();
    }
}
