package com.terralogic.llm.backend.api.dto;

import java.util.List;

public class TreeMapResponse {

    private String fileId;
    private List<TreeMapDTO> data;

    public TreeMapResponse(String fileId, List<TreeMapDTO> data) {
        this.fileId = fileId;
        this.data = data;
    }

    public String getFileId() {
        return fileId;
    }

    public List<TreeMapDTO> getData() {
        return data;
    }
}