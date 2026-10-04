import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.util.Random;

public class Excerise1 extends JFrame{
    private int rollCount = 0;
    private int totalSum = 0;
    
    private JLabel statsLabel;
    private JLabel resultLabel;
    private JButton rollButton;
    private Random random;

    public Excerise1(){
        setTitle("骰子模擬器");
        setSize(400,320);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(3);

        setLayout(new BorderLayout(10, 10)); 
        
        random = new Random();

        statsLabel = new JLabel("已擲 0 次，總和 0，平均 0.00", SwingConstants.CENTER);
        statsLabel.setFont(new Font("微軟正黑體", Font.PLAIN, 16));
        statsLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0)); 
        
        resultLabel = new JLabel("?", SwingConstants.CENTER);
        resultLabel.setFont(new Font("Arial", Font.BOLD, 60));
        
        rollButton = new JButton("擲骰子");
        rollButton.setFont(new Font("微軟正黑體", Font.BOLD, 18));
        rollButton.setPreferredSize(new Dimension(0, 50));

        rollButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                rollDice();
            }
        });
        add(statsLabel, BorderLayout.NORTH);
        add(resultLabel, BorderLayout.CENTER);
        add(rollButton, BorderLayout.SOUTH);
    }
    private void rollDice() {
        int dice = random.nextInt(6) + 1;
        
        rollCount++;
        totalSum += dice;
        double average = (double) totalSum / rollCount;

        resultLabel.setText(String.valueOf(dice));
        if (dice == 6) {
            resultLabel.setForeground(new Color(0, 180, 0));
        } else if (dice == 1) {
            resultLabel.setForeground(Color.RED);            
        } else {
            resultLabel.setForeground(Color.BLACK);          
        }
        statsLabel.setText(String.format("已擲 %d 次，總和 %d，平均 %.2f", rollCount, totalSum, average));
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new Excerise1().setVisible(true);
            }
        });
    }
}