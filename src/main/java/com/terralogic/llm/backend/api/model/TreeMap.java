package com.terralogic.llm.backend.api.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "heatmap_data")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TreeMap {

    @Id
    private String id;

    private String fileId;
    private String name;
    private double value;
    private String colorRGB;

    public TreeMap(String fileId, String name, double value, String colorRGB) {
        this.fileId = fileId;
        this.name = name;
        this.value = value;
        this.colorRGB = colorRGB;
    }

	public String getFileId() {
		return fileId;
	}

	public void setFileId(String fileId) {
		this.fileId = fileId;
	}

	public String getColorRGB() {
		return colorRGB;
	}

	public void setColorRGB(String colorRGB) {
		this.colorRGB = colorRGB;
	}

	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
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

    
    
}