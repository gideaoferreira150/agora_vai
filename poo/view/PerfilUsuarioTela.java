import javax.swing.*;
import java.awt.*;
import java.util.List;

public class PerfilUsuarioTela extends JFrame {

    private UsuarioService usuarioService;
    private AvaliacaoService avaliacaoService;
    private AlbumService albumService;

    private Usuario usuarioPerfil;

    private JPanel painelConteudo;

    public PerfilUsuarioTela(Usuario usuarioPerfil,
                             UsuarioService usuarioService,
                             AvaliacaoService avaliacaoService,
                             AlbumService albumService) {

        this.usuarioPerfil = usuarioPerfil;
        this.usuarioService = usuarioService;
        this.avaliacaoService = avaliacaoService;
        this.albumService = albumService;

        if (usuarioPerfil == null) {
            JOptionPane.showMessageDialog(null, "Usuário inválido.");
            dispose();
            return;
        }

        setTitle("Perfil - " + usuarioPerfil.getNome());
        setSize(600, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(TemaUtil.FUNDO);
        setLayout(new BorderLayout());

        add(criarCabecalho(), BorderLayout.NORTH);

        painelConteudo = new JPanel();
        painelConteudo.setLayout(new BoxLayout(painelConteudo, BoxLayout.Y_AXIS));
        painelConteudo.setOpaque(false);

        JScrollPane scroll = new JScrollPane(painelConteudo);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(14);

        add(scroll, BorderLayout.CENTER);

        carregarConteudo();

        setVisible(true);
    }

    private JPanel criarCabecalho() {

        JPanel topo = new JPanel(new BorderLayout());
        topo.setBackground(TemaUtil.FUNDO);
        topo.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));

        JLabel nome = new JLabel(usuarioPerfil.getNome(), SwingConstants.CENTER);
        nome.setFont(FonteUtil.TITULO_SECAO);
        nome.setForeground(TemaUtil.TEXTO);

        topo.add(nome, BorderLayout.NORTH);

        int seguidores = usuarioService.listarSeguidores(usuarioPerfil).size();
        int seguindo = usuarioService.listarSeguindo(usuarioPerfil).size();

        JLabel info = new JLabel(
                seguidores + " seguidores  •  " + seguindo + " seguindo",
                SwingConstants.CENTER
        );

        info.setForeground(TemaUtil.TEXTO);
        topo.add(info, BorderLayout.CENTER);

        Usuario ativo = usuarioService.getUsuarioAtivo();

        if (ativo != null && ativo.getId() != usuarioPerfil.getId()) {

            boolean jaSegue = usuarioService
                    .listarSeguindo(ativo)
                    .stream()
                    .anyMatch(u -> u.getId() == usuarioPerfil.getId());

            JButton btnSeguir = new JButton(
                    jaSegue ? "Deixar de seguir" : "Seguir"
            );

            btnSeguir.addActionListener(e -> {

                if (jaSegue) {
                    usuarioService.deixarDeSeguirUsuario(usuarioPerfil);
                } else {
                    usuarioService.seguirUsuario(usuarioPerfil);
                }

                dispose();
                new PerfilUsuarioTela(usuarioPerfil, usuarioService, avaliacaoService, albumService);
            });

            JPanel painelBotao = new JPanel(new FlowLayout(FlowLayout.CENTER));
            painelBotao.setOpaque(false);
            painelBotao.add(btnSeguir);

            topo.add(painelBotao, BorderLayout.SOUTH);
        }

        return topo;
    }

    private void carregarConteudo() {

        painelConteudo.removeAll();

        JPanel secaoFavoritos = criarSecaoFavoritos();

        if (secaoFavoritos != null) {
            painelConteudo.add(secaoFavoritos);
            painelConteudo.add(Box.createVerticalStrut(25));
        }

        criarSecaoAvaliacoes();

        painelConteudo.revalidate();
        painelConteudo.repaint();
    }

    private JPanel criarSecaoFavoritos() {

        List<Album> favoritos = usuarioPerfil.getAlbunsFavoritos();

        if (favoritos == null || favoritos.isEmpty()) {
            return null;
        }

        JPanel secao = new JPanel(new BorderLayout());
        secao.setOpaque(false);
        secao.setBorder(BorderFactory.createEmptyBorder(0, 60, 0, 60));

        JLabel titulo = new JLabel("Favoritos", SwingConstants.CENTER);
        titulo.setFont(FonteUtil.TITULO_SECAO);
        titulo.setForeground(TemaUtil.TEXTO);

        secao.add(titulo, BorderLayout.NORTH);

        JPanel grade = new JPanel(new GridLayout(1, 4, 8, 8));
        grade.setOpaque(false);

        favoritos.stream()
                .limit(4)
                .forEach(a ->
                        grade.add(
                                new AlbumCard(
                                        a,
                                        avaliacaoService,
                                        usuarioService,
                                        albumService
                                )
                        )
                );

        secao.add(grade, BorderLayout.CENTER);

        return secao;
    }

    private void criarSecaoAvaliacoes() {

        List<Avaliacao> avaliacoes = avaliacaoService.listarPorUsuario(usuarioPerfil);

        JLabel titulo = new JLabel("Avaliações", SwingConstants.CENTER);
        titulo.setFont(FonteUtil.TITULO_SECAO);
        titulo.setForeground(TemaUtil.TEXTO);

        painelConteudo.add(titulo);
        painelConteudo.add(Box.createVerticalStrut(10));

        if (avaliacoes.isEmpty()) {

            JLabel vazio = new JLabel("Nenhuma avaliação ainda.");
            vazio.setFont(FonteUtil.TEXTO_NORMAL);
            vazio.setForeground(TemaUtil.TEXTO);
            vazio.setAlignmentX(Component.CENTER_ALIGNMENT);

            painelConteudo.add(vazio);
            return;
        }

        JPanel lista = new JPanel();
        lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
        lista.setOpaque(false);
        lista.setBorder(BorderFactory.createEmptyBorder(0, 60, 0, 60));

        Usuario ativo = usuarioService.getUsuarioAtivo();
        boolean ehPerfilProprio =
                ativo != null && ativo.getId() == usuarioPerfil.getId();

        for (Avaliacao a : avaliacoes) {

            JPanel card = criarCardAvaliacao(a, ehPerfilProprio);
            lista.add(card);
            lista.add(Box.createVerticalStrut(10));
        }

        painelConteudo.add(lista);
    }

    private JPanel criarCardAvaliacao(Avaliacao avaliacao, boolean podeEditar) {

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(TemaUtil.BLOCO);
        card.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

        String tituloAlbum =
                avaliacao.getAlbum().getTitulo()
                        + " – "
                        + avaliacao.getAlbum().getArtista();

        JLabel lblTopo = new JLabel(tituloAlbum);
        lblTopo.setFont(FonteUtil.TEXTO_NORMAL);
        lblTopo.setForeground(TemaUtil.TEXTO);

        JLabel lblNota = new JLabel("Nota: " + avaliacao.getNota() + " ⭐");
        lblNota.setFont(FonteUtil.TEXTO_PEQUENO);
        lblNota.setForeground(TemaUtil.TEXTO);

        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(lblTopo, BorderLayout.CENTER);
        topo.add(lblNota, BorderLayout.EAST);

        JTextArea txt = new JTextArea(avaliacao.getComentario());
        txt.setLineWrap(true);
        txt.setWrapStyleWord(true);
        txt.setEditable(false);
        txt.setOpaque(false);
        txt.setFont(FonteUtil.TEXTO_PEQUENO);
        txt.setForeground(TemaUtil.TEXTO);

        card.add(topo, BorderLayout.NORTH);
        card.add(txt, BorderLayout.CENTER);

        if (podeEditar) {

            JButton remover = new JButton("Remover");

            remover.addActionListener(e -> {
                avaliacaoService.removerAvaliacao(avaliacao);
                carregarConteudo();
            });

            JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            painelBotoes.setOpaque(false);
            painelBotoes.add(remover);

            card.add(painelBotoes, BorderLayout.SOUTH);
        }

        return card;
    }
}
