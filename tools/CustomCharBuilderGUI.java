import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Clipboard;

public class CustomCharBuilderGUI {

    private static final int ROWS = 8; // 行数
    private static final int COLS = 5; // 列数
    private static final int CELL_SIZE = 50; // 每个像素单元格的大小

    private static int[][] charData = new int[ROWS][COLS]; // 存储用户点击后的点阵数据

    public static void main(String[] args) {
        // 设置窗口
        JFrame frame = new JFrame("Custom Char Builder");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(COLS * CELL_SIZE + 20, ROWS * CELL_SIZE + 100); // 设置窗口大小
        frame.setLayout(new BorderLayout());

        // 创建面板显示 5x8 点阵
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                for (int i = 0; i < ROWS; i++) {
                    for (int j = 0; j < COLS; j++) {
                        if (charData[i][j] == 1) {
                            g.setColor(Color.BLACK); // 已选中的像素为黑色
                        } else {
                            g.setColor(Color.WHITE); // 未选中的像素为白色
                        }
                        g.fillRect(j * CELL_SIZE, i * CELL_SIZE, CELL_SIZE, CELL_SIZE); // 绘制单元格
                        g.setColor(Color.GRAY);
                        g.drawRect(j * CELL_SIZE, i * CELL_SIZE, CELL_SIZE, CELL_SIZE); // 绘制网格
                    }
                }
            }
        };
        panel.setPreferredSize(new Dimension(COLS * CELL_SIZE, ROWS * CELL_SIZE));
        panel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                // 获取点击位置
                int col = evt.getX() / CELL_SIZE;
                int row = evt.getY() / CELL_SIZE;
                // 切换该位置的像素状态
                if (row >= 0 && row < ROWS && col >= 0 && col < COLS) {
                    charData[row][col] = charData[row][col] == 0 ? 1 : 0;
                    panel.repaint(); // 刷新面板
                }
            }
        });

        // 创建生成按钮
        JButton generateButton = new JButton("Generate Bytes");
        generateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                byte[] bytes = build(charData);
                StringBuilder hexOutput = new StringBuilder();
                for (byte b : bytes) {
                    hexOutput.append(String.format("0x%02X, ", b));
                }
                String data = hexOutput.toString();

                // 将生成的字节数据复制到剪贴板
                StringSelection stringSelection = new StringSelection(data);
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(stringSelection, null);

                // 弹出提示框通知用户
                JOptionPane.showMessageDialog(frame, "Byte data copied to clipboard!", "Clipboard", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        // 将面板和按钮添加到窗口
        frame.add(panel, BorderLayout.CENTER);
        frame.add(generateButton, BorderLayout.SOUTH);

        frame.pack();
        frame.setVisible(true);
    }

    /**
     * 将 8 行、每行 5 位的二进制数字（0/1）转换为 8 字节数组
     */
    public static byte[] build(int[][] rows) {
        byte[] result = new byte[8];

        for (int i = 0; i < 8; i++) {
            int value = 0;
            for (int j = 0; j < 5; j++) {
                value |= (rows[i][j] << (4 - j)); // 高位在左
            }
            result[i] = (byte) (value & 0x1F); // 仅保留低5位
        }

        return result;
    }
}
