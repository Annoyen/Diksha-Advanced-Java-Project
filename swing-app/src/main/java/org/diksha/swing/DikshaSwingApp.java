package org.diksha.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.net.URI;
import java.net.URL;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

/** Standalone Swing catalog for the Coca-Cola Original and White Monster profiles. */
public final class DikshaSwingApp extends JFrame {
    private static final Color INK = new Color(14, 34, 58);
    private static final Color MUTED = new Color(96, 115, 138);
    private static final Color BLUE = new Color(21, 94, 239);
    private static final Color PAPER = new Color(244, 247, 251);
    private static final Color BORDER = new Color(224, 231, 239);

    private static final String COKE_SOURCE = "https://www.coca-cola.com/in/en/brands/coca-cola/products-coca-cola";
    private static final String MONSTER_SOURCE = "https://www.monsterenergy.com/en-in/energy-drinks/monster-ultra/zero-ultra/";

    private static final List<Product> PRODUCTS = List.of(
        new Product(
            "coke", "Coca-Cola", "Coca-Cola Original", "Carbonated soft drink · India",
            "https://www.coca-cola.com/content/dam/onexp/in/en/home-page-test-img/brands/coca-cola/Coke_234x700.png",
            List.of(
                new Fact("Pack formats", "Cans 180 / 300 / 330 ml; glass 200 / 300 / 330 ml"),
                new Fact("PET sizes", "250, 300, 400, 600, 750, 1,250, 1,500, 1,750, 2,000 and 2,250 ml"),
                new Fact("Nutrition / 100 ml", "44 kcal; carbs 10.9 g; sugars 10.6 g; sodium 8.5 mg"),
                new Fact("Ingredients", "Carbonated water, sugar, acidity regulator (338), caffeine, colour (150d), natural flavours"),
                new Fact("Caffeine", "8.7 mg / 100 g"),
                new Fact("Dietary", "Vegetarian product"),
                new Fact("Pack MRP", "750 ml PET retailer listing: Rs. 40; confirm the physical pack"),
                new Fact("Maker details", "Use the manufacturer / packer declaration printed on the bottle or can")),
            List.of(
                new Pack("300 ml can", "300 ml", "Check printed can"),
                new Pack("750 ml PET bottle", "750 ml", "Retailer-listed MRP Rs. 40")),
            "Official India page gives pack formats, ingredients and nutrition. The Rs. 40 figure is a retailer listing and may vary by market; the printed pack is the source for the scan.",
            COKE_SOURCE),
        new Product(
            "monster", "Monster Energy", "Zero Ultra · White Monster", "Zero-sugar energy drink · India",
            "https://web-assests.monsterenergy.com/mnst/3486f13b-4b9f-4e32-a292-20c197314398.png",
            List.of(
                new Fact("Flavour", "Light, refreshing citrus and lemon"),
                new Fact("Energy", "9 kcal listed on the official India page"),
                new Fact("Total sugars", "0 g listed on the official India page"),
                new Fact("Caffeine", "105 mg listed on the official India page"),
                new Fact("Product type", "Carbonated zero-sugar energy drink"),
                new Fact("300 ml pack", "Project reference MRP Rs. 125; confirm the can"),
                new Fact("500 ml pack", "Project reference MRP Rs. 300; confirm the can"),
                new Fact("Label focus", "Check caffeine, ingredients, caution text and full package declarations")),
            List.of(
                new Pack("300 ml can", "300 ml", "Project reference Rs. 125"),
                new Pack("500 ml can", "500 ml", "Project reference Rs. 300")),
            "Monster product facts come from the official India page. Pack quantities and MRPs are the values supplied for this project; verify them on the physical can.",
            MONSTER_SOURCE)
    );

    private final JPanel productList = new JPanel();
    private final JPanel detail = new JPanel(new BorderLayout(20, 20));
    private final JPanel factsPanel = new JPanel();
    private final JLabel productTitle = new JLabel();
    private final JLabel productSubtitle = new JLabel();
    private final JLabel packInfo = new JLabel();
    private final JLabel productNote = wrappedLabel("", MUTED, 11);
    private final ProductPhoto productPhoto = new ProductPhoto();
    private final JComboBox<Pack> packPicker = new JComboBox<>();
    private final JTextField search = new JTextField();
    private Product selected;

    private DikshaSwingApp() {
        super("Diksha | Indian Beverage Catalog");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 680));
        setSize(1180, 790);
        setLocationRelativeTo(null);
        getContentPane().setBackground(PAPER);
        setLayout(new BorderLayout());
        add(buildHeader(), BorderLayout.NORTH);
        add(buildWorkspace(), BorderLayout.CENTER);
        showProduct(PRODUCTS.get(0));
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 8));
        header.setBackground(INK);
        header.setBorder(new EmptyBorder(22, 28, 22, 28));
        JLabel brand = new JLabel("DIKSHA");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("SansSerif", Font.BOLD, 18));
        JLabel title = new JLabel("Indian beverage reference catalog");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 25));
        JLabel subtitle = new JLabel("Advanced Java project · Swing desktop app · Coca-Cola Original and White Monster");
        subtitle.setForeground(new Color(194, 208, 225));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(brand);
        titles.add(Box.createVerticalStrut(8));
        titles.add(title);
        titles.add(Box.createVerticalStrut(4));
        titles.add(subtitle);
        header.add(titles, BorderLayout.WEST);
        JLabel badge = new JLabel("PRODUCT REFERENCE · INDIA");
        badge.setForeground(new Color(209, 222, 239));
        badge.setFont(new Font("SansSerif", Font.BOLD, 10));
        badge.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(74, 97, 125)), new EmptyBorder(9, 12, 9, 12)));
        header.add(badge, BorderLayout.EAST);
        return header;
    }

    private JSplitPane buildWorkspace() {
        JPanel left = new JPanel(new BorderLayout(0, 12));
        left.setBackground(PAPER);
        left.setBorder(new EmptyBorder(20, 20, 20, 12));
        JLabel browse = sectionLabel("BROWSE PRODUCTS");
        left.add(browse, BorderLayout.NORTH);
        JPanel catalog = new JPanel(new BorderLayout(0, 12));
        catalog.setOpaque(false);
        search.setFont(new Font("SansSerif", Font.PLAIN, 13));
        search.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), new EmptyBorder(10, 11, 10, 11)));
        search.setToolTipText("Search by brand or product");
        search.addActionListener(this::filterProducts);
        search.getDocument().addDocumentListener(new SimpleDocumentListener(this::filterProducts));
        catalog.add(search, BorderLayout.NORTH);
        productList.setOpaque(false);
        productList.setLayout(new BoxLayout(productList, BoxLayout.Y_AXIS));
        catalog.add(productList, BorderLayout.CENTER);
        left.add(catalog, BorderLayout.CENTER);
        refreshProductList("");

        detail.setBackground(Color.WHITE);
        detail.setBorder(new EmptyBorder(26, 26, 26, 26));
        detail.add(buildDetailContent(), BorderLayout.CENTER);
        JScrollPane detailScroll = new JScrollPane(detail);
        detailScroll.setBorder(BorderFactory.createEmptyBorder(18, 8, 18, 20));
        detailScroll.getViewport().setBackground(PAPER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, detailScroll);
        split.setBorder(null);
        split.setDividerLocation(300);
        split.setResizeWeight(0);
        split.setContinuousLayout(true);
        return split;
    }

    private JPanel buildDetailContent() {
        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JPanel titleRow = new JPanel();
        titleRow.setOpaque(false);
        titleRow.setLayout(new BoxLayout(titleRow, BoxLayout.Y_AXIS));
        productSubtitle.setForeground(MUTED);
        productSubtitle.setFont(new Font("SansSerif", Font.BOLD, 11));
        productTitle.setForeground(INK);
        productTitle.setFont(new Font("SansSerif", Font.BOLD, 27));
        titleRow.add(productSubtitle);
        titleRow.add(Box.createVerticalStrut(7));
        titleRow.add(productTitle);
        content.add(titleRow);
        content.add(Box.createVerticalStrut(20));

        JPanel hero = new JPanel(new BorderLayout(22, 0));
        hero.setOpaque(false);
        productPhoto.setPreferredSize(new Dimension(230, 300));
        hero.add(productPhoto, BorderLayout.WEST);
        JPanel packPanel = new JPanel();
        packPanel.setOpaque(false);
        packPanel.setLayout(new BoxLayout(packPanel, BoxLayout.Y_AXIS));
        packPanel.add(sectionLabel("PACK REFERENCE"));
        packPanel.add(Box.createVerticalStrut(12));
        packPicker.setFont(new Font("SansSerif", Font.PLAIN, 13));
        packPicker.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        packPicker.addActionListener(event -> updatePackInfo());
        packPanel.add(packPicker);
        packPanel.add(Box.createVerticalStrut(12));
        packInfo.setForeground(INK);
        packInfo.setFont(new Font("SansSerif", Font.BOLD, 14));
        packPanel.add(packInfo);
        packPanel.add(Box.createVerticalStrut(16));
        JLabel packNote = wrappedLabel("MRP is package- and location-specific. Treat reference values as a guide and verify the number printed on the physical can or bottle.", MUTED, 12);
        packPanel.add(packNote);
        hero.add(packPanel, BorderLayout.CENTER);
        content.add(hero);
        content.add(Box.createVerticalStrut(22));

        JLabel factsTitle = sectionLabel("PRODUCT INFORMATION");
        content.add(factsTitle);
        content.add(Box.createVerticalStrut(10));
        factsPanel.setBackground(new Color(248, 250, 253));
        factsPanel.setBorder(new EmptyBorder(7, 14, 7, 14));
        factsPanel.setLayout(new BoxLayout(factsPanel, BoxLayout.Y_AXIS));
        content.add(factsPanel);

        JPanel sourceRow = new JPanel(new BorderLayout(12, 12));
        sourceRow.setOpaque(false);
        sourceRow.setBorder(new EmptyBorder(18, 0, 0, 0));
        JButton sourceButton = new JButton("Open official product source ↗");
        sourceButton.setForeground(BLUE);
        sourceButton.setBackground(Color.WHITE);
        sourceButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        sourceButton.addActionListener(event -> openSource());
        sourceRow.add(sourceButton, BorderLayout.WEST);
        sourceRow.add(productNote, BorderLayout.CENTER);
        content.add(sourceRow);
        return content;
    }

    private void showProduct(Product product) {
        selected = product;
        productSubtitle.setText(product.brand().toUpperCase() + "  ·  " + product.category().toUpperCase());
        productTitle.setText(product.name());
        productNote.setText("<html><div style='width:360px'>" + product.note() + " Reference facts do not prove the declarations on a specific package.</div></html>");
        packPicker.removeAllItems();
        product.packs().forEach(packPicker::addItem);
        updatePackInfo();
        productPhoto.load(product.imageUrl(), product.id());

        factsPanel.removeAll();
        for (Fact fact : product.facts()) {
            JPanel row = new JPanel(new BorderLayout(16, 4));
            row.setOpaque(false);
            row.setBorder(new EmptyBorder(10, 0, 10, 0));
            JLabel key = new JLabel(fact.label());
            key.setForeground(MUTED);
            key.setFont(new Font("SansSerif", Font.BOLD, 11));
            JLabel value = wrappedLabel(fact.value(), INK, 12);
            value.setHorizontalAlignment(SwingConstants.RIGHT);
            row.add(key, BorderLayout.WEST);
            row.add(value, BorderLayout.CENTER);
            factsPanel.add(row);
            factsPanel.add(new javax.swing.JSeparator());
        }
        factsPanel.add(Box.createVerticalStrut(4));
        factsPanel.revalidate();
        factsPanel.repaint();
        detail.revalidate();
        detail.repaint();
        refreshProductList(search.getText());
    }

    private void updatePackInfo() {
        Pack pack = (Pack) packPicker.getSelectedItem();
        if (pack != null) packInfo.setText("Net quantity: " + pack.quantity() + "  ·  " + pack.mrp());
    }

    private void refreshProductList(String query) {
        productList.removeAll();
        String needle = query == null ? "" : query.trim().toLowerCase();
        for (Product product : PRODUCTS) {
            if (!product.name().toLowerCase().contains(needle) && !product.brand().toLowerCase().contains(needle)) continue;
            JButton button = new JButton("<html><b>" + product.brand() + "</b><br><span style='font-size:10px'>" + product.name() + "</span></html>");
            button.setHorizontalAlignment(SwingConstants.LEFT);
            button.setFont(new Font("SansSerif", Font.PLAIN, 13));
            button.setBackground(selected != null && selected.id().equals(product.id()) ? new Color(232, 240, 255) : Color.WHITE);
            button.setForeground(INK);
            button.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), new EmptyBorder(13, 12, 13, 12)));
            button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
            button.setAlignmentX(LEFT_ALIGNMENT);
            button.addActionListener(event -> showProduct(product));
            productList.add(button);
            productList.add(Box.createVerticalStrut(9));
        }
        productList.revalidate();
        productList.repaint();
    }

    private void filterProducts(ActionEvent ignored) { refreshProductList(search.getText()); }
    private void filterProducts() { refreshProductList(search.getText()); }

    private void openSource() {
        if (selected == null || !Desktop.isDesktopSupported()) return;
        try { Desktop.getDesktop().browse(URI.create(selected.sourceUrl())); }
        catch (Exception exception) { packInfo.setText("Could not open source: " + exception.getMessage()); }
    }

    private static JLabel sectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(new Color(105, 124, 148));
        label.setFont(new Font("SansSerif", Font.BOLD, 10));
        return label;
    }

    private static JLabel wrappedLabel(String text, Color color, int size) {
        JLabel label = new JLabel("<html><div style='width:330px'>" + text + "</div></html>");
        label.setForeground(color);
        label.setFont(new Font("SansSerif", Font.PLAIN, size));
        return label;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) { }
            new DikshaSwingApp().setVisible(true);
        });
    }

    private record Fact(String label, String value) { }
    private record Pack(String label, String quantity, String mrp) {
        @Override public String toString() { return label; }
    }
    private record Product(String id, String brand, String name, String category, String imageUrl,
                           List<Fact> facts, List<Pack> packs, String note, String sourceUrl) { }

    private static final class ProductPhoto extends JPanel {
        private BufferedImage image;
        private String productId = "";

        ProductPhoto() {
            setBackground(new Color(248, 250, 253));
            setBorder(BorderFactory.createLineBorder(BORDER));
        }

        void load(String url, String id) {
            productId = id;
            image = null;
            repaint();
            new SwingWorker<BufferedImage, Void>() {
                @Override protected BufferedImage doInBackground() throws Exception {
                    URL source = URI.create(url).toURL();
                    java.net.URLConnection connection = source.openConnection();
                    connection.setConnectTimeout(5000);
                    connection.setReadTimeout(7000);
                    return ImageIO.read(connection.getInputStream());
                }
                @Override protected void done() {
                    try { if (productId.equals(id)) image = get(); }
                    catch (Exception ignored) { image = null; }
                    repaint();
                }
            }.execute();
        }

        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (image != null) {
                double scale = Math.min((getWidth() - 26.0) / image.getWidth(), (getHeight() - 26.0) / image.getHeight());
                int width = Math.max(1, (int) (image.getWidth() * scale));
                int height = Math.max(1, (int) (image.getHeight() * scale));
                g.drawImage(image, (getWidth() - width) / 2, (getHeight() - height) / 2, width, height, null);
            } else {
                int canWidth = 90, canHeight = 220;
                int x = (getWidth() - canWidth) / 2, y = (getHeight() - canHeight) / 2;
                Color accent = "coke".equals(productId) ? new Color(220, 40, 35) : new Color(122, 175, 43);
                g.setColor(new Color(215, 223, 233));
                g.fillRoundRect(x, y, canWidth, canHeight, 22, 22);
                g.setColor(Color.WHITE);
                g.fillRoundRect(x + 6, y + 6, canWidth - 12, canHeight - 12, 16, 16);
                g.setColor(accent);
                g.fillRoundRect(x + 8, y + 70, canWidth - 16, 76, 10, 10);
                g.setColor(Color.WHITE);
                g.setFont(new Font("SansSerif", Font.BOLD, 11));
                String brand = "coke".equals(productId) ? "Coca-Cola" : "MONSTER";
                int brandWidth = g.getFontMetrics().stringWidth(brand);
                g.drawString(brand, x + (canWidth - brandWidth) / 2, y + 111);
                g.setColor(MUTED);
                g.setFont(new Font("SansSerif", Font.PLAIN, 11));
                String caption = "Reference image unavailable";
                int captionWidth = g.getFontMetrics().stringWidth(caption);
                g.drawString(caption, (getWidth() - captionWidth) / 2, y + canHeight + 20);
            }
            g.dispose();
        }
    }

    private static final class SimpleDocumentListener implements javax.swing.event.DocumentListener {
        private final Runnable action;
        SimpleDocumentListener(Runnable action) { this.action = action; }
        @Override public void insertUpdate(javax.swing.event.DocumentEvent event) { action.run(); }
        @Override public void removeUpdate(javax.swing.event.DocumentEvent event) { action.run(); }
        @Override public void changedUpdate(javax.swing.event.DocumentEvent event) { action.run(); }
    }
}
