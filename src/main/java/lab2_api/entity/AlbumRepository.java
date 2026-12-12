package lab2_api.entity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import lab2_api.dto.AlbumQueryRecord;

public interface AlbumRepository extends JpaRepository<Album, Integer> {

    @Query("""
            SELECT a
            FROM Album a
            WHERE LOWER(a.title) LIKE LOWER(CONCAT('%', :title, '%'))
            """)
    Page<Album> searchByTitle(@Param("title") String title, Pageable pageable);

    @Query(
            value = """
                    SELECT new lab2_api.dto.AlbumQueryRecord(
                        a.albumId,
                        a.title,
                        ar.name,
                        COUNT(t)
                    )
                    FROM Album a
                    JOIN Artist ar ON a.artistId = ar.artistId
                    LEFT JOIN Track t ON t.albumId = a.albumId
                    GROUP BY a.albumId, a.title, ar.name
                    """,
            countQuery = """
                    SELECT COUNT(a)
                    FROM Album a
                    JOIN Artist ar ON a.artistId = ar.artistId
                    """
    )
    Page<AlbumQueryRecord> findAlbumSummaries(Pageable pageable);

    @Query(
            value = """
                    SELECT new lab2_api.dto.AlbumQueryRecord(
                        a.albumId,
                        a.title,
                        ar.name,
                        COUNT(t)
                    )
                    FROM Album a
                    JOIN Artist ar ON a.artistId = ar.artistId
                    LEFT JOIN Track t ON t.albumId = a.albumId
                    WHERE LOWER(ar.name) LIKE LOWER(CONCAT('%', :artistName, '%'))
                    GROUP BY a.albumId, a.title, ar.name
                    """,
            countQuery = """
                    SELECT COUNT(a)
                    FROM Album a
                    JOIN Artist ar ON a.artistId = ar.artistId
                    WHERE LOWER(ar.name) LIKE LOWER(CONCAT('%', :artistName, '%'))
                    """
    )
    Page<AlbumQueryRecord> searchAlbumSummariesByArtistName(
            @Param("artistName") String artistName,
            Pageable pageable);
}