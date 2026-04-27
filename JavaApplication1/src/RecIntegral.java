import java.io.*;
//import java.util.ArrayList;

//import java.util.LinkedList;

public class RecIntegral implements Serializable{
    private double a;
    private double b;
    private double step;
    private double result;
    
    private static final double MIN_VALUE = 0.000001;
    private static final double MAX_VALUE = 1000000;

    public RecIntegral(double a, double b, double step, double result) throws InvalidRecIntegralException {
        validateRange(a, "a");
        validateRange(b, "b");
        validateRange(step, "шаг");
        
        if (a >= b){
            throw new InvalidRecIntegralException(
            String.format("Нижняя граница 'a'(%.6f) должна быть меньше верхней границы 'b'(%.6f)!", a, b));
        }
        
        if (step <= 0){
            throw new InvalidRecIntegralException("Шаг интегрирования должен быть положительным числом!");
        }
        
        this.a = a;
        this.b = b;
        this.step = step;
        this.result = result;
    }
    
    private void validateRange(double value, String paramName) throws InvalidRecIntegralException {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new InvalidRecIntegralException("Параметр " + paramName + "не является корректным числом!");
        }
        if (value < MIN_VALUE || value > MAX_VALUE) {
            throw new InvalidRecIntegralException(
            String.format("Значение параметра '%s' (%.6f) вне диапазона [%.6f; %.6f]", 
            paramName, value, MIN_VALUE, MAX_VALUE));
        }
    }

    // Геттеры
    public double getA() { return a; }
    public double getB() { return b; }
    public double getStep() { return step; }
    public double getResult() { return result; }
    
    //Сеттеры
    public void setA(double a) throws InvalidRecIntegralException {
        validateRange(a, "a");
        if (a >= this.b){
            throw new InvalidRecIntegralException(
            String.format("Нижняя граница 'a'(%.6f) должна быть меньше верхней границы 'b'(%.6f)!", a, this.b));
        }
        this.a = a; 
    }
    public void setB(double b) throws InvalidRecIntegralException { 
        validateRange(b, "b");
        if (this.a >= b){
            throw new InvalidRecIntegralException(
            String.format("Нижняя граница 'a'(%.6f) должна быть меньше верхней границы 'b'(%.6f)!", this.a, b));
        }
        this.b = b; 
    }
    public void setStep(double step) throws InvalidRecIntegralException { 
        validateRange(step, "шаг");
         if (step <= 0) {
            throw new InvalidRecIntegralException("Шаг интегрирования должен быть положительным числом!");
        }
        this.step = step; 
    }
    public void setResult(double result) { this.result = result; }
    
    // Метод преобразования в массив для JTable
    public Object[] toTableRow() {
        return new Object[]{a, b, step, result == 0.0 ? "" : result};
    }
    
    
    public void Calculation() throws ArithmeticException {
        double sq = 0.0;
        double x = a;
    
    // Проверка: интервал не должен содержать x = 1
        if ((a < 1.0 && b > 1.0) || a == 1.0 || b == 1.0) {
            throw new ArithmeticException("Интервал содержит точку x = 1, где функция не определена!");
        }
    
    // Проверка: x должен быть положительным
        if (a <= 0 || b <= 0) {
            throw new ArithmeticException("Интервал должен быть в области положительных чисел!");
        }
    
        while (x < b) {
            double actualStep = (x + this.step > b ? (b - x) : this.step);
            double nextX = x + actualStep;
        
            sq += actualStep / 2 * (1 / Math.log(x) + 1 / (Math.log(nextX)));
        
            x = nextX;
        }
        
        this.result = sq;
    }

    public String toFileLine() {
        return a + ";" + b + ";" + step + ";" + result;
    }
}
