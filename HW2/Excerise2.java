import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class Excerise2 extends JFrame {
    
    //NORTH
    private JComboBox<String> typeComboBox; 
    
    //CENTER
    private JTextField inputText;       
    private JComboBox<String> sourceUnit; 
    private JTextField outputText;      
    private JComboBox<String> targetUnit; 
    
    //SOUTH
    private JButton convertButton;

    private final String[] lengthUnits = {"公尺", "公分", "英吋", "英呎"};
    private final String[] weightUnits = {"公斤", "公克", "磅", "盎司"};
    private final String[] tempUnits = {"攝氏", "華氏", "克氏"};

    public Excerise2() {
        setTitle("單位換算器");
        setSize(480, 280); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10)); 

        // NORTH
        typeComboBox = new JComboBox<>(new String[]{"長度", "重量", "溫度"});
        add(typeComboBox, BorderLayout.NORTH);

        //CENTER
        JPanel centerPanel = new JPanel(new GridLayout(2, 2, 10, 15));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); 
        
        inputText = new JTextField();
        sourceUnit = new JComboBox<>(lengthUnits);
        
        outputText = new JTextField();
        outputText.setEditable(false); 
        targetUnit = new JComboBox<>(lengthUnits);

        centerPanel.add(inputText);
        centerPanel.add(sourceUnit);
        centerPanel.add(outputText);
        centerPanel.add(targetUnit);
        
        add(centerPanel, BorderLayout.CENTER);

        //SOUTH
        convertButton = new JButton("換算");
        add(convertButton, BorderLayout.SOUTH);

        typeComboBox.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String selectedType = (String) typeComboBox.getSelectedItem();
                
                if ("長度".equals(selectedType)) {
                    sourceUnit.setModel(new DefaultComboBoxModel<>(lengthUnits));
                    targetUnit.setModel(new DefaultComboBoxModel<>(lengthUnits));
                } else if ("重量".equals(selectedType)) {
                    sourceUnit.setModel(new DefaultComboBoxModel<>(weightUnits));
                    targetUnit.setModel(new DefaultComboBoxModel<>(weightUnits));
                } else if ("溫度".equals(selectedType)) {
                    sourceUnit.setModel(new DefaultComboBoxModel<>(tempUnits));
                    targetUnit.setModel(new DefaultComboBoxModel<>(tempUnits));
                }
                
                inputText.setText("");
                outputText.setText("");
            }
        });

        convertButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if(inputText.getText().trim().isEmpty()){
                    JOptionPane.showMessageDialog(null, "請輸入數值！");
                    return;
                } 
                    double inputValue = Double.parseDouble(inputText.getText());
                    String type = (String) typeComboBox.getSelectedItem();
                    String sUnit = (String) sourceUnit.getSelectedItem();
                    String tUnit = (String) targetUnit.getSelectedItem();
                    
                    double result = calculateConversion(inputValue, type, sUnit, tUnit);
                    outputText.setText(String.format("%.4f", result));
                    
            }
        });
    }

  
    private double calculateConversion(double value, String type, String source, String target) {
        if (source.equals(target)) return value;
        if ("長度".equals(type)) {
            double meters = value;
            switch (source) {
                case "公分": meters = value / 100.0; break;
                case "英吋": meters = value * 0.0254; break;
                case "英呎": meters = value * 0.3048; break;
            }
            switch (target) {
                case "公分": return meters * 100.0;
                case "英吋": return meters / 0.0254;
                case "英呎": return meters / 0.3048;
                default: return meters;
            }

        } else if ("重量".equals(type)) {
            double kg = value;
            switch (source) {
                case "公克": kg = value / 1000.0; break;
                case "磅":   kg = value * 0.453592; break;
                case "盎司": kg = value * 0.0283495; break;
            }
            switch (target) {
                case "公克": return kg * 1000.0;
                case "磅":   return kg / 0.453592;
                case "盎司": return kg / 0.0283495;
                default: return kg;
            }

        } else if ("溫度".equals(type)) {
            double celsius = value;
            switch (source) {
                case "華氏": celsius = (value - 32) * 5.0 / 9.0; break;
                case "克氏": celsius = value - 273.15; break;
            }
            switch (target) {
                case "華氏": return (celsius * 9.0 / 5.0) + 32;
                case "克氏": return celsius + 273.15;
                default: return celsius; 
            }
        }
        
        return 0;
    }

    public static void main(String[] args) {
       new Excerise2().setVisible(true);
    }    
}