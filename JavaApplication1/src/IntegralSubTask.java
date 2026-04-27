import java.util.concurrent.atomic.AtomicReference;

public class IntegralSubTask implements Runnable {
    
    private final double start;      // Начало подынтервала
    private final double end;        // Конец подынтервала
    private final double step;       // Шаг интегрирования
    private final AtomicReference<Double> resultRef;  // Безопасное хранилище результата
    private final AtomicReference<Exception> errorRef; // Безопасное хранилище ошибки
    
    public IntegralSubTask(double start, double end, double step, 
                           AtomicReference<Double> resultRef,
                           AtomicReference<Exception> errorRef) {
        this.start = start;
        this.end = end;
        this.step = step;
        this.resultRef = resultRef;
        this.errorRef = errorRef;
    }
    
    @Override
    public void run() {
        try {
            double partialSum = 0.0;
            double x = start;
            
            // Проверка на сингулярность x=1 для этого подынтервала
            if ((start < 1.0 && end > 1.0) || start == 1.0 || end == 1.0) {
                throw new ArithmeticException(
                    "Подынтервал [" + start + "; " + end + "] содержит точку x=1!");
            }
            
            // Вычисление интеграла на подынтервале
            while (x < end) {
                double actualStep = (x + step > end) ? (end - x) : step;
                double nextX = x + actualStep;
                
                partialSum += actualStep / 2 * (1 / Math.log(x) + 1 / Math.log(nextX));
                x = nextX;
            }
            
            // Безопасное сложение результатов (атомарная операция)
            resultRef.accumulateAndGet(partialSum, Double::sum);
            
        } catch (Exception ex) {
            // Сохраняем ошибку для обработки в главном потоке
            errorRef.set(ex);
        }
    }
}
