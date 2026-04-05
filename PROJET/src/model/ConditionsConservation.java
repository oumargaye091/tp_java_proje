package model;

import exception.ValidationException;

public class ConditionsConservation {
    private double temperatureMin;
    private double temperatureMax;
    private double humiditeMin;
    private double humiditeMax;

    public ConditionsConservation(double temperatureMin, double temperatureMax, double humiditeMin, double humiditeMax) {
        setTemperatureMin(temperatureMin);
        setTemperatureMax(temperatureMax);
        setHumiditeMin(humiditeMin);
        setHumiditeMax(humiditeMax);
        validerBornes();
    }

    public double getTemperatureMin() {
        return temperatureMin;
    }

    public void setTemperatureMin(double temperatureMin) {
        this.temperatureMin = temperatureMin;
    }

    public double getTemperatureMax() {
        return temperatureMax;
    }

    public void setTemperatureMax(double temperatureMax) {
        this.temperatureMax = temperatureMax;
    }

    public double getHumiditeMin() {
        return humiditeMin;
    }

    public void setHumiditeMin(double humiditeMin) {
        this.humiditeMin = humiditeMin;
    }

    public double getHumiditeMax() {
        return humiditeMax;
    }

    public void setHumiditeMax(double humiditeMax) {
        this.humiditeMax = humiditeMax;
    }

    public boolean estCompatible(double temperature, double humidite) {
        return temperature >= temperatureMin
                && temperature <= temperatureMax
                && humidite >= humiditeMin
                && humidite <= humiditeMax;
    }

    private void validerBornes() {
        if (temperatureMin > temperatureMax || humiditeMin > humiditeMax) {
            throw new ValidationException("Les bornes de conservation sont invalides.");
        }
    }

    @Override
    public String toString() {
        return "ConditionsConservation{" +
                "temperatureMin=" + temperatureMin +
                ", temperatureMax=" + temperatureMax +
                ", humiditeMin=" + humiditeMin +
                ", humiditeMax=" + humiditeMax +
                '}';
    }
}
