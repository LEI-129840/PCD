package iscot.client.events.OrderEvent;

import iscot.client.events.HighLevelOrderEvent;
import iscot.enums.AirConditioningMode;
import iscot.enums.Areas;

public class AreaTemperatureOrderEvent extends HighLevelOrderEvent {
    private static final long serialVersionUID = 1L;
    private final AirConditioningMode mode;
    private final double targetTemperature; // 16-30 (relevante em Frio/Aquecimento)

    public AreaTemperatureOrderEvent(Areas area, AirConditioningMode mode, double targetTemperature) {
        super(area);
        this.mode = mode;
        this.targetTemperature = targetTemperature;
    }

    public AirConditioningMode getMode() { return mode; }
    public double getTargetTemperature() { return targetTemperature; }

    @Override
    protected String details() { return "modo=" + mode + ", alvo=" + targetTemperature + " ºC"; }
}