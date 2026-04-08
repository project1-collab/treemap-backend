package com.terralogic.llm.backend.api.service;

import com.terralogic.llm.backend.api.dto.TreeMapDTO;
import com.terralogic.llm.backend.api.dto.TreeMapResponse;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface TreeMapService {
    
    TreeMapResponse generateTreeMapData(MultipartFile file) throws Exception;

    List<TreeMapDTO> getTreeMapByFileId(String fileId);
}