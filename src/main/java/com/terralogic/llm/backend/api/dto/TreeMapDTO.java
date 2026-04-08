package com.terralogic.llm.backend.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Data Transfer Object for HeatMap data.
 * Standard Java POIO (Plain Old Java Object) to ensure 
 * compatibility across all IDEs and Maven builds.
 */
public class TreeMapDTO {

    @JsonProperty("name")
    private String name;

    @JsonProperty("value")
    private double value;

    @JsonProperty("colorRGB")
    private String colorRGB;

    public TreeMapDTO() {
    }

    public TreeMapDTO(String name, double value, String colorRGB) {
        this.name = name;
        this.value = value;
        this.colorRGB = colorRGB;
    }


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    public String getColorRGB() {
        return colorRGB;
    }

    public void setColorRGB(String colorRGB) {
        this.colorRGB = colorRGB;
    }

}