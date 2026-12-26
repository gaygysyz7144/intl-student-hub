package com.example.intlhub.mapper;

import com.example.intlhub.entity.PostReport;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

// AI-assisted: SQL for the post_report table. All values are bound with #{}.
@Mapper
public interface PostReportMapper {

    String VIEW = "SELECT r.*, p.title AS post_title, p.status AS post_status, "
            + "a.username AS post_author_name, u.username AS reporter_name "
            + "FROM post_report r JOIN post p ON p.id = r.post_id "
            + "JOIN user a ON a.id = p.user_id JOIN user u ON u.id = r.reporter_id ";

    @Insert("INSERT INTO post_report(post_id, reporter_id, reason) VALUES(#{postId}, #{reporterId}, #{reason})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(PostReport report);

    @Select("SELECT COUNT(*) FROM post_report WHERE post_id = #{postId} AND reporter_id = #{reporterId}")
    long countByPostAndReporter(@Param("postId") Long postId, @Param("reporterId") Long reporterId);

    @Select(VIEW + "WHERE r.id = #{id}")
    PostReport findById(@Param("id") Long id);

    // Oldest first, so reports do not wait forever.
    @Select(VIEW + "WHERE r.status = #{status} ORDER BY r.created_at ASC, r.id ASC LIMIT #{size} OFFSET #{offset}")
    List<PostReport> findByStatus(@Param("status") String status,
                                  @Param("size") int size,
                                  @Param("offset") int offset);

    @Select("SELECT COUNT(*) FROM post_report WHERE status = #{status}")
    long countByStatus(@Param("status") String status);

    // Only an OPEN report can be handled, so a decision is never overwritten.
    @Update("UPDATE post_report SET status = #{status} WHERE id = #{id} AND status = 'OPEN'")
    int resolve(@Param("id") Long id, @Param("status") String status);

    @Update("UPDATE post_report SET status = 'ACTIONED' WHERE post_id = #{postId} AND status = 'OPEN'")
    int resolveOpenForPost(@Param("postId") Long postId);
}
