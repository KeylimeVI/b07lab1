import java.io.File;

public class Driver {
    public static void main(String [] args) {
        try {
            Polynomial p = new Polynomial();
            System.out.println("p(3) = " + p.evaluate(3));

            double [] c1 = {6,0,0,5};
            Polynomial p1 = new Polynomial(c1);
            double [] c2 = {0,-2,0,0,-9};
            Polynomial p2 = new Polynomial(c2);

            Polynomial sum = p1.add(p2);
            System.out.println("sum(0.1) = " + sum.evaluate(0.1));
            System.out.println(sum.hasRoot(1) ? "1 is a root of sum" : "1 is not a root of sum");

            Polynomial prod = p1.multiply(p2);
            System.out.println("prod(2) = " + prod.evaluate(2));

            String filename = (args != null && args.length > 0) ? args[0] : "poly.txt";

            sum.saveToFile(filename);

            Polynomial fromFile = new Polynomial(new File(filename));
            System.out.println("fromFile(0.1) = " + fromFile.evaluate(0.1));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}