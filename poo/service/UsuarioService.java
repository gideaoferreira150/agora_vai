import java.util.ArrayList;
import java.util.List;

public class UsuarioService {

    private UsuarioRepository repository;
    private Usuario usuarioAtivo;

    public UsuarioService(UsuarioRepository repository) {
        this.repository = repository;
    }

    public Usuario criarUsuario(String nome, String email, String senha) {

        Usuario usuario = new Usuario(0, nome, email, senha);
        repository.adicionar(usuario);
        usuarioAtivo = usuario;

        return usuario;
    }

    public boolean login(String email, String senha) {

        List<Usuario> usuarios = repository.listar();

        for (Usuario u : usuarios) {

            if (u.getEmail().equalsIgnoreCase(email)
                    && u.getSenha().equals(senha)) {

                usuarioAtivo = u;
                return true;
            }
        }

        return false;
    }

    public void logout() {
        usuarioAtivo = null;
    }

    public Usuario getUsuarioAtivo() {
        return usuarioAtivo;
    }

    public List<Usuario> listarUsuarios() {
        return repository.listar();
    }

    public Usuario buscarUsuario(int id) {
        return repository.buscarPorId(id);
    }

    public void seguirUsuario(Usuario alvo) {

        if (usuarioAtivo == null || alvo == null)
            return;

        repository.seguir(usuarioAtivo.getId(), alvo.getId());
    }

    public void deixarDeSeguirUsuario(Usuario alvo) {

        if (usuarioAtivo == null || alvo == null)
            return;

        repository.deixarDeSeguir(usuarioAtivo.getId(), alvo.getId());
    }

    public List<Usuario> listarSeguidores(Usuario usuario) {
        return repository.listarSeguidores(usuario.getId());
    }

    public List<Usuario> listarSeguindo(Usuario usuario) {
        return repository.listarSeguindo(usuario.getId());
    }

    public List<Usuario> buscarPorNome(String nome) {

        List<Usuario> resultado = new ArrayList<>();

        for (Usuario u : repository.listar()) {

            if (u.getNome().toLowerCase().contains(nome.toLowerCase())) {
                resultado.add(u);
            }
        }

        return resultado;
    }
}
