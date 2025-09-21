public class Polynomial {
    private final double[] coefficients;

    public Polynomial() {
        this.coefficients = new double[]{0};
    }

    public Polynomial(double[] coefficients) {
        this.coefficients = coefficients.clone();
    }

    public Polynomial add(Polynomial other) {
        int thisLength = this.coefficients.length;
        int otherLength = other.coefficients.length;
        int maxLength = Math.max(thisLength, otherLength);

        double[] resultCoefficients = new double[maxLength];

        for (int i = 0; i < thisLength; i++) {
            resultCoefficients[i] += this.coefficients[i];
        }

        for (int i = 0; i < otherLength; i++) {
            resultCoefficients[i] += other.coefficients[i];
        }

        return new Polynomial(resultCoefficients);
    }

    public double evaluate(double x) {
        double result = 0;

        for (int i = 0; i < coefficients.length; i++) {
            result += coefficients[i] * Math.pow(x, i);
        }

        return result;
    }

    public boolean hasRoot(double x) {
        return Math.abs(evaluate(x)) < 1e-10;
    }
}
