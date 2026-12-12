package lab2_api.dto;

public record AlbumQueryRecord(
        Integer albumId,
        String title,
        String artistName,
        Long trackCount
) {
}