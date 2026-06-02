package com.smarthome.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.smarthome.adapter.AirConditionerAdapter;
import com.smarthome.adapter.CameraAdapter;
import com.smarthome.adapter.LampAdapter;
import com.smarthome.command.SmartHomeController;
import com.smarthome.devices.HikvisionCamera;
import com.smarthome.devices.PhilipsHueLamp;
import com.smarthome.devices.ToshibaAirConditioner;
import com.smarthome.facade.SmartHomeFacade;

/**
 * Modern, minimalist Swing front-end for the Smart Home Control Center.
 *
 * It does NOT reimplement any logic: it wires the same Adapters, the same
 * {@link SmartHomeController} (Command invoker) and the same
 * {@link SmartHomeFacade} that the console {@code Main} uses. The window is just
 * a third "client" sitting on top of the pattern core — which is exactly the
 * extensibility that Adapter + Command + Facade are meant to give you.
 */
public class SmartHomeApp extends JFrame {

    private final SmartHomeController controller = new SmartHomeController();
    private final List<DeviceCard> cards = new ArrayList<>();
    private final LogPanel log = new LogPanel();
    private FlatButton undoBtn;
    private FlatButton redoBtn;

    public SmartHomeApp() {
        super("Smart Home");

        // ---- subsystem (vendor devices) wrapped by Adapters ----
        LampAdapter lamp = new LampAdapter("Living Room Lamp", new PhilipsHueLamp("Living Room"));
        AirConditionerAdapter ac = new AirConditionerAdapter("Bedroom A/C", new ToshibaAirConditioner("Bedroom"));
        CameraAdapter camera = new CameraAdapter("Front Door Cam", new HikvisionCamera("Front Door"));
        SmartHomeFacade home = new SmartHomeFacade(lamp, ac, camera, controller);

        Runnable refresh = this::refreshAll;
        cards.add(new LampCard(lamp, controller, refresh));
        cards.add(new AcCard(ac, controller, refresh));
        cards.add(new CameraCard(camera, controller, refresh));

        // mirror every System.out line into the Activity panel
        PrintStream console = System.out;
        System.setOut(new PrintStream(log.tee(console), true));

        getContentPane().setBackground(Theme.BG);
        setLayout(new BorderLayout());
        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
        add(buildFooter(home), BorderLayout.SOUTH);

        refreshAll();
        System.out.println("Smart Home ready — tap a control or pick a scene.");

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(940, 620));
        setSize(1060, 700);
        setLocationRelativeTo(null);
    }

    private JComponent buildHeader() {
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Smart Home");
        title.setFont(Theme.H1);
        title.setForeground(Theme.TEXT);
        title.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        JLabel sub = new JLabel("IoT Control Center");
        sub.setFont(Theme.SMALL);
        sub.setForeground(Theme.TEXT_DIM);
        sub.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        left.add(title);
        left.add(Box.createVerticalStrut(2));
        left.add(sub);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(22, 26, 4, 26));
        header.add(left, BorderLayout.WEST);
        return header;
    }

    private JComponent buildBody() {
        JPanel column = new JPanel(new GridBagLayout());
        column.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.NORTH;
        int row = 0;
        for (DeviceCard card : cards) {
            gc.gridy = row++;
            gc.insets = new Insets(0, 0, 2, 0);
            column.add(card, gc);
        }
        gc.gridy = row;
        gc.weighty = 1;
        gc.fill = GridBagConstraints.BOTH;
        JPanel filler = new JPanel();
        filler.setOpaque(false);
        column.add(filler, gc);

        log.setPreferredSize(new Dimension(350, 10));

        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(6, 18, 6, 18));
        body.add(column, BorderLayout.CENTER);
        body.add(log, BorderLayout.EAST);
        return body;
    }

    private JComponent buildFooter(SmartHomeFacade home) {
        JPanel scenes = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        scenes.setOpaque(false);
        scenes.add(sceneButton("Arrive Home", home::arriveHome));
        scenes.add(sceneButton("Leave Home", home::leaveHome));
        scenes.add(sceneButton("Movie Night", home::movieNight));
        scenes.add(sceneButton("Good Night", home::goodNight));

        undoBtn = new FlatButton("Undo", FlatButton.Kind.GHOST)
                .onClick(() -> {
                    controller.undoLast();
                    refreshAll();
                });
        redoBtn = new FlatButton("Redo", FlatButton.Kind.GHOST)
                .onClick(() -> {
                    controller.redoLast();
                    refreshAll();
                });
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(undoBtn);
        actions.add(redoBtn);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(6, 26, 20, 26));
        footer.add(scenes, BorderLayout.WEST);
        footer.add(actions, BorderLayout.EAST);
        return footer;
    }

    private FlatButton sceneButton(String label, Runnable sceneAction) {
        return new FlatButton(label, FlatButton.Kind.PRIMARY)
                .onClick(() -> {
                    sceneAction.run();
                    refreshAll();
                });
    }

    private void refreshAll() {
        for (DeviceCard card : cards) {
            card.refresh();
        }
        undoBtn.setEnabledFlat(controller.canUndo());
        redoBtn.setEnabledFlat(controller.canRedo());
    }

    public static void main(String[] args) {
        System.setProperty("apple.awt.application.appearance", "system");
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // fall back to default L&F; our widgets are custom-painted anyway
        }
        SwingUtilities.invokeLater(() -> new SmartHomeApp().setVisible(true));
    }
}
