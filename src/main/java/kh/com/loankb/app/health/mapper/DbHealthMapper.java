package kh.com.loankb.app.health.mapper;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DbHealthMapper {

    /** Implemented in mapper/DbHealthMapper.xml */
    Integer ping();

    String currentSchema();
}
