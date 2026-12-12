package lab2_api.entity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import lab2_api.dto.AlbumDto;
import lab2_api.dto.AlbumQueryRecord;

@Service
public class AlbumService {

    private final AlbumRepository albumRepository;

    public AlbumService(AlbumRepository albumRepository) {
        this.albumRepository = albumRepository;
    }

    public Page<AlbumDto> getAllAlbums(Pageable pageable) {
        return albumRepository.findAll(pageable)
                .map(this::toDto);
    }

    public Page<AlbumDto> searchAlbums(String title, Pageable pageable) {
        return albumRepository.searchByTitle(title.trim(), pageable)
                .map(this::toDto);
    }

    public AlbumDto getAlbumById(Integer id) {
        return albumRepository.findById(id)
                .map(this::toDto)
                .orElse(null);
    }

    public AlbumDto createAlbum(AlbumDto albumDto) {
        Album album = new Album();
        album.setTitle(albumDto.title());
        album.setArtistId(albumDto.artistId());
        Album savedAlbum = albumRepository.save(album);
        return toDto(savedAlbum);
    }

    public AlbumDto updateAlbum(Integer id, AlbumDto albumDto) {
        return albumRepository.findById(id)
                .map(album -> {
                    album.setTitle(albumDto.title());
                    album.setArtistId(albumDto.artistId());
                    Album updatedAlbum = albumRepository.save(album);
                    return toDto(updatedAlbum);
                })
                .orElse(null);
    }

    public Page<AlbumQueryRecord> getAlbumSummaries(Pageable pageable) {
        return albumRepository.findAlbumSummaries(pageable);
    }

    public Page<AlbumQueryRecord> searchAlbumSummariesByArtistName(
            String artistName, Pageable pageable) {
        return albumRepository.searchAlbumSummariesByArtistName(
                artistName.trim(), pageable);
    }

    public boolean deleteAlbum(Integer id) {
        if (!albumRepository.existsById(id)) {
            return false;
        }

        albumRepository.deleteById(id);
        return true;
    }

    private AlbumDto toDto(Album album) {
        return new AlbumDto(
                album.getAlbumId(),
                album.getTitle(),
                album.getArtistId()
        );
    }
}