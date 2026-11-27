package dataaccess.repository;

import dataaccess.model.AnalysisTask;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryAnalysisTaskRepository
        implements IAnalysisTaskRepository {

    private final Map<UUID, AnalysisTask> tasks =
            new ConcurrentHashMap<>();

    @Override
    public void save(AnalysisTask task) {
        tasks.put(task.getId(), task);
    }

    @Override
    public Optional<AnalysisTask> findById(UUID id) {
        return Optional.ofNullable(tasks.get(id));
    }

    @Override
    public List<AnalysisTask> findAll() {
        return new ArrayList<>(tasks.values());
    }

    @Override
    public void delete(UUID id) {
        tasks.remove(id);
    }
}