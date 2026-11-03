import java.awt.*;
import javax.swing.*;

public class HW_1030 extends JPanel {

    public HW_1030() {
        setPreferredSize(new Dimension(500, 400));
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        // 1. 天空與草地：上半部天藍色、下半部綠色
        g.setColor(new Color(135, 206, 235));
        g.fillRect(0, 0, 500, 200);
        g.setColor(new Color(76, 175, 80));
        g.fillRect(0, 200, 500, 200);

        // 2. 太陽：黃色實心圓 + 8 條放射狀光芒
        int sunX = 425;
        int sunY = 80;
        g.setColor(Color.YELLOW);
        g.fillOval(sunX - 40, sunY - 40, 80, 80);
        for (int i = 0; i < 8; i++) {
            double angle = i * Math.PI / 4;
            int x1 = sunX + (int) (48 * Math.cos(angle));
            int y1 = sunY + (int) (48 * Math.sin(angle));
            int x2 = sunX + (int) (66 * Math.cos(angle));
            int y2 = sunY + (int) (66 * Math.sin(angle));
            g.drawLine(x1, y1, x2, y2);
        }

        // 3. 雲朵：3 個互相重疊的白色實心橢圓
        g.setColor(Color.WHITE);
        g.fillOval(60, 65, 85, 50);
        g.fillOval(100, 48, 90, 63);
        g.fillOval(155, 65, 75, 50);

        // 4. 房屋主體：填色矩形 + 黑色外框
        g.setColor(new Color(255, 228, 181));
        g.fillRect(150, 195, 200, 160);
        g.setColor(Color.BLACK);
        g.drawRect(150, 195, 200, 160);

        // 5. 屋頂：只能用 3 條 drawLine 畫三角形
        g.setColor(Color.RED);
        g.drawLine(125, 195, 250, 100);
        g.drawLine(250, 100, 375, 195);
        g.drawLine(375, 195, 125, 195);

        // 6. 門：棕色圓角矩形 + 黃色小圓門把
        g.setColor(new Color(139, 69, 19));
        g.fillRoundRect(225, 285, 50, 70, 18, 18);
        g.setColor(Color.YELLOW);
        g.fillOval(263, 322, 8, 8);

        // 7. 左邊窗戶：白色填滿 + 黑框 + 十字窗框
        g.setColor(Color.WHITE);
        g.fillRect(170, 225, 50, 50);
        g.setColor(Color.BLACK);
        g.drawRect(170, 225, 50, 50);
        g.drawLine(195, 225, 195, 275);
        g.drawLine(170, 250, 220, 250);

        // 7. 右邊窗戶：白色填滿 + 黑框 + 十字窗框
        g.setColor(Color.WHITE);
        g.fillRect(280, 225, 50, 50);
        g.setColor(Color.BLACK);
        g.drawRect(280, 225, 50, 50);
        g.drawLine(305, 225, 305, 275);
        g.drawLine(280, 250, 330, 250);

        // 8. 畫面角落簽名
        g.setColor(Color.BLACK);
        g.drawString("A1143324樂柏謙", 390, 385);
    }

    public static void main(String[] args) {
            JFrame f = new JFrame("HW_1030");
            f.add(new HW_1030());
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.pack();
            f.setLocationRelativeTo(null);
            f.setResizable(false);
            f.setVisible(true);
    }
}
