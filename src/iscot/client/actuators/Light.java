package iscot.client.actuators;

import iscot.client.ClientArgs;
import iscot.client.gui.LightIcon;
import iscot.enums.Areas;
import iscot.client.events.OrderEvent.AreaLightingOrderEvent;
import iscot.client.ActuatorWindow;
import iscot.client.events.Event;

public class Light extends ActuatorWindow {
    private final LightIcon icon;

    public Light(Areas area) { this(area, new LightIcon()); }

    private Light(Areas area, LightIcon icon) {
        super(area, "Luz", icon);
        this.icon = icon;
        setInfo("Desligada");
    }

    @Override
    protected void handle(Event e) {
        if (e instanceof AreaLightingOrderEvent o) {
            if (o.isOn()) {
                icon.setIntensidade(o.getIntensity());
                icon.setLigada(true);
                setInfo("Ligada - intensidade " + o.getIntensity() + "%");
                register("Lâmpada ligada (" + o.getIntensity() + "%)");
            } else {
                icon.setLigada(false);
                setInfo("Desligada");
                register("Lâmpada desligada");
            }
        }
    }

    public static void main(String[] args) {
        Areas area = ClientArgs.parseArea(args);
        if (area == null) return;
        Light luz = new Light(area);
        luz.show();
        luz.playDemo(3000,
                new AreaLightingOrderEvent(area, true, 80),
                new AreaLightingOrderEvent(area, true, 30),
                new AreaLightingOrderEvent(area, false, 0));
    }
}