package com.tms.dao;

import com.tms.model.Learner;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface IEduConnectRepository {
    int create(EntityTable table, Map<String, Object> values);
    Optional<Map<String, Object>> find(EntityTable table, int id);
    List<Map<String, Object>> findAll(EntityTable table);
    boolean update(EntityTable table, int id, Map<String, Object> values);
    boolean delete(EntityTable table, int id);
    Optional<Learner> findLearnerById(int id);
}
