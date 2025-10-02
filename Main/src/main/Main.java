
package main;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class Main extends JFrame {
    private DrawingPanel drawingPanel;
    private Color currentColor = Color.BLACK;
    private int currentStroke = 2;
    private String currentShape = "Linia";

    public Main() {
        setTitle("Program do rysowania");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        drawingPanel = new DrawingPanel();
        add(drawingPanel, BorderLayout.CENTER);

        JMenuBar menuBar = new JMenuBar();

        JMenu shapeMenu = new JMenu("Figury");
        JMenuItem lineItem = new JMenuItem("Linia");
        JMenuItem rectItem = new JMenuItem("Prostokąt");
        JMenuItem circleItem = new JMenuItem("Okrąg");
        JMenuItem polyItem = new JMenuItem("Wielokąt");
        shapeMenu.add(lineItem);
        shapeMenu.add(rectItem);
        shapeMenu.add(circleItem);
        shapeMenu.add(polyItem);

        JMenu optionsMenu = new JMenu("Opcje");
        JMenuItem colorItem = new JMenuItem("Kolor");
        JMenuItem strokeItem = new JMenuItem("Grubość");
        JMenuItem clearItem = new JMenuItem("Wyczyść");
        optionsMenu.add(colorItem);
        optionsMenu.add(strokeItem);
        optionsMenu.add(clearItem);

        JMenu fileMenu = new JMenu("Plik");
        JMenuItem saveItem = new JMenuItem("Zapisz obraz");
        JMenuItem loadItem = new JMenuItem("Wczytaj obraz");
        fileMenu.add(saveItem);
        fileMenu.add(loadItem);

        menuBar.add(shapeMenu);
        menuBar.add(optionsMenu);
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);

        lineItem.addActionListener(e -> currentShape = "Linia");
        rectItem.addActionListener(e -> currentShape = "Prostokąt");
        circleItem.addActionListener(e -> currentShape = "Okrąg");
        polyItem.addActionListener(e -> currentShape = "Wielokąt");

        colorItem.addActionListener(e -> {
            Color c = JColorChooser.showDialog(this, "Wybierz kolor", currentColor);
            if (c != null) currentColor = c;
        });

        strokeItem.addActionListener(e -> {
            String s = JOptionPane.showInputDialog(this, "Podaj grubość linii:", currentStroke);
            if (s != null) {
                try {
                    currentStroke = Integer.parseInt(s);
                } catch (Exception ignored) {}
            }
        });

        clearItem.addActionListener(e -> drawingPanel.clear());

        saveItem.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    ImageIO.write(drawingPanel.getImage(), "png", new File(fc.getSelectedFile() + ".png"));
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        loadItem.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    BufferedImage img = ImageIO.read(fc.getSelectedFile());
                    drawingPanel.drawImage(img);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        drawingPanel.setShapeProvider(() -> new ShapeConfig(currentShape, currentColor, currentStroke));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}

class ShapeConfig {
    String type;
    Color color;
    int stroke;

    ShapeConfig(String t, Color c, int s) {
        type = t;
        color = c;
        stroke = s;
    }
}

class DrawingPanel extends JPanel {
    private BufferedImage canvas;
    private Point startPoint;
    private ShapeConfig currentConfig;
    private Runnable repaintAction;
    private ShapeProvider shapeProvider;

    public DrawingPanel() {
        setBackground(Color.WHITE);
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                startPoint = e.getPoint();
            }

            public void mouseReleased(MouseEvent e) {
                if (canvas == null) createCanvas();
                Graphics2D g2 = canvas.createGraphics();
                g2.setColor(currentConfig.color);
                g2.setStroke(new BasicStroke(currentConfig.stroke));
                int x = Math.min(startPoint.x, e.getX());
                int y = Math.min(startPoint.y, e.getY());
                int w = Math.abs(startPoint.x - e.getX());
                int h = Math.abs(startPoint.y - e.getY());

                switch (currentConfig.type) {
                    case "Linia" -> g2.drawLine(startPoint.x, startPoint.y, e.getX(), e.getY());
                    case "Prostokąt" -> g2.drawRect(x, y, w, h);
                    case "Okrąg" -> g2.drawOval(x, y, w, h);
                    case "Wielokąt" -> g2.drawPolygon(new int[]{startPoint.x, e.getX(), (startPoint.x + e.getX()) / 2},
                                                      new int[]{startPoint.y, e.getY(), startPoint.y - Math.abs(e.getY() - startPoint.y)},
                                                      3);
                }
                g2.dispose();
                repaint();
            }
        });
    }

    private void createCanvas() {
        canvas = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = canvas.createGraphics();
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (canvas == null) createCanvas();
        g.drawImage(canvas, 0, 0, null);
    }

    public void clear() {
        createCanvas();
        repaint();
    }

    public BufferedImage getImage() {
        return canvas;
    }

    public void drawImage(BufferedImage img) {
        if (canvas == null) createCanvas();
        Graphics2D g2 = canvas.createGraphics();
        g2.drawImage(img, 0, 0, getWidth(), getHeight(), null);
        g2.dispose();
        repaint();
    }

    public void setShapeProvider(ShapeProvider provider) {
        this.shapeProvider = provider;
    }

    public void addNotify() {
        super.addNotify();
        repaintAction = () -> currentConfig = shapeProvider.getConfig();
        Timer t = new Timer(100, e -> repaintAction.run());
        t.start();
    }
}

interface ShapeProvider {
    ShapeConfig getConfig();
}
