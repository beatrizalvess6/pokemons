package battle;

import external_memory.Storage;
import moves.Move;
import moves.MultiplierTable;
import pokemon.Pokemon;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class BattleScreen {
    // battle screen images
    private static final String BACKGROUND = Storage.getBackgroundFile();
    private static final String POISON = Storage.getPoisonIcon();
    private static final String WEAKEN = Storage.getWeakenIcon();
    private static final String PARALYSIS = Storage.getParalysisIcon();
    private static final String INFO = Storage.getInfoIcon();

    private static final int WIDTH = 1280;
    private static final int HEIGHT = 720;

    // attack animation: the projectile flies for FLIGHT_MS, then the impact lasts IMPACT_MS
    private static final int FLIGHT_MS = 450;
    private static final int IMPACT_MS = 300;
    // healing effect: how long the green sparks last
    private static final int HEAL_MS = 1200;

    // The name banners are already painted in the background. These numbers say where they are,
    // so the text can be drawn on top.
    private static final Rectangle USER_BANNER = new Rectangle(100, 55, 355, 90);
    private static final int USER_TEXT_X = 180, USER_LEVEL_X = 110;
    private static final Rectangle ENEMY_BANNER = new Rectangle(850, 55, 405, 90);
    private static final int ENEMY_TEXT_X = 1100, ENEMY_LEVEL_X = 1176;
    private static final int ROW1_Y = 82;    // name line
    private static final int ROW2_Y = 121;   // "HP: x/y" line
    private static final int LEVEL_Y = 100;  // center of the level circle

    private final SingleBattle battle;
    private final JFrame frame = new JFrame("Battle");
    private final NameBox userBox = new NameBox(USER_BANNER, USER_TEXT_X, USER_LEVEL_X, false);
    private final NameBox enemyBox = new NameBox(ENEMY_BANNER, ENEMY_TEXT_X, ENEMY_LEVEL_X, true);
    private final SpritePanel userSprite = new SpritePanel();
    private final SpritePanel enemySprite = new SpritePanel();
    private final EffectLayer effectLayer = new EffectLayer();
    private final JPanel userStatus = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
    private final JPanel enemyStatus = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 0));
    private final JLabel messageLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel roundLabel = new JLabel("", SwingConstants.CENTER);
    private final JPanel movePanel = new JPanel(new GridLayout(0, 3, 8, 8));
    private final JPanel fallbackPanel = new JPanel(new BorderLayout());

    private final Map<String, ImageIcon> typeIcons = new HashMap<>(); // loaded once per type

    private volatile boolean waitingForUser = false;
    private volatile CompletableFuture<Move> pendingMove;
    private volatile boolean closed = false; // true once the window is gone
    private final Runnable onClose;

    public BattleScreen(SingleBattle battle, Runnable onClose) {
        this.battle = battle;
        this.onClose = onClose; // what happens after the window is closed
        if (SwingUtilities.isEventDispatchThread()) {
            buildWindow();
        } else {
            try {
                SwingUtilities.invokeAndWait(this::buildWindow);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    // window
    private void buildWindow() {
        BackgroundPanel root = new BackgroundPanel(BACKGROUND);
        root.setLayout(null);
        root.setPreferredSize(new Dimension(WIDTH, HEIGHT));

        // sprites are set once here. refresh() never touches them, otherwise the gif restarts
        // the user's pokemon uses the mirrored file, the Pokemon object itself is not changed
        userSprite.setSprite(Storage.getMirroredPath(battle.getUserPok().getName()));
        enemySprite.setSprite(Storage.getSpritePath(battle.getEnemyPok().getName()));

        userSprite.setBounds(150, 170, 340, 330);
        enemySprite.setBounds(760, 170, 440, 330);
        root.add(userSprite);
        root.add(enemySprite);

        userStatus.setOpaque(false);
        enemyStatus.setOpaque(false);
        userStatus.setBounds(USER_BANNER.x, 150, 400, 46);
        enemyStatus.setBounds(ENEMY_BANNER.x, 150, 400, 46);
        root.add(userStatus);
        root.add(enemyStatus);
        root.add(userBox);
        root.add(enemyBox);

        // round number, between the two banners at the top
        roundLabel.setOpaque(false);                       // just the text, no box
        roundLabel.setForeground(new Color(74, 42, 30));
        roundLabel.setFont(new Font("SansSerif", Font.BOLD, 26));
        roundLabel.setBounds(WIDTH / 2 - 95, 75, 190, 50);
        root.add(roundLabel);

        messageLabel.setOpaque(true);
        messageLabel.setBackground(new Color(255, 249, 228, 225));
        messageLabel.setBorder(new LineBorder(new Color(94, 66, 42), 3, true));
        messageLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        messageLabel.setBounds(300, 535, 680, 60);
        messageLabel.setVisible(false);
        root.add(messageLabel);

        // move grid
        movePanel.setOpaque(false);
        movePanel.setBounds(220, 604, 840, 100);
        root.add(movePanel);

        // fallback is outside of the grid if the pokemon already has 6 moves
        fallbackPanel.setOpaque(false);
        fallbackPanel.setBounds(20, 604, 190, 46);   // same top and row height as the first row of the grid
        root.add(fallbackPanel);

        // info icon at the bottom
        JButton info = new JButton(new ImageIcon(new ImageIcon(INFO).getImage()
                .getScaledInstance(40, 40, Image.SCALE_SMOOTH)));
        info.setBorderPainted(false);
        info.setContentAreaFilled(false);
        info.setFocusPainted(false);
        info.setToolTipText("Type multipliers");
        info.setBounds(WIDTH - 40 - 24, HEIGHT - 40 - 40, 44, 44);
        info.addActionListener(ev -> showMultiplierTable());
        root.add(info);

        // attack effects are drawn on a transparent layer above everything else
        effectLayer.setBounds(0, 0, WIDTH, HEIGHT);
        root.add(effectLayer);
        root.setComponentZOrder(effectLayer, 0);

        frame.setContentPane(root);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setResizable(false);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            // runs for the X button and for frame.dispose() at the end of the battle
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                closed = true;
                CompletableFuture<Move> f = pendingMove;
                if (f != null) f.cancel(true); // frees the battle thread
                if (onClose != null) onClose.run(); // shows the menu again and refreshes the balance
            }
        });
        frame.setVisible(true);
        refresh();
    }

    // Redraws everything
    public void refresh() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::refresh);
            return;
        }
        if (closed) return; // window was closed
        Pokemon user = battle.getUserPok();
        Pokemon enemy = battle.getEnemyPok();
        roundLabel.setText("Round " + Math.max(1, battle.getRound()));

        userBox.update(user);
        enemyBox.update(enemy);
        showStatus(userStatus, user, false);
        showStatus(enemyStatus, enemy, true);

        showMessage(battle.getLast_message());
        showMoveButtons(user);
    }

    private void showStatus(JPanel panel, Pokemon p, boolean typeOnRight) {
        // if the pokemon has a status effect active it appears under the name box
        panel.removeAll();
        JLabel typeBadge = typeBadge(p.getTypeName());
        if (!typeOnRight && typeBadge != null) panel.add(typeBadge);

        // status icons
        if (p.getPoisonRounds() > 0) panel.add(new StatusBadge(POISON, p.getPoisonRounds()));
        if (p.getParalysisRounds() > 0) panel.add(new StatusBadge(PARALYSIS, p.getParalysisRounds()));
        if (p.getWeakenRounds() > 0) panel.add(new StatusBadge(WEAKEN, p.getWeakenRounds()));

        if (typeOnRight && typeBadge != null) panel.add(typeBadge);
        panel.revalidate();
        panel.repaint();
    }

    private void showMessage(String msg) {
        // shows the last message
        if (msg == null || msg.isEmpty()) {
            messageLabel.setVisible(false); // when the battle starts there is no message
            return;
        }
        messageLabel.setText("<html><div style='text-align:center'>" + msg.replace("\n", "<br>") + "</div></html>");
        messageLabel.setVisible(true);
    }

    private void showMoveButtons(Pokemon user) {
        // shows the user pokemon's moves
        movePanel.removeAll();
        fallbackPanel.removeAll();
        boolean fallbackOnLeft = user.getMoves().length >= 6;   // 6 moves fill the 2x3 grid

        for (Move m : user.getMoves()) {
            movePanel.add(moveButton(m, waitingForUser && m.getCurrentPP() > 0, true));
        }
        if (user.checkFallback()) {
            if (fallbackOnLeft) {
                fallbackPanel.add(moveButton(user.getFallback(), waitingForUser, false), BorderLayout.CENTER);
            } else {
                movePanel.add(moveButton(user.getFallback(), waitingForUser, false));
            }
        }
        movePanel.revalidate();
        movePanel.repaint();
        fallbackPanel.revalidate();
        fallbackPanel.repaint();
    }

    // the pokemon's type icon
    private JLabel typeBadge(String type) {
        ImageIcon icon = typeIcon(type);
        if (icon == null) return null;
        JLabel label = new JLabel(icon, SwingConstants.CENTER);
        label.setPreferredSize(new Dimension(44, 44)); // same size as the status badges
        String t = type.trim();
        label.setToolTipText(t.substring(0, 1).toUpperCase() + t.substring(1).toLowerCase());
        return label;
    }

    // icon for fire/water/grass/ground/rock
    // null for anything else ("")
    private ImageIcon typeIcon(String type) {
        if (type == null) return null;
        String key = type.trim().toLowerCase();
        if (!(key.equals("fire") || key.equals("water") || key.equals("grass")
                || key.equals("ground") || key.equals("rock"))) {
            return null;
        }
        return typeIcons.computeIfAbsent(key, k -> new ImageIcon(
                new ImageIcon(Storage.getTypeIcon(k)).getImage().getScaledInstance(36, 36, Image.SCALE_SMOOTH)));
    }

    private JButton moveButton(Move m, boolean enabled, boolean showPP) {
        // each move button has its name and its PP
        String text = "<html><center>" + m.getName() + (showPP ? "<br>PP: " + m.getCurrentPP() : "") + "</center></html>";
        ImageIcon icon = showPP ? typeIcon(m.getType()) : null;

        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (icon != null) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    if (!isEnabled()) {
                        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
                    }
                    icon.paintIcon(this, g2, 8, (getHeight() - icon.getIconHeight()) / 2);
                    g2.dispose();
                }
            }
        };
        b.setFont(new Font("SansSerif", Font.BOLD, 14));
        b.setEnabled(enabled);
        b.setFocusPainted(false);
        b.addActionListener(ev -> chooseMove(m));
        return b;
    }

    public Move askMove() {
        // user input called from battle, waits for user to click a button,
        // swing thread keeps running so window stays responsive
        if (closed) throw new CancellationException(); // window is gone, stop the battle thread
        CompletableFuture<Move> f = new CompletableFuture<>();
        pendingMove = f;
        waitingForUser = true;
        refresh();
        return f.join(); // throws CancellationException if the window is closed while waiting
    }

    private void chooseMove(Move m) {
        // user chooses the move, then screen refreshes
        // returns the chosen move
        CompletableFuture<Move> f = pendingMove;
        if (f == null || !waitingForUser) return;
        waitingForUser = false; // buttons become gray while the move is applied
        refresh();
        f.complete(m);
    }

    // Small pause (battle thread) so the user can read the message
    public void pause(int millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // attack animation called from battle, a projectile in the color of the move's type flies
    // from the attacker to the target, then screen refreshes
    public void playAttackEffect(boolean fromUser, String type) {
        if (closed) return;
        CountDownLatch done = new CountDownLatch(1);
        SwingUtilities.invokeLater(() -> startEffect(fromUser, type, done));
        try {
            done.await(3, TimeUnit.SECONDS);       // safety timeout
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void startEffect(boolean fromUser, String type, CountDownLatch done) {
        // begins the attack effect
        if (closed) {
            done.countDown();
            return;
        }
        // define who is the attacker and who is the target
        SpritePanel attacker = fromUser ? userSprite : enemySprite;
        SpritePanel target = fromUser ? enemySprite : userSprite;
        Point2D.Double from = spriteCenter(attacker);
        Point2D.Double to = spriteCenter(target);
        Point base = target.getLocation(); // to put the target back after the shake
        long start = System.nanoTime();
        effectLayer.begin(effectColor(type), typeIcon(type));

        javax.swing.Timer timer = new javax.swing.Timer(15, null);
        timer.addActionListener(ev -> {
            long elapsed = (System.nanoTime() - start) / 1_000_000L;
            if (closed || elapsed >= FLIGHT_MS + IMPACT_MS) {
                timer.stop();
                target.setLocation(base);
                effectLayer.end();
                done.countDown();
                return;
            }
            if (elapsed < FLIGHT_MS) {
                double f = elapsed / (double) FLIGHT_MS;
                double t = f * f; // speeds up like a thrown object
                double x = from.x + (to.x - from.x) * t;
                double y = from.y + (to.y - from.y) * t - 70 * Math.sin(Math.PI * f); // small arch
                effectLayer.fly(x, y);
            } else {
                double t = (elapsed - FLIGHT_MS) / (double) IMPACT_MS;
                effectLayer.impact(to.x, to.y, t);
                int dx = (int) Math.round(Math.sin(t * 40) * 10 * (1 - t)); // shake that fades out
                target.setLocation(base.x + dx, base.y);
            }
        });
        timer.start();
    }

    // healing effect called from battle, green sparks flutter around the healed pokemon
    public void playHealingEffect(boolean forUser) {
        if (closed) return;
        CountDownLatch done = new CountDownLatch(1);
        SwingUtilities.invokeLater(() -> startHealEffect(forUser, done));
        try {
            done.await(3, TimeUnit.SECONDS); // safety timeout
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void startHealEffect(boolean forUser, CountDownLatch done) {
        // begins the heal effect
        if (closed) {
            done.countDown();
            return;
        }
        SpritePanel panel = forUser ? userSprite : enemySprite;
        Point2D.Double c = spriteCenter(panel);
        double r = Math.min(panel.getWidth(), panel.getHeight()) * 0.35; // size of the area around the pokemon

        Color[] greens = {new Color(110, 235, 120), new Color(170, 255, 160), new Color(60, 200, 90), new Color(220, 255, 210)};
        java.util.Random rnd = new java.util.Random();
        ArrayList<Spark> sparks = new ArrayList<>();
        for (int i = 0; i < 26; i++) {
            Spark sp = new Spark();
            sp.x0 = c.x + (rnd.nextDouble() * 2 - 1) * r; // start around the body
            sp.y0 = c.y + (rnd.nextDouble() * 2 - 1) * r * 0.6 + r * 0.3;
            sp.rise = 70 + rnd.nextDouble() * 80; // how far it floats up
            sp.amp = 8 + rnd.nextDouble() * 14; // side to side flutter
            sp.freq = 1.2 + rnd.nextDouble() * 1.3;
            sp.phase = rnd.nextDouble() * 2 * Math.PI;
            sp.delay = rnd.nextDouble() * 0.45; // sparks appear one after another
            sp.life = 0.35 + rnd.nextDouble() * 0.2;
            sp.size = 5 + rnd.nextDouble() * 6;
            sp.color = greens[rnd.nextInt(greens.length)];
            sparks.add(sp);
        }
        effectLayer.beginHeal(c, r * 1.3, sparks);

        long start = System.nanoTime();
        javax.swing.Timer timer = new javax.swing.Timer(15, null);
        timer.addActionListener(ev -> {
            double t = (System.nanoTime() - start) / 1_000_000.0 / HEAL_MS;
            if (closed || t >= 1) {
                timer.stop();
                effectLayer.end();
                done.countDown();
                return;
            }
            effectLayer.heal(t);
        });
        timer.start();
    }

    // roughly the middle of the pokemon (the feet are at the bottom of the panel)
    private static Point2D.Double spriteCenter(JComponent panel) {
        return new Point2D.Double(panel.getX() + panel.getWidth() / 2.0, panel.getY() + panel.getHeight() * 0.6);
    }

    private static Color effectColor(String type) {
        String key = type == null ? "" : type.trim().toLowerCase();
        switch (key) {
            case "fire":   return new Color(255, 120, 40);
            case "water":  return new Color(60, 140, 230);
            case "grass":  return new Color(80, 180, 70);
            case "ground": return new Color(170, 120, 60);
            case "rock":   return new Color(130, 130, 150);
            default:       return new Color(255, 236, 160);   // neutral (fallback / status)
        }
    }

    // Shows the winner and closes the window (the menu comes back through onClose)
    public void showResult(String text) {
        if (closed) return;
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(frame, text, "Battle over", JOptionPane.INFORMATION_MESSAGE);
            frame.dispose();
        });
    }

    // multiplier table
    private void showMultiplierTable() {
        String[] types = MultiplierTable.getTypes();
        double[][] v = MultiplierTable.getMultipliers();

        String[] header = new String[types.length + 1];
        header[0] = "Atk/Def";
        System.arraycopy(types, 0, header, 1, types.length);
        Object[][] rows = new Object[types.length][types.length + 1];
        for (int i = 0; i < types.length; i++) {
            rows[i][0] = types[i];
            for (int j = 0; j < types.length; j++) rows[i][j + 1] = "x" + v[i][j];
        }
        JTable table = new JTable(rows, header) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        table.setRowHeight(28);

        // center all data cells
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        table.setDefaultRenderer(Object.class, center);

        JOptionPane.showMessageDialog(frame, new JScrollPane(table), "Type multipliers", JOptionPane.PLAIN_MESSAGE);
    }


    // Draws the background scaled to the panel
    private static class BackgroundPanel extends JPanel {
        private final Image img;

        BackgroundPanel(String path) {
            this.img = new ImageIcon(path).getImage();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.drawImage(img, 0, 0, getWidth(), getHeight(), this);
        }
    }

    // Shows a sprite, scaled to fit, centered horizontally with the feet at the bottom of the panel
    private static class SpritePanel extends JComponent {
        private Image sprite;

        SpritePanel() {
            setOpaque(false);
        }

        void setSprite(String path) {
            this.sprite = new ImageIcon(path).getImage();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (sprite == null) return;
            int iw = sprite.getWidth(this), ih = sprite.getHeight(this);
            if (iw <= 0 || ih <= 0) return;
            double scale = Math.min((double) getWidth() / iw, (double) getHeight() / ih);
            int w = (int) (iw * scale), h = (int) (ih * scale);
            int x = (getWidth() - w) / 2;
            int y = getHeight() - h;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(sprite, x, y, w, h, this); // 'this' as observer keeps the gif animating
            g2.dispose();
        }
    }

    // Transparent layer on top of the whole window where the attack effect is drawn
    private static class EffectLayer extends JComponent {
        private final ArrayList<Point2D.Double> trail = new ArrayList<>();
        private Point2D.Double head; // projectile position while it flies
        private Point2D.Double impactAt; // where it hit
        private double impactT = -1; // 0 to 1 progress of the impact, -1 = no impact yet
        private Color color = Color.WHITE;
        private ImageIcon icon;

        // healing sparks
        private final ArrayList<Spark> sparks = new ArrayList<>();
        private Point2D.Double healAt;
        private double healRadius;
        private double healT = -1; // 0 to 1 progress of the healing effect, -1 = not healing

        EffectLayer() {
            setOpaque(false);
            setVisible(false);
        }

        @Override
        public boolean contains(int x, int y) {
            return false; // never blocks clicks on the buttons below
        }

        void begin(Color c, ImageIcon i) {
            color = c;
            icon = i;
            trail.clear();
            head = null;
            impactAt = null;
            impactT = -1;
            sparks.clear();
            healT = -1;
            setVisible(true);
        }

        void beginHeal(Point2D.Double center, double radius, ArrayList<Spark> list) {
            begin(color, null);
            healAt = center;
            healRadius = radius;
            sparks.addAll(list);
            healT = 0;
            repaint();
        }

        void heal(double t) {
            healT = t;
            repaint();
        }

        void fly(double x, double y) {
            head = new Point2D.Double(x, y);
            trail.add(head);
            if (trail.size() > 9) trail.remove(0);
            repaint();
        }

        void impact(double x, double y, double t) {
            head = null;
            trail.clear();
            impactAt = new Point2D.Double(x, y);
            impactT = t;
            repaint();
        }

        void end() {
            head = null;
            trail.clear();
            impactAt = null;
            impactT = -1;
            sparks.clear();
            healT = -1;
            setVisible(false);
        }

        private static Color alpha(Color c, int a) {
            return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, a)));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // fading trail behind the projectile
            int n = trail.size();
            for (int i = 0; i < n; i++) {
                double k = (i + 1) / (double) n;
                int r = (int) (6 + 12 * k);
                Point2D.Double p = trail.get(i);
                g2.setColor(alpha(color, (int) (20 + 110 * k)));
                g2.fillOval((int) (p.x - r), (int) (p.y - r), 2 * r, 2 * r);
            }

            // the projectile: glow + type icon (or just a yellow orb if the type has no icon)
            if (head != null) {
                int x = (int) head.x, y = (int) head.y;
                g2.setColor(alpha(color, 90));
                g2.fillOval(x - 30, y - 30, 60, 60);
                if (icon != null) {
                    icon.paintIcon(this, g2, x - icon.getIconWidth() / 2, y - icon.getIconHeight() / 2);
                } else {
                    g2.setColor(color);
                    g2.fillOval(x - 16, y - 16, 32, 32);
                    g2.setColor(Color.WHITE);
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawOval(x - 16, y - 16, 32, 32);
                }
            }

            // impact: white flash, expanding ring and sparks
            if (impactT >= 0 && impactAt != null) {
                double t = Math.min(1, impactT);
                double fade = 1 - t;
                int cx = (int) impactAt.x, cy = (int) impactAt.y;
                int r = (int) (20 + 80 * t);

                int flash = (int) (40 * fade) + 4;
                g2.setColor(alpha(Color.WHITE, (int) (170 * fade)));
                g2.fillOval(cx - flash, cy - flash, 2 * flash, 2 * flash);

                g2.setStroke(new BasicStroke((float) (2 + 8 * fade), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(alpha(color, (int) (230 * fade)));
                g2.drawOval(cx - r, cy - r, 2 * r, 2 * r);

                for (int k = 0; k < 8; k++) {
                    double a = k * Math.PI / 4 + 0.3;
                    double r1 = r * 0.55, r2 = r + 12;
                    g2.drawLine((int) (cx + Math.cos(a) * r1), (int) (cy + Math.sin(a) * r1),
                            (int) (cx + Math.cos(a) * r2), (int) (cy + Math.sin(a) * r2));
                }
            }
            // healing: soft green glow + fluttering sparkles that float up and fade
            if (healT >= 0 && healAt != null) {
                double pulse = Math.sin(Math.PI * Math.min(1, healT));
                Color glow = new Color(120, 240, 130);
                float rad = (float) healRadius;
                g2.setPaint(new RadialGradientPaint(new Point2D.Double(healAt.x, healAt.y), rad,
                        new float[]{0f, 1f}, new Color[]{alpha(glow, (int) (95 * pulse)), alpha(glow, 0)}));
                g2.fillOval((int) (healAt.x - rad), (int) (healAt.y - rad), (int) (2 * rad), (int) (2 * rad));

                for (Spark sp : sparks) {
                    double p = (healT - sp.delay) / sp.life;
                    if (p < 0 || p > 1) continue;
                    double fade = Math.sin(Math.PI * p);
                    double x = sp.x0 + Math.sin(p * 2 * Math.PI * sp.freq + sp.phase) * sp.amp;
                    double y = sp.y0 - sp.rise * p;
                    double sz = sp.size * (0.6 + 0.4 * fade);
                    double w = sz * 0.28;
                    int[] xs = {(int) x, (int) (x + w), (int) (x + sz), (int) (x + w), (int) x, (int) (x - w), (int) (x - sz), (int) (x - w)};
                    int[] ys = {(int) (y - sz), (int) (y - w), (int) y, (int) (y + w), (int) (y + sz), (int) (y + w), (int) y, (int) (y - w)};
                    g2.setColor(alpha(sp.color, (int) (235 * fade)));
                    g2.fillPolygon(xs, ys, 8);                      // 4-point sparkle
                    g2.setColor(alpha(Color.WHITE, (int) (200 * fade)));
                    int core = (int) Math.max(2, sz * 0.35);
                    g2.fillOval((int) x - core / 2, (int) y - core / 2, core, core);
                }
            }
            g2.dispose();
        }
    }

    // one healing sparkle
    private static class Spark {
        double x0, y0, rise, amp, freq, phase, delay, life, size;
        Color color;
    }

    // Draws the text (name, "HP: x/y", level) on top of the banners that are part of the background
    private static class NameBox extends JComponent {
        private final int textX;     // relative to this component (left edge, or right edge if alignRight)
        private final int levelX;
        private final boolean alignRight;
        private String name = "";
        private int hp, maxHp, level;

        NameBox(Rectangle area, int textAbsX, int levelAbsX, boolean alignRight) {
            this.alignRight = alignRight;
            setBounds(area);
            this.textX = textAbsX - area.x;
            this.levelX = levelAbsX - area.x;
            setOpaque(false);
        }

        void update(Pokemon p) {
            name = p.getName();
            hp = Math.max(0, p.getHP());
            maxHp = p.getMaxHP();
            level = p.getLevel();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Color brown = new Color(74, 42, 30);

            g2.setColor(brown);
            g2.setFont(new Font("SansSerif", Font.BOLD, 24));
            drawText(g2, name, textX, ROW1_Y - getY(), alignRight ? RIGHT : LEFT);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 20));
            drawText(g2, "HP: " + hp + "/" + maxHp, textX, ROW2_Y - getY(), alignRight ? RIGHT : LEFT);

            g2.setFont(new Font("SansSerif", Font.BOLD, 30));
            g2.setColor(Color.WHITE);
            drawText(g2, String.valueOf(level), levelX, LEVEL_Y - getY(), CENTER);
            g2.dispose();
        }

        private static final int LEFT = 0, CENTER = 1, RIGHT = 2;

        // Draws text with (x, cy) as the left, center or right point (see 'align') and vertical center
        private static void drawText(Graphics2D g2, String s, int x, int cy, int align) {
            FontMetrics fm = g2.getFontMetrics();
            int tx = x;
            if (align == CENTER) tx = x - fm.stringWidth(s) / 2;
            else if (align == RIGHT) tx = x - fm.stringWidth(s);
            int ty = cy + (fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(s, tx, ty);
        }
    }

    // Status icon with a small circle showing how many rounds are left
    private static class StatusBadge extends JComponent {
        private final Image icon;
        private final int rounds;

        StatusBadge(String path, int rounds) {
            this.icon = new ImageIcon(path).getImage();
            this.rounds = rounds;
            setPreferredSize(new Dimension(44, 44));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(icon, 0, 0, 40, 40, this);

            g2.setColor(new Color(60, 40, 30));
            g2.fillOval(24, 24, 20, 20);
            g2.setColor(Color.WHITE);
            g2.drawOval(24, 24, 20, 20);
            g2.setFont(new Font("SansSerif", Font.BOLD, 13));
            FontMetrics fm = g2.getFontMetrics();
            String s = String.valueOf(rounds);
            g2.drawString(s, 34 - fm.stringWidth(s) / 2, 34 + (fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }

    public boolean isClosed(){
        return closed;
    }
}