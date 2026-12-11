package lab2_api.entity;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import lab2_api.dto.AlbumDto;

@ExtendWith(MockitoExtension.class)
class AlbumServiceTest {

    @Mock
    private AlbumRepository albumRepository;

    @InjectMocks
    private AlbumService albumService;

    @Test
    void getAllAlbumsReturnsPagedAlbums() {
        Album album = createAlbum(1, "Test Album", 1);
        Pageable pageable = PageRequest.of(0, 10);

        Page<Album> albumPage = new PageImpl<>(
                List.of(album),
                pageable,
                1
        );

        when(albumRepository.findAll(pageable)).thenReturn(albumPage);

        Page<AlbumDto> result = albumService.getAllAlbums(pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        assertEquals(1, result.getContent().get(0).albumId());
        assertEquals("Test Album", result.getContent().get(0).title());
        assertEquals(1, result.getContent().get(0).artistId());

        verify(albumRepository).findAll(pageable);
    }


    @Test
    void searchAlbumsReturnsFilteredPagedAlbums() {
        Album album = createAlbum(1, "Test Album", 1);
        Pageable pageable = PageRequest.of(0, 10);

        Page<Album> albumPage = new PageImpl<>(
                List.of(album),
                pageable,
                1
        );

        when(albumRepository.searchByTitle("Test", pageable))
                .thenReturn(albumPage);

        Page<AlbumDto> result = albumService.searchAlbums("Test", pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        assertEquals("Test Album", result.getContent().get(0).title());

        verify(albumRepository).searchByTitle("Test", pageable);
    }


    @Test
    void getAlbumByIdReturnsAlbum() {
        Album album = createAlbum(1, "Test Album", 1);

        when(albumRepository.findById(1)).thenReturn(Optional.of(album));

        AlbumDto result = albumService.getAlbumById(1);

        assertEquals(1, result.albumId());
        assertEquals("Test Album", result.title());
        assertEquals(1, result.artistId());
    }

    @Test
    void createAlbumReturnsSavedAlbum() {
        AlbumDto request = new AlbumDto(null, "New Album", 2);
        Album savedAlbum = createAlbum(10, "New Album", 2);

        when(albumRepository.save(any(Album.class))).thenReturn(savedAlbum);

        AlbumDto result = albumService.createAlbum(request);

        assertEquals(10, result.albumId());
        assertEquals("New Album", result.title());
        assertEquals(2, result.artistId());

        verify(albumRepository).save(any(Album.class));
    }

    @Test
    void updateAlbumReturnsUpdatedAlbum() {
        Album existingAlbum = createAlbum(1, "Old Album", 1);
        AlbumDto request = new AlbumDto(1, "Updated Album", 2);

        when(albumRepository.findById(1)).thenReturn(Optional.of(existingAlbum));
        when(albumRepository.save(any(Album.class))).thenReturn(existingAlbum);

        AlbumDto result = albumService.updateAlbum(1, request);

        assertEquals(1, result.albumId());
        assertEquals("Updated Album", result.title());
        assertEquals(2, result.artistId());

        verify(albumRepository).save(existingAlbum);
    }

    @Test
    void deleteAlbumReturnsTrueWhenAlbumExists() {
        when(albumRepository.existsById(1)).thenReturn(true);

        boolean result = albumService.deleteAlbum(1);

        assertTrue(result);
        verify(albumRepository).deleteById(1);
    }

    @Test
    void deleteAlbumReturnsFalseWhenAlbumDoesNotExist() {
        when(albumRepository.existsById(1)).thenReturn(false);

        boolean result = albumService.deleteAlbum(1);

        assertFalse(result);
    }

    private Album createAlbum(Integer id, String title, Integer artistId) {
        Album album = new Album();
        album.setAlbumId(id);
        album.setTitle(title);
        album.setArtistId(artistId);
        return album;
    }
}
