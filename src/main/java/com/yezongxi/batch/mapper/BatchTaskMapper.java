package com.yezongxi.batch.mapper;

import com.yezongxi.batch.entity.BatchTask;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface BatchTaskMapper {
    int insert(BatchTask batchTask);
    int updateById(BatchTask batchTask);
    BatchTask selectById(Integer id);
    List<BatchTask> selectByStatus(@Param("status") String status);
    List<BatchTask> selectFailedTasks();
    List<BatchTask> selectRetryableTasks();
}
