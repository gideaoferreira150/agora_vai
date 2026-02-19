public class Main {
    public static void main(String[] args) {
        UsuarioRepository usuarioRepo = new UsuarioRepository();
        AlbumRepository albumRepo = new AlbumRepository();
        AvaliacaoRepository avaliacaoRepo = new AvaliacaoRepository();

        UsuarioService usuarioService = new UsuarioService(usuarioRepo);
        AlbumService albumService = new AlbumService(albumRepo);
        AvaliacaoService avaliacaoService = new AvaliacaoService(avaliacaoRepo, usuarioService);

        new TelaInicial(usuarioService, albumService, avaliacaoService);
    }
}
