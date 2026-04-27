import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.concurrent.atomic.AtomicReference;
import java.util.ArrayList;
import java.util.List;

public class IntegralCalculationTask implements Runnable {
    
    private final RecIntegral recIntegral;
    private final JTable table;
    private final int rowIndex;
    private final JButton computeButton;
    private final JLabel timeLabel;
    private static final int THREAD_COUNT = 7; // ← Количество потоков
    
    public IntegralCalculationTask(RecIntegral recIntegral, JTable table, 
                                   int rowIndex, JButton computeButton, JLabel timeLabel) {
        this.recIntegral = recIntegral;
        this.table = table;
        this.rowIndex = rowIndex;
        this.computeButton = computeButton;
        this.timeLabel = timeLabel;
    }
    
    @Override
    public void run() {
        long startTime = System.nanoTime();
        
        try {
            double a = recIntegral.getA();
            double b = recIntegral.getB();
            double step = recIntegral.getStep();
            
            // 1. Вычисляем размер каждого подынтервала
            double subIntervalSize = (b - a) / THREAD_COUNT;
            
            // 2. Атомарные переменные для безопасного обмена данными между потоками
            AtomicReference<Double> totalResult = new AtomicReference<>(0.0);
            AtomicReference<Exception> error = new AtomicReference<>(null);
            
            // 3. Создаём и запускаем 7 потоков
            List<Thread> threads = new ArrayList<>();
            for (int i = 0; i < THREAD_COUNT; i++) {
                double subStart = a + i * subIntervalSize;
                double subEnd = (i == THREAD_COUNT - 1) ? b : a + (i + 1) * subIntervalSize;
                
                IntegralSubTask task = new IntegralSubTask(subStart, subEnd, step, totalResult, error);
                Thread thread = new Thread(task);
                threads.add(thread);
                thread.start();
            }
            
            // 4. Ждём завершения ВСЕХ потоков
            for (Thread thread : threads) {
                thread.join();
            }
            
            // 5. Проверяем, не произошло ли ошибки в каком-либо потоке
            if (error.get() != null) {
                throw error.get();
            }
            
            final double finalResult = totalResult.get();
            long endTime = System.nanoTime();
            final long durationMs = (endTime - startTime) / 1_000_000;
            
            // 6. Обновляем интерфейс
            SwingUtilities.invokeLater(() -> {
                DefaultTableModel model = (DefaultTableModel) table.getModel();
                model.setValueAt(String.valueOf(finalResult), rowIndex, 3);
                
                if (timeLabel != null) {
                    timeLabel.setText("Время: " + durationMs + " мс");
                }
            });
            
        } catch (ArithmeticException ex) {
            long endTime = System.nanoTime();
            final long durationMs = (endTime - startTime) / 1_000_000;
            
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(table, 
                    "Ошибка вычисления: " + ex.getMessage(),
                    "Математическая ошибка",
                    JOptionPane.ERROR_MESSAGE);
                if (timeLabel != null) {
                    timeLabel.setText("Ошибка за " + durationMs + " мс");
                }
            });
        } catch (InterruptedException ex) {
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(table, 
                    "Вычисление прервано!",
                    "Прерывание",
                    JOptionPane.WARNING_MESSAGE);
            });
        } catch (Exception ex) {
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(table, 
                    "Неизвестная ошибка: " + ex.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            });
        } finally {
            SwingUtilities.invokeLater(() -> {
                if (computeButton != null) {
                    computeButton.setEnabled(true);
                    computeButton.setText("Вычислить");
                }
            });
        }
    }
}