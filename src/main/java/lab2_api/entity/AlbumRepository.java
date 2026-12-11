
package lab2_api.entity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AlbumRepository extends JpaRepository<Album, Integer> {

    @Query("""
            SELECT a
            FROM Album a
            WHERE LOWER(a.title) LIKE LOWER(CONCAT('%', :title, '%'))
            """)
    Page<Album> searchByTitle(@Param("title") String title, Pageable pageable);
}
