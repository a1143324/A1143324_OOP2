import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutionException;
import javax.swing.*;

// Ch18_11：網路骰子遊戲客戶端（新增：顯示豹子、查看排行榜）
public class Ch18_11 extends JFrame {
    private final DicePanel[] dice = new DicePanel[4];
    private final JLabel lblMsg = new JLabel("按「擲骰子」開始", JLabel.CENTER);
    private final JLabel lblScore = new JLabel("勝 0   敗 0   和 0", JLabel.CENTER);
    private final JButton btnRoll = new JButton("擲骰子");
    private final JButton btnRank = new JButton("查看排行榜");
    private int win = 0, lose = 0, tie = 0;
    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;

    public Ch18_11(String host, String nickname) throws IOException {
        super("網路骰子對戰 - " + nickname);
        socket = new Socket(host, 2525);
        in = new BufferedReader(new InputStreamReader(
                socket.getInputStream(), StandardCharsets.UTF_8));
        out = new PrintWriter(new OutputStreamWriter(
                socket.getOutputStream(), StandardCharsets.UTF_8), true);
        out.println("NAME|" + nickname); // 告知伺服器排行榜上的暱稱

        JPanel board = new JPanel(new GridLayout(2, 3, 12, 12));
        board.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        Color blue = new Color(30, 110, 200);
        Color red = new Color(210, 60, 50);

        board.add(new JLabel("玩家", JLabel.CENTER));
        board.add(dice[0] = new DicePanel(blue));
        board.add(dice[1] = new DicePanel(blue));
        board.add(new JLabel("莊家", JLabel.CENTER));
        board.add(dice[2] = new DicePanel(red));
        board.add(dice[3] = new DicePanel(red));

        lblMsg.setFont(new Font("Dialog", Font.BOLD, 20));
        JPanel bottom = new JPanel(new GridLayout(3, 1, 5, 5));
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 15, 15, 15));
        bottom.add(lblMsg);
        bottom.add(lblScore);
        JPanel buttons = new JPanel(new GridLayout(1, 2, 10, 10));
        buttons.add(btnRoll);
        buttons.add(btnRank);
        bottom.add(buttons);

        add(board, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        btnRoll.addActionListener(e -> roll());
        btnRank.addActionListener(e -> showRanking());
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                out.println("BYE");
                try { socket.close(); } catch (IOException ignored) { }
            }
        });
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    // 網路讀取放在背景執行，避免 Swing 視窗卡住。
    private void roll() {
        setBusy(true);
        lblMsg.setText("等待伺服器擲骰子...");
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                out.println("ROLL");
                if (out.checkError()) throw new IOException("指令傳送失敗");
                String response = in.readLine();
                if (response == null) throw new IOException("伺服器已中斷連線");
                return response;
            }

            @Override
            protected void done() {
                try {
                    String[] r = get().split(",");
                    if (r.length != 5) throw new IOException("伺服器回應格式錯誤");
                    int[] values = new int[4];
                    for (int i = 0; i < 4; i++) {
                        values[i] = Integer.parseInt(r[i]);
                        if (values[i] < 1 || values[i] > 6)
                            throw new IOException("骰子點數不正確");
                    }
                    animate(values, r[4]);
                } catch (Exception e) {
                    networkError(e);
                }
            }
        }.execute();
    }

    // 動畫每 60 毫秒更新一次，共 12 次，最後顯示伺服器實際結果。
    private void animate(int[] values, String result) {
        final int[] tick = {0};
        Timer timer = new Timer(60, e -> {
            for (DicePanel d : dice) {
                d.setValue((int) (Math.random() * 6) + 1);
            }
            if (++tick[0] == 12) {
                ((Timer) e.getSource()).stop();
                showResult(values, result);
            }
        });
        timer.start();
    }

    private void showResult(int[] values, String result) {
        for (int i = 0; i < 4; i++) dice[i].setValue(values[i]);
        int p = values[0] + values[1];
        int d = values[2] + values[3];
        boolean playerLeopard = values[0] == values[1];
        boolean dealerLeopard = values[2] == values[3];
        String pText = playerLeopard ? "（豹子）" : "";
        String dText = dealerLeopard ? "（豹子）" : "";
        String message;

        if (result.equals("WIN")) {
            win++;
            message = "你贏了！";
        } else if (result.equals("LOSE")) {
            lose++;
            message = "莊家贏！";
        } else if (result.equals("TIE")) {
            tie++;
            message = "平手！";
        } else {
            networkError(new IOException("未知的勝負結果：" + result));
            return;
        }
        lblMsg.setText(message + " 玩家 " + p + pText + "：莊家 " + d + dText);
        lblScore.setText("勝 " + win + "   敗 " + lose + "   和 " + tie);
        setBusy(false);
    }

    // 向伺服器索取所有玩家的累計成績。
    private void showRanking() {
        setBusy(true);
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                out.println("RANK");
                if (out.checkError()) throw new IOException("指令傳送失敗");
                String response = in.readLine();
                if (response == null) throw new IOException("伺服器已中斷連線");
                return response;
            }

            @Override
            protected void done() {
                try {
                    String response = get();
                    if (!response.startsWith("RANK|"))
                        throw new IOException("排行榜回應格式錯誤：" + response);
                    String rows = response.substring(5).replace(';', '\n');
                    JTextArea text = new JTextArea(rows.isEmpty() ? "目前沒有玩家" : rows, 10, 35);
                    text.setEditable(false);
                    text.setFont(new Font("Monospaced", Font.PLAIN, 15));
                    JScrollPane scroll = new JScrollPane(text);
                    JOptionPane.showMessageDialog(Ch18_11.this, scroll,
                            "排行榜（依勝場排序）", JOptionPane.INFORMATION_MESSAGE);
                    setBusy(false);
                } catch (Exception e) {
                    networkError(e);
                }
            }
        }.execute();
    }

    private void setBusy(boolean busy) {
        btnRoll.setEnabled(!busy);
        btnRank.setEnabled(!busy);
    }

    private void networkError(Exception e) {
        Throwable cause = e;
        if (e instanceof ExecutionException && e.getCause() != null)
            cause = e.getCause();
        lblMsg.setText("與伺服器的連線中斷");
        btnRoll.setEnabled(false);
        btnRank.setEnabled(false);
        JOptionPane.showMessageDialog(this, cause.getMessage(),
                "連線錯誤", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        String host = (args.length > 0) ? args[0] : "127.0.0.1";
        SwingUtilities.invokeLater(() -> {
            String name = JOptionPane.showInputDialog(null,
                    "請輸入排行榜要顯示的暱稱：", "玩家");
            if (name == null || name.trim().isEmpty()) name = "玩家";
            name = name.trim().replace('|', '_').replace(';', '_');
            if (name.length() > 16) name = name.substring(0, 16);
            try {
                new Ch18_11(host, name).setVisible(true);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null,
                        "無法連線，請先執行 Ch18_10 伺服器。\n" + e.getMessage(),
                        "連線失敗", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}

// 自訂骰子面板：沿用簡報的 Graphics2D + 3×3 點位畫法。
class DicePanel extends JPanel {
    private int value = 1;
    private final Color color;

    DicePanel(Color color) {
        this.color = color;
        setPreferredSize(new Dimension(90, 90));
    }

    void setValue(int v) {
        value = v;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth() - 10, h = getHeight() - 10;
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(5, 5, w, h, 20, 20);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(3));
        g2.drawRoundRect(5, 5, w, h, 20, 20);

        int L = 5 + w / 4, M = 5 + w / 2, R = 5 + w * 3 / 4;
        int T = 5 + h / 4, C = 5 + h / 2, B = 5 + h * 3 / 4;
        int[][][] pips = {
            {},
            {{M, C}},
            {{L, T}, {R, B}},
            {{L, T}, {M, C}, {R, B}},
            {{L, T}, {R, T}, {L, B}, {R, B}},
            {{L, T}, {R, T}, {M, C}, {L, B}, {R, B}},
            {{L, T}, {R, T}, {L, C}, {R, C}, {L, B}, {R, B}}
        };
        int rad = Math.max(3, Math.min(w, h) / 10);
        for (int[] point : pips[value]) {
            g2.fillOval(point[0] - rad, point[1] - rad, rad * 2, rad * 2);
        }
    }
}
