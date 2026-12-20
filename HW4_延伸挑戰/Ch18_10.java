import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

// Ch18_10：網路骰子遊戲伺服器（新增：豹子規則、排行榜）
public class Ch18_10 {
    private static final int PORT = 2525;
    private static final AtomicInteger nextId = new AtomicInteger(1);
    private static final Map<Integer, PlayerScore> scores = new HashMap<>();
    private static final Object scoreLock = new Object();

    // 每個連線各有一筆成績；伺服器關閉後成績會清空。
    private static class PlayerScore {
        final int id;
        String name;
        int win, lose, tie;

        PlayerScore(int id) {
            this.id = id;
            this.name = "玩家" + id;
        }
    }

    public static void main(String[] args) throws IOException {
        try (ServerSocket server = new ServerSocket(PORT)) {
            System.out.println("骰子伺服器已啟動，等待玩家連線（埠號 " + PORT + "）...");
            while (true) {
                Socket socket = server.accept();
                int id = nextId.getAndIncrement();
                PlayerScore player = new PlayerScore(id);
                synchronized (scoreLock) {
                    scores.put(id, player);
                }
                System.out.println("玩家 #" + id + " 加入：" + socket.getInetAddress());
                new Thread(() -> serve(socket, player), "player-" + id).start();
            }
        }
    }

    // 同一位玩家的命令由同一個執行緒處理。
    private static void serve(Socket socket, PlayerScore player) {
        Random rnd = new Random();
        try (Socket s = socket;
             BufferedReader in = new BufferedReader(new InputStreamReader(
                     s.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(
                     s.getOutputStream(), StandardCharsets.UTF_8), true)) {

            String cmd;
            while ((cmd = in.readLine()) != null) {
                if (cmd.startsWith("NAME|")) {
                    String name = cmd.substring(5).trim()
                            .replace(';', '_').replace('|', '_');
                    if (name.isEmpty()) name = "玩家" + player.id;
                    if (name.length() > 16) name = name.substring(0, 16);
                    synchronized (scoreLock) {
                        player.name = name;
                    }
                } else if (cmd.equals("ROLL")) {
                    int p1 = roll(rnd), p2 = roll(rnd); // 玩家兩顆骰子
                    int d1 = roll(rnd), d2 = roll(rnd); // 莊家兩顆骰子
                    String result = judge(p1, p2, d1, d2);

                    synchronized (scoreLock) {
                        if (result.equals("WIN")) player.win++;
                        else if (result.equals("LOSE")) player.lose++;
                        else player.tie++;
                    }
                    // 沿用簡報的格式：玩家兩顆、莊家兩顆、結果
                    out.println(p1 + "," + p2 + "," + d1 + "," + d2 + "," + result);
                } else if (cmd.equals("RANK")) {
                    out.println(makeRanking());
                } else if (cmd.equals("BYE")) {
                    break;
                } else {
                    out.println("ERROR|不支援的命令");
                }
            }
        } catch (IOException e) {
            System.out.println("玩家 #" + player.id + " 連線中斷：" + e.getMessage());
        } finally {
            System.out.println("玩家 #" + player.id + " 離開");
        }
    }

    // 豹子：兩顆骰子相同。豹子勝過非豹子；雙方都是豹子則比點數。
    private static String judge(int p1, int p2, int d1, int d2) {
        boolean playerLeopard = (p1 == p2);
        boolean dealerLeopard = (d1 == d2);

        if (playerLeopard && !dealerLeopard) return "WIN";
        if (!playerLeopard && dealerLeopard) return "LOSE";

        // 兩方都是豹子，或兩方都不是豹子：比較總和即可。
        int playerTotal = p1 + p2;
        int dealerTotal = d1 + d2;
        if (playerTotal > dealerTotal) return "WIN";
        if (playerTotal < dealerTotal) return "LOSE";
        return "TIE";
    }

    private static int roll(Random rnd) {
        return rnd.nextInt(6) + 1; // 1～6
    }

    // 一行文字回傳，避免破壞原本 readLine() 的一問一答協定。
    // 格式：RANK|第一名資料;第二名資料;...
    private static String makeRanking() {
        synchronized (scoreLock) {
            List<PlayerScore> list = new ArrayList<>(scores.values());
            // 勝場多的排前面；同勝場則敗場少的排前面。
            list.sort((a, b) -> {
                if (a.win != b.win) return Integer.compare(b.win, a.win);
                if (a.lose != b.lose) return Integer.compare(a.lose, b.lose);
                return Integer.compare(a.id, b.id);
            });

            StringBuilder result = new StringBuilder("RANK|");
            int rank = 1;
            for (PlayerScore p : list) {
                if (rank > 1) result.append(';');
                result.append(rank).append(". ").append(p.name)
                      .append(" (#").append(p.id).append(")")
                      .append("  勝 ").append(p.win)
                      .append("  敗 ").append(p.lose)
                      .append("  和 ").append(p.tie);
                rank++;
            }
            return result.toString();
        }
    }
}
