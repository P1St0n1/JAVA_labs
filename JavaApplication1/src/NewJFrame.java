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
import java.lang.Math;
import java.util.ArrayList;
import javax.swing.JFileChooser;
import javax.swing.SwingUtilities;



public class NewJFrame extends javax.swing.JFrame {
    
    private java.util.ArrayList<RecIntegral> dataCollection;
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(NewJFrame.class.getName());

    /**
     * Creates new form NewJFrame
     */
    public NewJFrame() {
        initComponents();
        dataCollection = new java.util.ArrayList<>();
        
        jTextField1.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent evt) {
                handleArrowKeys(evt);
            }
        });
        jTextField2.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
           public void keyPressed(java.awt.event.KeyEvent evt) {
                handleArrowKeys(evt);
            }
        });
        jTextField3.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent evt) {
            handleArrowKeys(evt);
            }
        });
        getRootPane().setDefaultButton(jButton1);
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
                System.out.println("Пропущена строка: " + ex.getMessage());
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
        if (source == jTextField1) jTextField2.requestFocus();
        else if (source == jTextField2) jTextField3.requestFocus();
        else if (source == jTextField3) jTextField1.requestFocus();
    }
    // Стрелка влево или вверх → предыдущее поле
    else if (key == java.awt.event.KeyEvent.VK_LEFT || key == java.awt.event.KeyEvent.VK_UP) {
        if (source == jTextField1) jTextField3.requestFocus();
        else if (source == jTextField2) jTextField1.requestFocus();
        else if (source == jTextField3) jTextField2.requestFocus();
    }
}
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jFrame1 = new javax.swing.JFrame();
        jTextField1 = new javax.swing.JTextField();
        jTextField2 = new javax.swing.JTextField();
        jTextField3 = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jButton4 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        LoadFromFile = new javax.swing.JButton();
        LoadFromFileDuo = new javax.swing.JButton();
        SavetoFile = new javax.swing.JButton();
        SavetoFileDou = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();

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

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(jTable1);
        if (jTable1.getColumnModel().getColumnCount() > 0) {
            jTable1.getColumnModel().getColumn(0).setResizable(false);
            jTable1.getColumnModel().getColumn(1).setResizable(false);
            jTable1.getColumnModel().getColumn(2).setResizable(false);
        }

        jButton1.setLabel("Добавить");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setText("Вычислить");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jButton3.setLabel("Удалить");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jLabel1.setText("a");

        jLabel2.setText("b");

        jLabel3.setText("шаг");

        jButton4.setText("Заполнить");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        jButton5.setText("Очистить");
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });

        LoadFromFile.setText("Загрузить файл");
        LoadFromFile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                LoadFromFileActionPerformed(evt);
            }
        });

        LoadFromFileDuo.setText("Загрузить двоичный файл");
        LoadFromFileDuo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                LoadFromFileDuoActionPerformed(evt);
            }
        });

        SavetoFile.setText("Сохранить");
        SavetoFile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                SavetoFileActionPerformed(evt);
            }
        });

        SavetoFileDou.setText("Сохранить в двоичный файл");
        SavetoFileDou.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                SavetoFileDouActionPerformed(evt);
            }
        });

        jLabel4.setText("Время:");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(69, 69, 69)
                        .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 375, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(layout.createSequentialGroup()
                .addGap(37, 37, 37)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel2)
                .addGap(143, 143, 143)
                .addComponent(jLabel3)
                .addGap(29, 29, 29))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(LoadFromFileDuo, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(SavetoFileDou, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(LoadFromFile, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(SavetoFile, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jButton1)
                        .addGap(65, 65, 65)
                        .addComponent(jButton2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton3)))
                .addContainerGap())
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 239, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2)
                    .addComponent(jLabel3))
                .addGap(5, 5, 5)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 275, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton1)
                    .addComponent(jButton2)
                    .addComponent(jButton3))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(LoadFromFile)
                    .addComponent(SavetoFile))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(LoadFromFileDuo)
                    .addComponent(SavetoFileDou))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton4)
                    .addComponent(jButton5))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // функция для кнопки заполнить
    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        try {
        double a = Double.parseDouble(jTextField1.getText());
        double b = Double.parseDouble(jTextField2.getText());
        double step = Double.parseDouble(jTextField3.getText());
        
        RecIntegral rec = new RecIntegral(a, b, step, 0.0); // 0.0 - результат
        dataCollection.add(rec);
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        model.addRow(rec.toTableRow());

        jTextField1.setText("");
        jTextField2.setText("");
        jTextField3.setText("");
        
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
    }//GEN-LAST:event_jButton1ActionPerformed
    // функция для кнопки удалить
    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
       DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        int selectedRow = jTable1.getSelectedRow();
        if (selectedRow != -1) {
            if (selectedRow < dataCollection.size()) {
                dataCollection.remove(selectedRow);
            }
            model.removeRow(selectedRow);
        }  
       //model.removeRow(new Object[] {this.jTextField1.getText(), "", "", ""});
    }//GEN-LAST:event_jButton3ActionPerformed
    // функция для кнопки вычислить
    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
       DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        int selectedRow = jTable1.getSelectedRow();
    
        if (selectedRow != -1 && selectedRow < dataCollection.size()) {
            try {
                // 1. Парсинг и валидация данных (в главном потоке)
                double value1 = Double.parseDouble(model.getValueAt(selectedRow, 0).toString());
                double value2 = Double.parseDouble(model.getValueAt(selectedRow, 1).toString());
                double value3 = Double.parseDouble(model.getValueAt(selectedRow, 2).toString());

                RecIntegral rec = dataCollection.get(selectedRow);
                rec.setA(value1);
                rec.setB(value2);
                rec.setStep(value3);

                // 2. Блокировка интерфейса на время вычислений
                jButton2.setEnabled(false);
                jButton2.setText("Вычисление...");
                jLabel4.setText("Время: ...");
                // Создаём задачу
                IntegralCalculationTask task = new IntegralCalculationTask(rec, jTable1, selectedRow, jButton2, jLabel4);
                // Создаём и запускаем поток
                Thread calculationThread = new Thread(task);
                calculationThread.start();

            } catch (InvalidRecIntegralException ex) {
                javax.swing.JOptionPane.showMessageDialog(this, 
                    "Невозможно вычислить: " + ex.getMessage(),
                    "Ошибка данных",
                    javax.swing.JOptionPane.WARNING_MESSAGE);
            } catch (NumberFormatException ex) {
                javax.swing.JOptionPane.showMessageDialog(this, 
                    "В таблице содержатся некорректные числовые данные!",
                    "Ошибка формата",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
                // Разблокируем кнопку при ошибке валидации
                jButton2.setEnabled(true);
                jButton2.setText("Вычислить");
            }    
        }
    }//GEN-LAST:event_jButton2ActionPerformed
    // функция для кнопки заполнить
    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        model.setRowCount(0);
        for (RecIntegral rec : dataCollection) {
            model.addRow(rec.toTableRow());
        }
    }//GEN-LAST:event_jButton4ActionPerformed
    // функция для кнопки очистить
    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
   
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        model.setRowCount(0);
    }//GEN-LAST:event_jButton5ActionPerformed

    private void SavetoFileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_SavetoFileActionPerformed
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
    }//GEN-LAST:event_SavetoFileActionPerformed

    private void LoadFromFileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_LoadFromFileActionPerformed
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
    }//GEN-LAST:event_LoadFromFileActionPerformed

    private void SavetoFileDouActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_SavetoFileDouActionPerformed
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
    }//GEN-LAST:event_SavetoFileDouActionPerformed

    private void LoadFromFileDuoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_LoadFromFileDuoActionPerformed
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
    }//GEN-LAST:event_LoadFromFileDuoActionPerformed
    

    //Восстанавливает состояние кнопок после завершения вычислений
    private void resetComputeButtonState() {
        SwingUtilities.invokeLater(() -> {
            jButton2.setEnabled(true);
            jButton2.setText("Вычислить");
        });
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
    private javax.swing.JButton LoadFromFile;
    private javax.swing.JButton LoadFromFileDuo;
    private javax.swing.JButton SavetoFile;
    private javax.swing.JButton SavetoFileDou;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JFrame jFrame1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    // End of variables declaration//GEN-END:variables

    private void refreshTable() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
