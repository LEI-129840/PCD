package iscot.client;

import java.awt.BorderLayout;
import java.util.function.BiFunction;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import iscot.client.gui.SensorControl;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.client.events.RegistrationEvent;
import iscot.client.events.SensorEvent;

public final class SensorWindow {
    private SensorWindow() {}

    public static void launch(String[] args, String title, String icon, String name, String unit,
            double min, double max, double step, double initial,
            BiFunction<Areas, Double, SensorEvent> factory) {

        Areas area = ClientArgs.parseArea(args);
        if (area == null) return;

        System.out.println(new RegistrationEvent(area, Type.SENSOR));

        SwingUtilities.invokeLater(() -> {
            JFrame janela = new JFrame(title + " em " + area);
            janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

            SensorControl control = new SensorControl(icon, name + " - " + area, unit,
                    min, max, step, initial,
                    valor -> {
                        SensorEvent e = factory.apply(area, valor);
                        System.out.println(e);
                    });

            JPanel painel = new JPanel(new BorderLayout());
            painel.add(control, BorderLayout.CENTER);
            janela.setContentPane(painel);
            janela.pack();
            janela.setMinimumSize(janela.getSize());
            janela.setLocationByPlatform(true);
            janela.setVisible(true);
        });
    }
}