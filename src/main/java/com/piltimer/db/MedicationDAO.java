package com.piltimer.db;

import com.piltimer.models.Medication;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import com.piltimer.models.Medication;
import com.piltimer.models.MedicationLog;

/**
 * DAO (Data Access Object) para la tabla medications y medication_schedules.
 * Contiene todas las operaciones CRUD necesarias.
 */
public class MedicationDAO {

    // ===========================
    //   CATALOG (50 Medications)
    // ===========================

    private static final String[] CATALOG_NAMES = {
        "Paracetamol", "Ibuprofeno", "Metformina", "Aspirina", "Losart\u00e1n",
        "Omeprazol", "Amoxicilina", "Atorvastatina", "Salbutamol", "Enalapril",
        "Levotiroxina", "Simvastatina", "Amlodipina", "Alprazolam", "Sertralina",
        "Fluoxetina", "Loratadina", "Cetirizina", "Naproxeno", "Diclofenaco",
        "Prednisona", "Gabapentina", "Metoprolol", "Furosemida", "Warfarina",
        "Clopidogrel", "Rivaroxab\u00e1n", "Rosuvastatina", "Pantoprazol", "Esomeprazol",
        "Azitromicina", "Ciprofloxacina", "Cefalexina", "Doxiciclina", "Tramadol",
        "Code\u00edna", "Morfina", "Diazepam", "Lorazepam", "Clonazepam",
        "Risperidona", "Quetiapina", "Olanzapina", "Insulina Glargina", "Sitagliptina",
        "Valsart\u00e1n", "Hidroclorotiazida", "Espironolactona", "Digoxina", "Nitroglicerina"
    };

    /** Constructor: garantiza que la tabla del cat\u00e1logo existe y tiene datos. */
    public MedicationDAO() {
        try {
            setupCatalog();
        } catch (SQLException e) {
            System.err.println("[DAO] Error inicializando cat\u00e1logo: " + e.getMessage());
        }
    }

    /** Crea medication_catalog si no existe e inserta los 50 registros con INSERT IGNORE. */
    private void setupCatalog() throws SQLException {
        Connection conn = DatabaseConnection.getConnection();
        try (Statement st = conn.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS medication_catalog (" +
                       "id INT AUTO_INCREMENT PRIMARY KEY, " +
                       "name VARCHAR(255) UNIQUE NOT NULL)");
        }
        String check = "SELECT COUNT(*) FROM medication_catalog";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(check)) {
            if (rs.next() && rs.getInt(1) < CATALOG_NAMES.length) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT IGNORE INTO medication_catalog (name) VALUES (?)")) {
                    for (String name : CATALOG_NAMES) {
                        ps.setString(1, name);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
            }
        }
    }

    /**
     * Devuelve una p\u00e1gina del cat\u00e1logo (base-0).
     * Si query es vac\u00edo trae todos; si no, filtra con LIKE.
     */
    public List<String> getCatalogPage(int page, int pageSize) throws SQLException {
        List<String> results = new ArrayList<>();
        Connection conn = DatabaseConnection.getConnection();
        String sql = "SELECT name FROM medication_catalog ORDER BY name LIMIT ? OFFSET ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pageSize);
            ps.setInt(2, page * pageSize);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) results.add(rs.getString("name"));
            }
        }
        return results;
    }

    /** Cuenta registros del cat\u00e1logo (con filtro opcional). */
    public int getCatalogCount(String query) throws SQLException {
        Connection conn = DatabaseConnection.getConnection();
        String sql = (query == null || query.isBlank())
            ? "SELECT COUNT(*) FROM medication_catalog"
            : "SELECT COUNT(*) FROM medication_catalog WHERE name LIKE ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (query != null && !query.isBlank()) ps.setString(1, "%" + query + "%");
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /** B\u00fasqueda paginada por nombre en el cat\u00e1logo. */
    public List<String> searchCatalogPage(String query, int page, int pageSize) throws SQLException {
        List<String> results = new ArrayList<>();
        Connection conn = DatabaseConnection.getConnection();
        String sql = "SELECT name FROM medication_catalog WHERE name LIKE ? ORDER BY name LIMIT ? OFFSET ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + query + "%");
            ps.setInt(2, pageSize);
            ps.setInt(3, page * pageSize);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) results.add(rs.getString("name"));
            }
        }
        return results;
    }

    /**
     * Inserta un medicamento completo (datos + horarios) en la base de datos.
     * Usa una transaccion para garantizar consistencia.
     *
     * @return el ID generado del medicamento insertado, o -1 si fallo.
     */
    public int insert(Medication med) throws SQLException {
        Connection conn = DatabaseConnection.getConnection();
        int generatedId = -1;

        String sqlMed = "INSERT INTO medications (name, presentation, dose_amount, frequency_type) VALUES (?, ?, ?, ?)";
        String sqlSchedule = "INSERT INTO medication_schedules (medication_id, schedule_time) VALUES (?, ?)";

        try {
            conn.setAutoCommit(false);

            // 1. Insertar medicamento
            try (PreparedStatement psMed = conn.prepareStatement(sqlMed, Statement.RETURN_GENERATED_KEYS)) {
                psMed.setString(1, med.getName());
                psMed.setString(2, med.getPresentation());
                psMed.setInt(3, med.getDoseAmount());
                psMed.setString(4, med.getFrequencyType());
                psMed.executeUpdate();

                ResultSet keys = psMed.getGeneratedKeys();
                if (keys.next()) {
                    generatedId = keys.getInt(1);
                }
            }

            // 2. Insertar horarios
            if (generatedId > 0 && med.getScheduleTimes() != null) {
                try (PreparedStatement psSch = conn.prepareStatement(sqlSchedule)) {
                    for (String time : med.getScheduleTimes()) {
                        psSch.setInt(1, generatedId);
                        psSch.setString(2, time);
                        psSch.addBatch();
                    }
                    psSch.executeBatch();
                }
            }

            conn.commit();
            med.setId(generatedId);
            System.out.println("[DAO] Medicamento insertado con ID: " + generatedId);

        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }

        return generatedId;
    }

    /**
     * Registra que un medicamento fue tomado (o no).
     */
    public void logTakenMedication(int medicationId, String scheduleTime, LocalDate takenDate, LocalTime takenTime,
            String status) throws SQLException {
        Connection conn = DatabaseConnection.getConnection();
        String sql = "INSERT INTO medication_logs (medication_id, schedule_time, taken_date, taken_time, status) " +
                "VALUES (?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE taken_time = VALUES(taken_time), status = VALUES(status)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, medicationId);
            ps.setString(2, scheduleTime);
            ps.setDate(3, java.sql.Date.valueOf(takenDate));
            ps.setTime(4, java.sql.Time.valueOf(takenTime));
            ps.setString(5, status);
            ps.executeUpdate();
            System.out.println(
                    "[DAO] Medicamento registrado: " + medicationId + " a las " + scheduleTime + " [" + status + "]");
        }
    }

    /**
     * Obtiene todos los medicamentos activos con sus horarios.
     */
    public List<Medication> findAllActive() throws SQLException {
        List<Medication> list = new ArrayList<>();
        Connection conn = DatabaseConnection.getConnection();

        String sql = "SELECT m.id, m.name, m.presentation, m.dose_amount, m.frequency_type, " +
                "       m.created_at, m.active " +
                "FROM medications m " +
                "WHERE m.active = 1 " +
                "ORDER BY m.created_at DESC";

        try (PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Medication med = mapRow(rs);
                med.setScheduleTimes(findSchedulesByMedId(med.getId()));
                list.add(med);
            }
        }
        return list;
    }

    /**
     * Obtiene un medicamento por su ID.
     */
    public Medication findById(int id) throws SQLException {
        Connection conn = DatabaseConnection.getConnection();
        String sql = "SELECT id, name, presentation, dose_amount, frequency_type, created_at, active " +
                "FROM medications WHERE id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Medication med = mapRow(rs);
                    med.setScheduleTimes(findSchedulesByMedId(id));
                    return med;
                }
            }
        }
        return null;
    }

    /**
     * Obtiene la lista de horarios de un medicamento.
     */
    private List<String> findSchedulesByMedId(int medicationId) throws SQLException {
        List<String> times = new ArrayList<>();
        Connection conn = DatabaseConnection.getConnection();
        String sql = "SELECT schedule_time FROM medication_schedules WHERE medication_id = ? ORDER BY id";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, medicationId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    times.add(rs.getString("schedule_time"));
                }
            }
        }
        return times;
    }

    /**
     * Obtiene los registros (logs) de una fecha.
     */
    public List<MedicationLog> getLogsForDate(LocalDate date) throws SQLException {
        List<MedicationLog> logs = new ArrayList<>();
        Connection conn = DatabaseConnection.getConnection();
        String sql = "SELECT id, medication_id, schedule_time, taken_date, taken_time, status " +
                "FROM medication_logs WHERE taken_date = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MedicationLog log = new MedicationLog(
                            rs.getInt("medication_id"),
                            rs.getString("schedule_time"),
                            rs.getDate("taken_date").toLocalDate(),
                            rs.getTime("taken_time").toLocalTime(),
                            rs.getString("status"));
                    log.setId(rs.getInt("id"));
                    logs.add(log);
                }
            }
        }
        return logs;
    }

    /**
     * Adherencia de los ultimos 7 dias (L..D de la semana actual).
     * Devuelve un array de 7 doubles en [0.0, 1.0] donde 1.0 = 100%.
     * Indice 0 = lunes, 6 = domingo.
     */
    public double[] getWeeklyAdherence() throws SQLException {
        double[] ratios = new double[7];
        int totalSchedules = 0;
        List<Medication> meds = findAllActive();
        for (Medication m : meds) totalSchedules += m.getScheduleTimes().size();
        if (totalSchedules == 0) return ratios;

        LocalDate today = LocalDate.now();
        // Start from Monday of this week
        LocalDate monday = today.with(java.time.DayOfWeek.MONDAY);

        for (int i = 0; i < 7; i++) {
            LocalDate day = monday.plusDays(i);
            if (day.isAfter(today)) break; // Future days stay 0
            List<MedicationLog> logs = getLogsForDate(day);
            long taken = logs.stream().filter(l -> "TAKEN".equals(l.getStatus())).count();
            ratios[i] = Math.min(1.0, (double) taken / totalSchedules);
        }
        return ratios;
    }

    /**
     * Porcentaje global de adherencia en el mes indicado.
     * Retorna valor de 0 a 100 (entero).
     */
    public int getMonthlyAdherencePct(java.time.YearMonth month) throws SQLException {
        int totalSchedules = 0;
        List<Medication> meds = findAllActive();
        for (Medication m : meds) totalSchedules += m.getScheduleTimes().size();
        if (totalSchedules == 0) return 0;

        LocalDate today = LocalDate.now();
        int daysInMonth = month.lengthOfMonth();
        int takenTotal = 0;
        int daysCounted = 0;

        for (int d = 1; d <= daysInMonth; d++) {
            LocalDate day = month.atDay(d);
            if (day.isAfter(today)) break;
            daysCounted++;
            List<MedicationLog> logs = getLogsForDate(day);
            takenTotal += (int) logs.stream().filter(l -> "TAKEN".equals(l.getStatus())).count();
        }
        if (daysCounted == 0) return 0;
        return (int) Math.round((double) takenTotal / (totalSchedules * daysCounted) * 100);
    }


    // ===========================
    // UPDATE
    // ===========================

    /**
     * Actualiza los datos de un medicamento existente y reemplaza sus horarios.
     */
    public void update(Medication med) throws SQLException {
        Connection conn = DatabaseConnection.getConnection();

        String sqlUpdate = "UPDATE medications SET name = ?, presentation = ?, dose_amount = ?, frequency_type = ? WHERE id = ?";
        String sqlDeleteSchedules = "DELETE FROM medication_schedules WHERE medication_id = ?";
        String sqlInsertSchedule = "INSERT INTO medication_schedules (medication_id, schedule_time) VALUES (?, ?)";

        try {
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
                ps.setString(1, med.getName());
                ps.setString(2, med.getPresentation());
                ps.setInt(3, med.getDoseAmount());
                ps.setString(4, med.getFrequencyType());
                ps.setInt(5, med.getId());
                ps.executeUpdate();
            }

            // Reemplazar horarios
            try (PreparedStatement psDel = conn.prepareStatement(sqlDeleteSchedules)) {
                psDel.setInt(1, med.getId());
                psDel.executeUpdate();
            }

            if (med.getScheduleTimes() != null) {
                try (PreparedStatement psIns = conn.prepareStatement(sqlInsertSchedule)) {
                    for (String time : med.getScheduleTimes()) {
                        psIns.setInt(1, med.getId());
                        psIns.setString(2, time);
                        psIns.addBatch();
                    }
                    psIns.executeBatch();
                }
            }

            conn.commit();
            System.out.println("[DAO] Medicamento actualizado ID: " + med.getId());

        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    /**
     * Desactiva un medicamento (soft delete).
     */
    public void deactivate(int id) throws SQLException {
        Connection conn = DatabaseConnection.getConnection();
        String sql = "UPDATE medications SET active = 0 WHERE id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            System.out.println("[DAO] Medicamento desactivado ID: " + id);
        }
    }

    /**
     * Elimina permanentemente un medicamento y sus horarios (hard delete).
     */
    public void delete(int id) throws SQLException {
        Connection conn = DatabaseConnection.getConnection();
        String sql = "DELETE FROM medications WHERE id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            System.out.println("[DAO] Medicamento eliminado permanentemente ID: " + id);
        }
    }

    // HELPERS

    private Medication mapRow(ResultSet rs) throws SQLException {
        Medication med = new Medication();
        med.setId(rs.getInt("id"));
        med.setName(rs.getString("name"));
        med.setPresentation(rs.getString("presentation"));
        med.setDoseAmount(rs.getInt("dose_amount"));
        med.setFrequencyType(rs.getString("frequency_type"));
        return med;
    }
}
