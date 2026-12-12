package lab2_api.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "artist")
public class Artist {

    @Id
    private Integer artistId;

    private String name;

    public Integer getArtistId() {
        return artistId;
    }

    public String getName() {
        return name;
    }
}