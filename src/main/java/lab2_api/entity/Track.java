package lab2_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "track")
public class Track {

    @Id
    @Column(name = "track_id")
    private Integer trackId;

    @Column(name = "album_id")
    private Integer albumId;

    public Integer getTrackId() {
        return trackId;
    }

    public Integer getAlbumId() {
        return albumId;
    }
}