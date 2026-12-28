package db.migration;

import com.i.boot.utils.password.PasswordUtils;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V20261227__InitializeAdmin extends BaseJavaMigration {
    @Override
    public void migrate(Context context) throws Exception {
        String password = System.getenv("IBOOT_ADMIN_PASSWORD");
        if (password == null || password.isBlank()) {
            throw new IllegalStateException("首次启动请设置 IBOOT_ADMIN_PASSWORD（iboot 初始密码）");
        }
        var keys = cn.hutool.crypto.SecureUtil.generateKeyPair("RSA", 2048);
        try (var insert = context.getConnection().prepareStatement(
                "INSERT INTO sys_param (id, create_time, update_time, param_name, param_key, param_value, extra1) "
                        + "VALUES (199255866399973376, now(), now(), '登录密钥', 'secret_rsa', ?, ?)")) {
            var encoder = java.util.Base64.getEncoder();
            insert.setString(1, encoder.encodeToString(keys.getPrivate().getEncoded()));
            insert.setString(2, encoder.encodeToString(keys.getPublic().getEncoded()));
            insert.executeUpdate();
        }
        try (var update = context.getConnection().prepareStatement(
                "UPDATE sys_user SET psd = ? WHERE id = 1 AND user_name = 'iboot'")) {
            update.setString(1, PasswordUtils.passwordHash(PasswordUtils.getPassword(1L, password)));
            update.executeUpdate();
        }
    }
}
