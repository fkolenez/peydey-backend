import dao.app_user_Dao;
import dao.break_entry_Dao;
import model.app_user;
import model.break_category;
import model.break_entry;

import java.sql.SQLException;
import java.time.LocalDateTime;

/** Roteiro rápido para testar os DAOs contra o banco do docker-compose. */
public class main {
    public static void main(String[] args) {
        app_user_Dao userDao = new app_user_Dao();
        break_entry_Dao entryDao = new break_entry_Dao();

        try {
            // READ: usuário do seed (02_seed.sql)
            //precisa mudar depois para pegar o email do usuario | temp
            app_user user = userDao.findByEmail("flavio@email.com").orElseThrow(() -> new IllegalStateException("Usuário do seed não encontrado"));
            System.out.println("Usuário: " + user + " | hora = R$ " + user.hourlyRate());

            // CREATE: café de 13 minutos
            break_entry entry = entryDao.create(
                    break_entry.of(user, break_category.CAFE, LocalDateTime.now(), 13 * 60));
            System.out.println("Criada:  " + entry);

            // READ: histórico do usuário
            System.out.println("Histórico: " + entryDao.listByUser(user.getId()));

            // UPDATE: a pausa foi de 15 minutos, recalcula o valor
            entry.setDurationSec(15 * 60);
            entry.setCalculatedValue(user.valueForSeconds(entry.getDurationSec()));
            System.out.println("Atualizada? " + entryDao.update(entry));
            System.out.println("Depois:  " + entryDao.findById(entry.getId()).orElseThrow());

            // DELETE: limpa o registro de teste
            System.out.println("Removida?   " + entryDao.delete(entry.getId()));
        } catch (SQLException e) {
            System.err.println("Erro de banco: " + e.getMessage());
        }
    }
}