package app;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.concurrent.TimeUnit;

public class PneumoniaApp {

    private static final Color BG_MAIN = new Color(14, 16, 21);         
    private static final Color BG_CARD = new Color(24, 28, 36);         
    private static final Color BORDER_COLOR = new Color(50, 56, 70);    
    private static final Color TEXT_MAIN = new Color(240, 244, 248);  
    private static final Color TEXT_MUTED = new Color(140, 150, 170);   
    private static final Color ACCENT_BLUE = new Color(0, 108, 230);   
    private static final Color ACCENT_HOVER = new Color(20, 130, 255);  
    private static final Color COLOR_RED = new Color(255, 75, 75);      
    private static final Color COLOR_GREEN = new Color(46, 213, 115);   

    
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 28);
    private static final Font FONT_TEXT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_RESULT = new Font("Segoe UI", Font.BOLD, 20);

    public static void main(String[] args) {
        
        JFrame frame = new JFrame("AI Chest X-Ray Analysis");
        frame.setSize(850, 850);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(BG_MAIN);
        frame.setLayout(new BorderLayout());

        
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(BG_MAIN);
        headerPanel.setBorder(new EmptyBorder(35, 0, 15, 0));

        JLabel titleLabel = new JLabel("Diagnostic Imaging AI");
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(TEXT_MAIN);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subLabel = new JLabel("Pneumonia Detection Engine (ResNet-18)");
        subLabel.setFont(FONT_TEXT);
        subLabel.setForeground(TEXT_MUTED);
        subLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(10));
        headerPanel.add(subLabel);
        frame.add(headerPanel, BorderLayout.NORTH);

        
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(BG_MAIN);

        JPanel imageCard = new JPanel(new BorderLayout());
        imageCard.setBackground(BG_CARD);
        imageCard.setPreferredSize(new Dimension(500, 500));
        imageCard.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 2, true), 
                new EmptyBorder(10, 10, 10, 10)
        ));

        JLabel imagePreview = new JLabel("<html><center><b>No Scan Selected</b><br><br><span style='color:gray; font-weight:normal;'>Click 'Load Image' to select an X-Ray</span></center></html>", SwingConstants.CENTER);
        imagePreview.setFont(FONT_TEXT);
        imagePreview.setForeground(TEXT_MAIN);
        imageCard.add(imagePreview, BorderLayout.CENTER);

        centerPanel.add(imageCard);
        frame.add(centerPanel, BorderLayout.CENTER);

        
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setBackground(BG_MAIN);
        bottomPanel.setBorder(new EmptyBorder(15, 0, 40, 0));

        
        JLabel statusLabel = new JLabel("System Ready");
        statusLabel.setFont(FONT_RESULT);
        statusLabel.setForeground(TEXT_MUTED);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        
        JProgressBar progress = new JProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);
        progress.setMaximumSize(new Dimension(450, 4));
        progress.setForeground(ACCENT_BLUE);
        progress.setBackground(BG_CARD);
        progress.setBorderPainted(false);
        progress.setAlignmentX(Component.CENTER_ALIGNMENT);

        
        JButton uploadBtn = new JButton("LOAD IMAGE & ANALYZE");
        uploadBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        uploadBtn.setForeground(Color.WHITE);
        uploadBtn.setBackground(ACCENT_BLUE);
        uploadBtn.setFocusPainted(false);
        uploadBtn.setBorderPainted(false); 
        uploadBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        uploadBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        uploadBtn.setMaximumSize(new Dimension(300, 55));
        uploadBtn.setPreferredSize(new Dimension(300, 55));

        uploadBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { if (uploadBtn.isEnabled()) uploadBtn.setBackground(ACCENT_HOVER); }
            public void mouseExited(MouseEvent e) { if (uploadBtn.isEnabled()) uploadBtn.setBackground(ACCENT_BLUE); }
        });

        uploadBtn.addActionListener(e -> {
            FileDialog fd = new FileDialog(frame, "Select Chest X-Ray", FileDialog.LOAD);
            fd.setFile("*.*");
            fd.setVisible(true);

            if (fd.getFile() != null) {
                String path = fd.getDirectory() + fd.getFile();
                File selectedFile = new File(path);

                try {
                    BufferedImage originalImage = ImageIO.read(selectedFile);
                    
                    if (originalImage == null) {
                        imagePreview.setIcon(null);
                        imagePreview.setText("<html><center>Image format not visually supported by Java.<br><b style='color:#006ce6;'>AI is still analyzing the file...</b></center></html>");
                    } else {
                        Image scaledImg = getScaledImage(originalImage, 480, 480);
                        imagePreview.setIcon(new ImageIcon(scaledImg));
                        imagePreview.setText(""); 
                    }
                    
                    imageCard.revalidate();
                    imageCard.repaint();

                } catch (Exception ex) {
                    imagePreview.setText("Error loading image visual.");
                }

                statusLabel.setText("Processing Neural Network...");
                statusLabel.setForeground(ACCENT_BLUE);
                uploadBtn.setEnabled(false);
                uploadBtn.setBackground(BORDER_COLOR);
                progress.setVisible(true);

                runAI(path, statusLabel, uploadBtn, progress);
            }
        });

        bottomPanel.add(statusLabel);
        bottomPanel.add(Box.createVerticalStrut(15));
        bottomPanel.add(progress);
        bottomPanel.add(Box.createVerticalStrut(20));
        bottomPanel.add(uploadBtn);

        frame.add(bottomPanel, BorderLayout.SOUTH);
        frame.setVisible(true);
    }

    private static Image getScaledImage(Image srcImg, int w, int h) {
        int originalWidth = srcImg.getWidth(null);
        int originalHeight = srcImg.getHeight(null);
        
        double ratio = Math.min((double) w / originalWidth, (double) h / originalHeight);
        
        int newW = (int) (originalWidth * ratio);
        int newH = (int) (originalHeight * ratio);

        return srcImg.getScaledInstance(newW, newH, Image.SCALE_FAST);
    }

    private static void runAI(String path, JLabel statusLabel, JButton uploadBtn, JProgressBar progress) {
        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            private Process process = null;

            @Override
            protected String doInBackground() throws Exception {
                Thread.sleep(300); 
                
                try {
                    ProcessBuilder pb = new ProcessBuilder("python", "predict_cli.py", path);
                    pb.redirectErrorStream(true);
                    process = pb.start();

                    String finalOutput = "";
                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            finalOutput = line;
                        }
                    }
                    if (!process.waitFor(60, TimeUnit.SECONDS)) {
                        process.destroyForcibly();
                        return "ERROR|AI Engine Timed Out";
                    }
                    return finalOutput;

                } finally {
                    if (process != null && process.isAlive()) {
                        process.destroyForcibly(); 
                    }
                }
            }

            @Override
            protected void done() {
                progress.setVisible(false);
                uploadBtn.setEnabled(true);
                uploadBtn.setBackground(ACCENT_BLUE);

                try {
                    String result = get();
                    if (result != null && result.contains("|")) {
                        String[] parts = result.split("\\|");
                        String diag = parts[0].trim();
                        String conf = parts[1].trim();

                        if (diag.equals("PNEUMONIA")) {
                            statusLabel.setText("POSITIVE: PNEUMONIA (" + conf + "%)");
                            statusLabel.setForeground(COLOR_RED);
                        } else if (diag.equals("NORMAL")) {
                            statusLabel.setText("NEGATIVE: NORMAL (" + conf + "%)");
                            statusLabel.setForeground(COLOR_GREEN);
                        } else {
                            statusLabel.setText("System Error: " + conf);
                            statusLabel.setForeground(COLOR_RED);
                        }
                    } else {
                        statusLabel.setText("Error: Unexpected AI Output");
                        statusLabel.setForeground(COLOR_RED);
                    }
                } catch (Exception e) {
                    statusLabel.setText("Critical System Failure");
                    statusLabel.setForeground(COLOR_RED);
                }
            }
        };
        worker.execute();
    }
}