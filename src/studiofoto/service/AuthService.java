package studiofoto.service;

import studiofoto.dao.AdminDao;
import studiofoto.model.Admin;

public class AuthService extends BaseService {
    private final AdminDao adminDao = new AdminDao();

    public Admin login(final String username, final String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty())
            throw new IllegalArgumentException("Username dan password wajib diisi");
        return baca(c -> adminDao.login(c, username.trim(), password)
                .orElseThrow(() -> new IllegalArgumentException("Username atau password salah")));
    }
}
