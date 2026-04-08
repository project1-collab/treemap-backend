package com.terralogic.llm.backend.api.repository;


import com.terralogic.llm.backend.api.dto.TreeMapDTO;
import com.terralogic.llm.backend.api.model.TreeMap;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TreeMapRepository extends MongoRepository<TreeMap, String> {
	
	List<TreeMapDTO> getTreeMapByFileId(String fileId);
    List<TreeMap> findByFileId(String fileId);

}