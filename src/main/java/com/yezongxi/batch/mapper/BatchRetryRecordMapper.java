package com.yezongxi.batch.mapper;

import com.yezongxi.batch.entity.BatchRetryRecord;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface BatchRetryRecordMapper {
    int insert(BatchRetryRecord batchRetryRecord);
    List<BatchRetryRecord> selectByTaskId(Integer taskId);
}
