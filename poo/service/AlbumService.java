import java.util.List;
import java.util.stream.Collectors;

public class AlbumService {

    private AlbumRepository repository;

    public AlbumService(AlbumRepository repository) {
        this.repository = repository;
    }

    public Album criarAlbum(String titulo, String artista, String capa, int ano) {
        Album album = new Album(0, titulo, artista, capa, ano);
        repository.adicionar(album); 
        return album;
    }

    public List<Album> listarAlbuns() {
        return repository.listar();
    }

    public Album buscarAlbum(int id) {
        return repository.buscarPorId(id);
    }

    public boolean removerAlbum(int id) {
        Album album = repository.buscarPorId(id);
        if (album == null) return false;
        repository.remover(id);
        return true;
    }

    public List<Album> pesquisarPorTitulo(String termo) {
        return repository.listar().stream()
                .filter(a -> a.getTitulo().toLowerCase().contains(termo.toLowerCase()))
                .collect(Collectors.toList());
    }
}
