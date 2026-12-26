package com.example.intlhub.mapper;

import com.example.intlhub.entity.SeniorCandidate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

// AI-assisted: SQL for finding senior students. All values are bound with #{} (no string concatenation).
@Mapper
public interface SeniorMapper {

    // A senior matches when one of his or her interest tags is in tagNames. Most matching tags first,
    // then seniors from the same city as the post, then the oldest account. tagNames must not be empty.
    @Select("<script>"
            + "SELECT u.id AS id, u.username AS username, u.nationality AS nationality, u.city AS city, "
            + "COUNT(DISTINCT t.id) AS match_count, "
            + "GROUP_CONCAT(DISTINCT t.name ORDER BY t.name SEPARATOR ',') AS matched_tags "
            + "FROM user u JOIN user_tag ut ON ut.user_id = u.id JOIN tag t ON t.id = ut.tag_id "
            + "WHERE u.is_senior = 1 AND u.id &lt;&gt; #{excludeUserId} AND t.name IN "
            + "<foreach collection='tagNames' item='name' open='(' separator=',' close=')'>#{name}</foreach> "
            + "GROUP BY u.id, u.username, u.nationality, u.city "
            + "ORDER BY match_count DESC, (u.city = #{city}) DESC, u.id ASC "
            + "LIMIT #{limit}"
            + "</script>")
    List<SeniorCandidate> findSeniors(@Param("tagNames") List<String> tagNames,
                                      @Param("excludeUserId") Long excludeUserId,
                                      @Param("city") String city,
                                      @Param("limit") int limit);
}
