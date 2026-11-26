package iscot.client;

import java.awt.BorderLayout;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import iscot.client.gui.ComponentState;
import iscot.enums.Areas;
import iscot.client.events.Event;

public abstract class ActuatorWindow {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    protected final Areas area;
    private final String title;
    private final JLabel infoLabel = new JLabel(" ", SwingConstants.CENTER);
    private final JTextArea historyArea = new JTextArea(8, 28);
    private final List<String> history = new ArrayList<>();
    private final ComponentState icon;

    protected ActuatorWindow(Areas area, String title, ComponentState icon) {
        this.area = area;
        this.title = title;
        this.icon = icon;
        historyArea.setEditable(false);
    }

    protected abstract void handle(Event e);

    public final void receive(Event e) {
        if (e.getArea() != area) return;
        System.out.println("[" + title + "/" + area + "] recebeu " + e);
        try {
            handle(e);
        } catch (IllegalArgumentException ex) {
            register("Ordem invalida ignorada (" + ex.getMessage() + ")");
        }
    }

    protected final void register(String action) {
        String line = action + " - " + LocalTime.now().format(TIME);
        synchronized (history) {
            history.add(line);
        }
        System.out.println("[" + title + "/" + area + "] " + line);
        SwingUtilities.invokeLater(() -> historyArea.append(line + "\n"));
    }

    public List<String> getHistory() {
        synchronized (history) {
            return new ArrayList<>(history);
        }
    }

    protected final void setInfo(String text) {
        SwingUtilities.invokeLater(() -> infoLabel.setText(text));
    }

    public void show() {
        SwingUtilities.invokeLater(() -> {
            JFrame janela = new JFrame(title + " em " + area);
            janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

            JPanel topo = new JPanel(new BorderLayout());
            topo.add(icon, BorderLayout.CENTER);
            topo.add(infoLabel, BorderLayout.SOUTH);

            JScrollPane scroll = new JScrollPane(historyArea);
            scroll.setBorder(BorderFactory.createTitledBorder("Histórico de ações"));

            JPanel painel = new JPanel(new BorderLayout(5, 5));
            painel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
            painel.add(topo, BorderLayout.CENTER);
            painel.add(scroll, BorderLayout.SOUTH);

            janela.setContentPane(painel);
            janela.pack();
            janela.setMinimumSize(janela.getSize());
            janela.setLocationByPlatform(true);
            janela.setVisible(true);
        });
    }

    /** Fase 3: simula a chegada de eventos, um a cada delayMs. */
    public void playDemo(long delayMs, Event... events) {
        Thread t = new Thread(() -> {
            try {
                for (Event e : events) {
                    Thread.sleep(delayMs);
                    receive(e);
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }, "demo-" + title);
        t.setDaemon(true);
        t.start();
    }
}