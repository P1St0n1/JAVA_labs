/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author klado
 */
// RecIntegral.java
public class RecIntegral {
    private double a;
    private double b;
    private double step;
    private double result;

    public RecIntegral(double a, double b, double step, double result) {
        this.a = a;
        this.b = b;
        this.step = step;
        this.result = result;
    }

    // Геттеры
    public double getA() { return a; }
    public double getB() { return b; }
    public double getStep() { return step; }
    public double getResult() { return result; }
    public void setA(double a) { this.a = a; }
    public void setB(double b) { this.b = b; }
    public void setStep(double step) { this.step = step; }
    public void setResult(double result) { this.result = result; }
    
    // Сеттер для результата (нужен при вычислении)
    public double Calculation()
    {
        double sq = 0.0;
            for (double i = this.a; i < this.b; i += (i + this.step > this.b ? this.step = this.b - i : this.step)) {
                sq += this.step / 2 * (1 / Math.log(i) + 1 / (Math.log(i + this.step)));}
        return sq;
    }
    
    // Метод преобразования в массив для JTable
    public Object[] toTableRow() {
        return new Object[]{a, b, step, result};
    }
}
