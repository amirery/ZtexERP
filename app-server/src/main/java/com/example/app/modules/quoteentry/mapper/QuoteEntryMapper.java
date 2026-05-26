package com.example.app.modules.quoteentry.mapper;

import com.example.app.modules.quoteentry.dto.QuoteEntryQueryRequest;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface QuoteEntryMapper {

    Map<String, Object> findHeaderById(@Param("id") Integer id);

    Map<String, Object> findHeaderByQuoteNo(@Param("quoteNo") String quoteNo);

    String findMaxQuoteNoByPrefix(@Param("prefix") String prefix);

    long count(@Param("query") QuoteEntryQueryRequest query);

    List<Map<String, Object>> findHeaderPage(@Param("query") QuoteEntryQueryRequest query,
                                             @Param("offset") int offset,
                                             @Param("pageSize") int pageSize);

    List<Map<String, Object>> findExpandedPage(@Param("query") QuoteEntryQueryRequest query,
                                               @Param("offset") int offset,
                                               @Param("pageSize") int pageSize);

    List<Map<String, Object>> findExpandedList(@Param("query") QuoteEntryQueryRequest query);

    List<Map<String, Object>> findDetailsByQuoteNo(@Param("quoteNo") String quoteNo);

    int insertHeader(@Param("entity") Map<String, Object> entity);

    int updateHeaderById(@Param("id") Integer id, @Param("entity") Map<String, Object> entity);

    int deleteHeaderById(@Param("id") Integer id);

    int deleteDetailsByQuoteNo(@Param("quoteNo") String quoteNo);

    int insertDetail(@Param("entity") Map<String, Object> entity);
}
