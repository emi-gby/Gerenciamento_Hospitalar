package security;

// Interface
public interface Autenticavel {
    public boolean autenticar(String login, String senha);
    public void alterarSenha(String senhaAntiga, String novaSenha);
}
