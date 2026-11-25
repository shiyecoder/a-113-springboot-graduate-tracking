package com.graduate.mapper;

import com.graduate.entity.GuidanceResource;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface GuidanceResourceMapper {

    List<GuidanceResource> selectAll();

    List<GuidanceResource> selectByCondition(@Param("title") String title, @Param("category") String category);

    GuidanceResource selectById(Long id);

    int insert(GuidanceResource resource);

    int update(GuidanceResource resource);

    int deleteById(Long id);

    int incrementViewCount(Long id);

    int incrementDownloadCount(Long id);
}
