import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import javax.swing.table.DefaultTableModel;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.Map;
import javax.swing.JFileChooser;
import javax.swing.SwingUtilities;
import java.net.*;
import java.util.concurrent.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Random;



public class NewJFrame extends javax.swing.JFrame {
    
    private java.util.ArrayList<RecIntegral> dataCollection;
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(NewJFrame.class.getName());
    // === UDP СЕРВЕР ===
    private DatagramSocket datagramSocket;
    private static final int UDP_PORT = 5001;
    private static final int TASK_TIMEOUT_MS = 30000; // 30 секунд
    private final List<UDPClientInfo> connectedClients = new CopyOnWriteArrayList<>();
    private final AtomicInteger connectedClientsCount = new AtomicInteger(0);
    private final ConcurrentHashMap<Integer, TaskResult> pendingTasks = new ConcurrentHashMap<>();

    // Внутренний класс для хранения информации о клиенте
    private static class UDPClientInfo {
        InetAddress address;
        int port;
        String clientId;

        UDPClientInfo(InetAddress address, int port, String clientId) {
            this.address = address;
            this.port = port;
            this.clientId = clientId;
        }
    }

    // Внутренний класс для отслеживания результатов задачи
    private static class TaskResult {
        int rowIndex;
    long startTime;
    final List<Double> results = Collections.synchronizedList(new ArrayList<>());
    final AtomicInteger receivedCount = new AtomicInteger(0);
    volatile boolean isCompleted = false;
    
    TaskResult(int rowIndex) {
        this.rowIndex = rowIndex;
        this.startTime = System.currentTimeMillis();
    }
    
    // === ДОБАВЛЕНО ===
    void clearBuffer() {
        synchronized (results) {
            results.clear();
        }
    }
    }


    public NewJFrame() {
        initComponents();
        dataCollection = new java.util.ArrayList<>();
        
        txtA.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent evt) {
                handleArrowKeys(evt);
            }
        });
        txtB.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
           public void keyPressed(java.awt.event.KeyEvent evt) {
                handleArrowKeys(evt);
            }
        });
        txtStep.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent evt) {
            handleArrowKeys(evt);
            }
        });
        getRootPane().setDefaultButton(btnAdd);
        
        lblProtocol.setText("Протокол: UDP");
        lblClients.setText("Подключено: 0");
        lblStatus.setText("Статус: Ожидание...");

        startServer(); // Запускаем UDP-сервер
        startTaskTimeoutChecker();
        startClientCleanupChecker();
    }
    
    
    // Создать запись из строки файла
    public static RecIntegral fromFileLine(String line) {
        String[] parts = line.split(";");
        if (parts.length >= 4) {
            try {
                double a = Double.parseDouble(parts[0]);
                double b = Double.parseDouble(parts[1]);
                double step = Double.parseDouble(parts[2]);
                double result = Double.parseDouble(parts[3]);
                return new RecIntegral(a, b, step, result);
            } catch (InvalidRecIntegralException ex) {
                System.out.println("Missing line: " + ex.getMessage());
                return null;
            }
        }
        return null;
    }
    
    // Сохранить коллекцию в текстовый файл
    public static void saveToTextFile(ArrayList<RecIntegral> collection, String filePath) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (RecIntegral rec : collection) {
                writer.write(rec.toFileLine());
                writer.newLine();
            }
        }
    }
    
    // Загрузить коллекцию из текстового файла
    public static ArrayList<RecIntegral> loadFromTextFile(String filePath) throws IOException {
        ArrayList<RecIntegral> collection = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    RecIntegral rec = fromFileLine(line);
                    if (rec != null) {
                        collection.add(rec);
                    }
                }
            }
        }
        return collection;
    }
    
    // === МЕТОДЫ ДЛЯ ДВОИЧНОГО ФАЙЛА (Сериализация) ===
    
    // Сохранить коллекцию в двоичный файл
    public static void saveToBinaryFile(ArrayList<RecIntegral> collection, String filePath) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) {
            oos.writeObject(collection);
        }
    }
    
    // Загрузить коллекцию из двоичного файла
    @SuppressWarnings("unchecked")
    public static ArrayList<RecIntegral> loadFromBinaryFile(String filePath) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filePath))) {
            return (ArrayList<RecIntegral>) ois.readObject();
        }
    }
    
    private void handleArrowKeys(java.awt.event.KeyEvent evt) {
    int key = evt.getKeyCode();
    Object source = evt.getSource();
    
    // Стрелка вправо или вниз → следующее поле
    if (key == java.awt.event.KeyEvent.VK_RIGHT || key == java.awt.event.KeyEvent.VK_DOWN) {
        if (source == txtA) txtB.requestFocus();
        else if (source == txtB) txtStep.requestFocus();
        else if (source == txtStep) txtA.requestFocus();
    }
    // Стрелка влево или вверх → предыдущее поле
    else if (key == java.awt.event.KeyEvent.VK_LEFT || key == java.awt.event.KeyEvent.VK_UP) {
        if (source == txtA) txtStep.requestFocus();
        else if (source == txtB) txtA.requestFocus();
        else if (source == txtStep) txtB.requestFocus();
    }
}
    

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jFrame1 = new javax.swing.JFrame();
        txtA = new javax.swing.JTextField();
        txtB = new javax.swing.JTextField();
        txtStep = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        btnAdd = new javax.swing.JButton();
        btnCalculate = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        lblA = new javax.swing.JLabel();
        lblB = new javax.swing.JLabel();
        lblStep = new javax.swing.JLabel();
        btnRefresh = new javax.swing.JButton();
        btnClean = new javax.swing.JButton();
        btnLoadFile = new javax.swing.JButton();
        btnLoadBinFile = new javax.swing.JButton();
        btnSaveFile = new javax.swing.JButton();
        btnSaveBinFile = new javax.swing.JButton();
        lblTime = new javax.swing.JLabel();
        lblProtocol = new javax.swing.JLabel();
        lblClients = new javax.swing.JLabel();
        lblStatus = new javax.swing.JLabel();

        javax.swing.GroupLayout jFrame1Layout = new javax.swing.GroupLayout(jFrame1.getContentPane());
        jFrame1.getContentPane().setLayout(jFrame1Layout);
        jFrame1Layout.setHorizontalGroup(
            jFrame1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        jFrame1Layout.setVerticalGroup(
            jFrame1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("1/ln(x)");
        setFont(new java.awt.Font("Cambria", 0, 10)); // NOI18N
        setPreferredSize(new java.awt.Dimension(405, 600));
        setResizable(false);

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "a", "b", "шаг", "результат"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                true, true, true, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(table);
        if (table.getColumnModel().getColumnCount() > 0) {
            table.getColumnModel().getColumn(0).setResizable(false);
            table.getColumnModel().getColumn(1).setResizable(false);
            table.getColumnModel().getColumn(2).setResizable(false);
        }

        btnAdd.setLabel("Добавить");
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddActionPerformed(evt);
            }
        });

        btnCalculate.setText("Вычислить");
        btnCalculate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCalculateActionPerformed(evt);
            }
        });

        btnDelete.setLabel("Удалить");
        btnDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteActionPerformed(evt);
            }
        });

        lblA.setText("a");

        lblB.setText("b");

        lblStep.setText("шаг");

        btnRefresh.setText("Заполнить");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });

        btnClean.setText("Очистить");
        btnClean.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCleanActionPerformed(evt);
            }
        });

        btnLoadFile.setText("Загрузить файл");
        btnLoadFile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLoadFileActionPerformed(evt);
            }
        });

        btnLoadBinFile.setText("Загрузить двоичный файл");
        btnLoadBinFile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLoadBinFileActionPerformed(evt);
            }
        });

        btnSaveFile.setText("Сохранить");
        btnSaveFile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSaveFileActionPerformed(evt);
            }
        });

        btnSaveBinFile.setText("Сохранить в двоичный файл");
        btnSaveBinFile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSaveBinFileActionPerformed(evt);
            }
        });

        lblTime.setText("Время:");

        lblProtocol.setFont(new java.awt.Font("Segoe UI", 0, 10)); // NOI18N
        lblProtocol.setText("Протокол: UDP");

        lblClients.setFont(new java.awt.Font("Segoe UI", 0, 10)); // NOI18N
        lblClients.setText("Подключено: 0");

        lblStatus.setFont(new java.awt.Font("Segoe UI", 0, 10)); // NOI18N
        lblStatus.setText("Статус: Ожидание...");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(31, 31, 31)
                                .addComponent(lblA)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(lblB)
                                .addGap(113, 113, 113))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(txtA, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(txtB, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(80, 80, 80)))
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtStep, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addComponent(lblStep)
                                .addGap(23, 23, 23))))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnClean, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnLoadBinFile, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnSaveBinFile, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnLoadFile, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnSaveFile, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnAdd)
                        .addGap(65, 65, 65)
                        .addComponent(btnCalculate)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnDelete))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblTime, javax.swing.GroupLayout.PREFERRED_SIZE, 239, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblProtocol, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblClients, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblStatus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblProtocol)
                    .addComponent(lblClients)
                    .addComponent(lblStatus))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblA)
                    .addComponent(lblB)
                    .addComponent(lblStep))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtA, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtStep, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 252, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblTime)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAdd)
                    .addComponent(btnCalculate)
                    .addComponent(btnDelete))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnLoadFile)
                    .addComponent(btnSaveFile))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnLoadBinFile)
                    .addComponent(btnSaveBinFile))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnRefresh)
                    .addComponent(btnClean))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // функция для кнопки добавить
    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        try {
        double a = Double.parseDouble(txtA.getText());
        double b = Double.parseDouble(txtB.getText());
        double step = Double.parseDouble(txtStep.getText());
        
        RecIntegral rec = new RecIntegral(a, b, step, 0.0); // 0.0 - результат
        dataCollection.add(rec);
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.addRow(rec.toTableRow());

        txtA.setText("");
        txtB.setText("");
        txtStep.setText("");
        
    } catch (InvalidRecIntegralException ex) {
        // Обработка пользовательского исключения
        javax.swing.JOptionPane.showMessageDialog(this, 
            "Ошибка валидации: " + ex.getMessage(),
            "Некорректные данные",
            javax.swing.JOptionPane.WARNING_MESSAGE);
    } catch (NumberFormatException ex) {
        // Обработка ошибки формата числа
        javax.swing.JOptionPane.showMessageDialog(this,
            "Введите корректные числовые значения!",
            "Ошибка ввода!",
            javax.swing.JOptionPane.ERROR_MESSAGE);
        
    }
    }//GEN-LAST:event_btnAddActionPerformed
    // функция для кнопки удалить
    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
       DefaultTableModel model = (DefaultTableModel) table.getModel();
        int selectedRow = table.getSelectedRow();
        if (selectedRow != -1) {
            if (selectedRow < dataCollection.size()) {
                dataCollection.remove(selectedRow);
            }
            model.removeRow(selectedRow);
        }  
       //model.removeRow(new Object[] {this.jTextField1.getText(), "", "", ""});
    }//GEN-LAST:event_btnDeleteActionPerformed
    // функция для кнопки вычислить
    private void btnCalculateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCalculateActionPerformed
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            javax.swing.JOptionPane.showMessageDialog(this, 
                "Выберите строку для вычисления!", 
                "Ошибка", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (selectedRow >= dataCollection.size()) {
            javax.swing.JOptionPane.showMessageDialog(this, 
                "Некорректная строка!", 
                "Ошибка", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (connectedClientsCount.get() == 0) {
            javax.swing.JOptionPane.showMessageDialog(this, 
                "Нет подключенных клиентов!", 
                "Ошибка", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            double value1 = Double.parseDouble(model.getValueAt(selectedRow, 0).toString());
            double value2 = Double.parseDouble(model.getValueAt(selectedRow, 1).toString());
            double value3 = Double.parseDouble(model.getValueAt(selectedRow, 2).toString());

            RecIntegral rec = dataCollection.get(selectedRow);
            rec.setA(value1);
            rec.setB(value2);
            rec.setStep(value3);

            btnCalculate.setEnabled(false);
            btnCalculate.setText("Вычисление...");
            lblTime.setText("Время: ...");

            // Распределение задачи через UDP
            int taskId = new Random().nextInt(100000);
            int clientCount = Math.min(connectedClientsCount.get(), 10);

            TaskResult taskResult = new TaskResult(selectedRow);
            pendingTasks.put(taskId, taskResult);

            distributeTask(taskId, rec, clientCount);


        } catch (InvalidRecIntegralException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, 
                "Невозможно вычислить: " + ex.getMessage(),
                "Ошибка данных",
                javax.swing.JOptionPane.WARNING_MESSAGE);
            btnCalculate.setEnabled(true);
            btnCalculate.setText("Вычислить");
        } catch (NumberFormatException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, 
                "В таблице содержатся некорректные числовые данные!",
                "Ошибка формата",
                javax.swing.JOptionPane.ERROR_MESSAGE);
            btnCalculate.setEnabled(true);
            btnCalculate.setText("Вычислить");
        }    
    }//GEN-LAST:event_btnCalculateActionPerformed
    // функция для кнопки заполнить
    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        for (RecIntegral rec : dataCollection) {
            model.addRow(rec.toTableRow());
        }
    }//GEN-LAST:event_btnRefreshActionPerformed
    // функция для кнопки очистить
    private void btnCleanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCleanActionPerformed
   
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
    }//GEN-LAST:event_btnCleanActionPerformed
    // функция для кнопки сохранить в текстовый файл
    private void btnSaveFileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveFileActionPerformed
       JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Сохранение в текстовый файл");
        fileChooser.setSelectedFile(new java.io.File("data.txt"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                saveToTextFile(dataCollection, fileChooser.getSelectedFile().getAbsolutePath());
                javax.swing.JOptionPane.showMessageDialog(this, "Данные успешно сохранены!");
            } catch (IOException ex) {
                javax.swing.JOptionPane.showMessageDialog(this, "Ошибка сохранения: " + ex.getMessage(), 
                 "Ошибка", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btnSaveFileActionPerformed
    // функция для кнопки загрузить из текстового файла
    private void btnLoadFileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoadFileActionPerformed
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Загрузка из текстового файла");
        
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                dataCollection = loadFromTextFile(fileChooser.getSelectedFile().getAbsolutePath());
                refreshTable();
                javax.swing.JOptionPane.showMessageDialog(this, "Данные успешно загружены!");
            } catch (IOException ex) {
                javax.swing.JOptionPane.showMessageDialog(this, "Ошибка загрузки: " + ex.getMessage(), 
                    "Ошибка", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btnLoadFileActionPerformed
    // функция для кнопки сохранить в бинарный файл
    private void btnSaveBinFileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveBinFileActionPerformed
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Сохранение в двоичный файл");
        fileChooser.setSelectedFile(new java.io.File("data.bin"));
    
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                saveToBinaryFile(dataCollection, fileChooser.getSelectedFile().getAbsolutePath());
                javax.swing.JOptionPane.showMessageDialog(this, "Данные успешно сохранены!");
            } catch (IOException ex) {
                javax.swing.JOptionPane.showMessageDialog(this, "Ошибка сохранения: " + ex.getMessage(), 
                    "Ошибка", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btnSaveBinFileActionPerformed
    // функция для кнопки загрузить из бинарного файла
    private void btnLoadBinFileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoadBinFileActionPerformed
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Загрузка из двоичного файла");
    
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                dataCollection = loadFromBinaryFile(fileChooser.getSelectedFile().getAbsolutePath());
                refreshTable();
                javax.swing.JOptionPane.showMessageDialog(this, "Данные успешно загружены!");
            } catch (IOException | ClassNotFoundException ex) {
                javax.swing.JOptionPane.showMessageDialog(this, "Ошибка загрузки: " + ex.getMessage(), 
                    "Ошибка", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btnLoadBinFileActionPerformed
    
    // === ПРОВЕРКА ТАЙМАУТОВ ЗАДАЧ ===
    private void startTaskTimeoutChecker() {
        new Thread(() -> {
        while (true) {
            try {
                Thread.sleep(1000);
                long now = System.currentTimeMillis();
                
                // === КОПИРУЕМ КЛЮЧИ ЧТОБЫ ИЗБЕЖАТЬ ConcurrentModificationException ===
                List<Integer> tasksToCheck = new ArrayList<>(pendingTasks.keySet());
                
                for (Integer taskId : tasksToCheck) {
                    TaskResult taskResult = pendingTasks.get(taskId);
                    
                    if (taskResult != null && (now - taskResult.startTime > TASK_TIMEOUT_MS)) {
                        // === АТОМАРНОЕ УДАЛЕНИЕ ===
                        TaskResult removed = pendingTasks.remove(taskId, taskResult) ? taskResult : null;
                        
                        if (removed != null) {
                            // === ОЧИСТКА БУФЕРА ===
                            removed.isCompleted = true;
                            removed.clearBuffer();
                            
                            SwingUtilities.invokeLater(() -> {
                                System.err.println("Task " + taskId + " timed out. Buffer cleared.");
                                btnCalculate.setEnabled(true);
                                btnCalculate.setText("Вычислить");
                                lblTime.setText("Ошибка: Превышено время ожидания");
                            });
                        }
                    }
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }).start();

    }

    //Восстанавливает состояние кнопок после завершения вычислений
    //private void resetComputeButtonState() {
        //SwingUtilities.invokeLater(() -> {
           // btnCalculate.setEnabled(true);
           // btnCalculate.setText("Вычислить");
        //});
    //}
    
    
    // === ЗАПУСК UDP-СЕРВЕРА ===
    private void startServer() {
        new Thread(() -> {
            try {
                datagramSocket = new DatagramSocket(UDP_PORT);
                SwingUtilities.invokeLater(() -> 
                    lblStatus.setText("Сервер запущен (UDP порт " + UDP_PORT + ")"));

                byte[] buffer = new byte[8192];

                while (true) {
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    datagramSocket.receive(packet);
                    handleUDPPacket(packet);
                }
            } catch (IOException ex) {
                SwingUtilities.invokeLater(() -> 
                    lblStatus.setText("Ошибка сервера: " + ex.getMessage()));
                logger.log(java.util.logging.Level.SEVERE, null, ex);
            }
        }).start();
    }

    // === ОБРАБОТКА ВХОДЯЩИХ UDP-ПАКЕТОВ ===
    private void handleUDPPacket(DatagramPacket packet) throws IOException {
        String message = new String(packet.getData(), 0, packet.getLength()).trim();
        String[] parts = message.split("\\|");
        if (parts.length < 1) return;
        switch (parts[0]) {
            case "REGISTER":
                handleRegister(packet, parts);
                break;
            case "RESULT":
                handleResult(packet, parts);
                break;
            case "ERROR":
                handleError(packet, parts);
                break;
            case "HEARTBEAT":
                handleHeartbeat(packet, parts);
                break;
        }
    }
    
    // === ОБРАБОТКА ОШИБКИ ОТ КЛИЕНТА ===
    private void handleError(DatagramPacket packet, String[] parts) {
            SwingUtilities.invokeLater(() -> {
        try {
            int taskId = Integer.parseInt(parts[1]);
            String errorMessage = parts.length > 2 ? parts[2] : "Неизвестная ошибка";
            
            TaskResult taskResult = pendingTasks.remove(taskId);
            
            if (taskResult != null) {
                // === ОЧИСТКА БУФЕРА ПРИ ОШИБКЕ ===
                synchronized (taskResult.results) {
                    taskResult.isCompleted = true;
                    taskResult.results.clear();
                }
                
                System.err.println("Error from client: " + errorMessage);
                btnCalculate.setEnabled(true);
                btnCalculate.setText("Вычислить");
                lblTime.setText("Ошибка: " + errorMessage);
            }
        } catch (Exception ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
    });


    }

    // === РЕГИСТРАЦИЯ КЛИЕНТА ===
    private void handleRegister(DatagramPacket packet, String[] parts) {
        String clientId = parts.length > 1 ? parts[1] : "Client-" + packet.getPort();

        // Проверяем, не зарегистрирован ли уже клиент
        boolean exists = connectedClients.stream()
            .anyMatch(c -> c.address.equals(packet.getAddress()) && c.port == packet.getPort());

        if (!exists) {
            UDPClientInfo client = new UDPClientInfo(
                packet.getAddress(), 
                packet.getPort(), 
                clientId
            );
            connectedClients.add(client);
            connectedClientsCount.incrementAndGet();
            updateClientCount();
            System.out.println("Client registered: " + clientId);
        }
    }

    // === ОБРАБОТКА РЕЗУЛЬТАТА ОТ КЛИЕНТА ===
    private void handleResult(DatagramPacket packet, String[] parts) {
        SwingUtilities.invokeLater(() -> {
        try {
            int taskId = Integer.parseInt(parts[1]);
            double result = Double.parseDouble(parts[2].replace(',', '.'));
            int totalClients = Integer.parseInt(parts[3]);
            
            TaskResult taskResult = pendingTasks.get(taskId);
            
            if (taskResult != null) {
                synchronized (taskResult.results) {
                    // === ИГНОРИРУЕМ ЕСЛИ ЗАДАЧА УЖЕ ЗАВЕРШЕНА ===
                    if (taskResult.isCompleted) {
                        return;
                    }
                    
                    taskResult.results.add(result);
                    int currentCount = taskResult.receivedCount.incrementAndGet();
                    
                    // Если все клиенты отправили результат
                    if (currentCount >= totalClients) {
                        taskResult.isCompleted = true;
                        
                        double finalResult = taskResult.results.stream()
                            .mapToDouble(Double::doubleValue).sum();
                        
                        // === ОЧИСТКА БУФЕРА ПОСЛЕ УСПЕХА ===
                        taskResult.results.clear();
                        
                        DefaultTableModel model = (DefaultTableModel) table.getModel();
                        model.setValueAt(String.format("%.10f", finalResult), taskResult.rowIndex, 3);
                        long duration = System.currentTimeMillis() - taskResult.startTime;
                        lblTime.setText("Время: " + duration + " мс");
                        btnCalculate.setEnabled(true);
                        btnCalculate.setText("Вычислить");
                        
                        pendingTasks.remove(taskId);
                        System.out.println("Task " + taskId + " completed. Buffer cleared.");
                    }
                }
            }
        } catch (Exception ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
    });
    }

    private static final int CLIENT_HEARTBEAT_TIMEOUT_MS = 15000; // 15 секунд
    private final Map<String, Long> clientLastHeartbeat = new ConcurrentHashMap<>();

    // === ОБРАБОТКА HEARTBEAT (поддержание соединения) ===
    private void handleHeartbeat(DatagramPacket packet, String[] parts) {
        String clientId = parts.length > 1 ? parts[1] : "Client-" + packet.getPort();
           clientLastHeartbeat.put(clientId, System.currentTimeMillis());

           boolean exists = connectedClients.stream()
               .anyMatch(c -> c.address.equals(packet.getAddress()) && c.port == packet.getPort());

           if (!exists) {
               UDPClientInfo client = new UDPClientInfo(
                   packet.getAddress(),
                   packet.getPort(),
                   clientId
               );
               connectedClients.add(client);
               connectedClientsCount.incrementAndGet();
               updateClientCount();
           }

    }
    
    private void startClientCleanupChecker() {
        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(5000);
                    long now = System.currentTimeMillis();
                    List<UDPClientInfo> clientsToRemove = new ArrayList<>();

                    for (UDPClientInfo client : connectedClients) {
                        Long lastHeartbeat = clientLastHeartbeat.get(client.clientId);
                        if (lastHeartbeat == null || now - lastHeartbeat > CLIENT_HEARTBEAT_TIMEOUT_MS) {
                            clientsToRemove.add(client);
                        }
                    }

                    for (UDPClientInfo client : clientsToRemove) {
                        connectedClients.remove(client);
                        clientLastHeartbeat.remove(client.clientId);
                        connectedClientsCount.decrementAndGet();
                        updateClientCount();
                        System.out.println("Client removed: " + client.clientId);
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }).start();
    }

    // === ОБНОВЛЕНИЕ СЧЁТЧИКА КЛИЕНТОВ ===
    private void updateClientCount() {
        SwingUtilities.invokeLater(() -> 
            lblClients.setText("Подключено: " + connectedClientsCount.get()));
    }

    // === РАСПРЕДЕЛЕНИЕ ЗАДАЧИ МЕЖДУ КЛИЕНТАМИ ===
    private void distributeTask(int taskId, RecIntegral rec, int clientCount) {
        double subIntervalSize = (rec.getB() - rec.getA()) / clientCount;

        for (int i = 0; i < clientCount && i < connectedClients.size(); i++) {
            UDPClientInfo client = connectedClients.get(i);
            double subStart = rec.getA() + i * subIntervalSize;
            double subEnd = (i == clientCount - 1) ? rec.getB() : rec.getA() + (i + 1) * subIntervalSize;

            String taskMessage = String.format(java.util.Locale.US, 
                    "TASK|%d|%.10f|%.10f|%.10f|%d", 
                    taskId, subStart, subEnd, rec.getStep(), clientCount);

            sendUDPMessage(client.address, client.port, taskMessage);
            System.out.println("Task sent " + taskId + " client " + client.clientId + 
                " [" + subStart + "; " + subEnd + "]");
        }
    }

    // === ОТПРАВКА UDP-СООБЩЕНИЯ ===
    private void sendUDPMessage(InetAddress address, int port, String message) {
        try {
            byte[] data = message.getBytes();
            DatagramPacket packet = new DatagramPacket(data, data.length, address, port);
            datagramSocket.send(packet);
        } catch (IOException ex) {
            logger.log(java.util.logging.Level.WARNING, null, ex);
        }
    }
    
    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new NewJFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnCalculate;
    private javax.swing.JButton btnClean;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnLoadBinFile;
    private javax.swing.JButton btnLoadFile;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnSaveBinFile;
    private javax.swing.JButton btnSaveFile;
    private javax.swing.JFrame jFrame1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblA;
    private javax.swing.JLabel lblB;
    private javax.swing.JLabel lblClients;
    private javax.swing.JLabel lblProtocol;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblStep;
    private javax.swing.JLabel lblTime;
    private javax.swing.JTable table;
    private javax.swing.JTextField txtA;
    private javax.swing.JTextField txtB;
    private javax.swing.JTextField txtStep;
    // End of variables declaration//GEN-END:variables

    private void refreshTable() {
    DefaultTableModel model = (DefaultTableModel) table.getModel();
    model.setRowCount(0);
    for (RecIntegral rec : dataCollection) {
        model.addRow(rec.toTableRow());
    }
}
}
