package pe.edu.upeu.sysventas.service.impl;

import pe.edu.upeu.sysventas.model.Usuario;
import pe.edu.upeu.sysventas.repository.ICrudGenericoRepository;
import pe.edu.upeu.sysventas.repository.UsuarioRepository;
import pe.edu.upeu.sysventas.service.IUsuarioService;
import pe.edu.upeu.sysventas.utils.PasswordUtil;

import java.util.Optional;

public class UsuarioServiceImp extends CrudGenericoServiceImp<Usuario,Long> implements IUsuarioService {
    private final UsuarioRepository repo;

    public UsuarioServiceImp(UsuarioRepository repo) {
        this.repo = repo;
    }

    @Override
    protected ICrudGenericoRepository<Usuario, Long> getRepo() {
        return repo;
    }

    /** Al registrar un usuario se guarda el hash, no la clave. */
    @Override
    public Usuario save(Usuario u) {
        u.setClave(PasswordUtil.hashear(u.getClave()));
        return super.save(u);
    }

    @Override
    public Optional<Usuario> loginUsuario(String usuario, String clave) {
        // Se busca por nombre de usuario y se verifica el hash en Java (la clave nunca viaja en el SQL).
        return repo.buscarUsuario(usuario)
                .filter(u -> "ACTIVO".equals(u.getEstado()))
                .filter(u -> PasswordUtil.verificar(clave, u.getClave()));
    }


}
