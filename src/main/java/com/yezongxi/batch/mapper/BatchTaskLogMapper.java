package com.yezongxi.batch.mapper;

import com.yezongxi.batch.entity.BatchTaskLog;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface BatchTaskLogMapper {
    int insert(BatchTaskLog batchTaskLog);
    List<BatchTaskLog> selectByTaskId(Integer taskId);
}
