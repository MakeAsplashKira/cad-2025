package ru.cad.labs;

import com.fasterxml.jackson.databind.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.concurrent.Callable;

public class Desktop extends JFrame {
    private final JTextField user = new JTextField("user", 10);
    private final JPasswordField password = new JPasswordField(12);
    private final DefaultTableModel rows = new DefaultTableModel(
            new String[]{"ID", "Название", "Описание", "Статус", "Категория", "Приоритет", "Создана"}, 0) {
        public boolean isCellEditable(int row, int column) { return false; }
        public Class<?> getColumnClass(int column) {
            return column == 0 ? Long.class : column == 5 ? Integer.class : String.class;
        }
    };
    private final JTable table = new JTable(rows);
    private final JLabel status = new JLabel("Введите логин и пароль");
    private final JPanel actions = new JPanel();
    private final ObjectMapper json = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(java.time.Duration.ofSeconds(5)).build();
    private final String url = System.getProperty("tasks.api", "http://localhost:8080/api");

    public Desktop() {
        super("Список задач");
        actions.add(new JLabel("Логин")); actions.add(user);
        actions.add(new JLabel("Пароль")); actions.add(password);
        button("Загрузить", () -> runRequest(() -> null));
        button("Добавить", this::addTask);
        button("Удалить", this::deleteTask);
        table.setAutoCreateRowSorter(true);
        add(actions, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(950, 420);
        setLocationByPlatform(true);
    }

    private void button(String text, Runnable action) {
        JButton button = new JButton(text);
        button.addActionListener(event -> action.run());
        actions.add(button);
    }

    private void addTask() {
        JTextField title = new JTextField(), description = new JTextField(), category = new JTextField("Общее");
        JSpinner priority = new JSpinner(new SpinnerNumberModel(3, 1, 5, 1));
        Object[] fields = {"Название", title, "Описание", description, "Категория", category, "Приоритет", priority};
        if (JOptionPane.showConfirmDialog(this, fields, "Новая задача", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        String body = json.createObjectNode().put("title", title.getText()).put("description", description.getText())
                .put("category", category.getText()).put("priority", (int) priority.getValue()).toString();
        runRequest(() -> request("POST", "", body));
    }

    private void deleteTask() {
        int selected = table.getSelectedRow();
        if (selected < 0) { status.setText("Выберите задачу"); return; }
        long id = (long) rows.getValueAt(table.convertRowIndexToModel(selected), 0);
        if (JOptionPane.showConfirmDialog(this, "Удалить задачу №" + id + "?", "Удаление",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            runRequest(() -> request("DELETE", "/" + id, ""));
        }
    }

    private String authorization;
    private void runRequest(Callable<?> change) {
        authorization = "Basic " + Base64.getEncoder().encodeToString(
                (user.getText() + ":" + new String(password.getPassword())).getBytes(StandardCharsets.UTF_8));
        for (Component component : actions.getComponents()) component.setEnabled(false);
        status.setText("Запрос к серверу…");
        new SwingWorker<JsonNode, Void>() {
            protected JsonNode doInBackground() throws Exception {
                change.call();
                return json.readTree(request("GET", "", ""));
            }
            protected void done() {
                try {
                    JsonNode tasks = get();
                    rows.setRowCount(0);
                    for (JsonNode t : tasks) rows.addRow(new Object[]{t.path("id").asLong(), t.path("title").asText(),
                            t.path("description").asText(), t.path("completed").asBoolean() ? "Готово" : "В работе",
                            t.path("category").asText(), t.path("priority").asInt(), t.path("createdAt").asText()});
                    status.setText("Задач: " + tasks.size() + ". Для сортировки нажмите на заголовок столбца.");
                } catch (Exception ex) {
                    rows.setRowCount(0);
                    status.setText("Ошибка: " + (ex.getCause() == null ? ex : ex.getCause()).getMessage());
                } finally {
                    for (Component component : actions.getComponents()) component.setEnabled(true);
                }
            }
        }.execute();
    }

    private String request(String method, String path, String body) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create(url + path)).timeout(java.time.Duration.ofSeconds(15))
                .header("Authorization", authorization).header("X-Task-Client", "desktop");
        if (!body.isEmpty()) builder.header("Content-Type", "application/json");
        var response = http.send(builder.method(method, HttpRequest.BodyPublishers.ofString(body)).build(),
                HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() >= 400) throw new java.io.IOException(switch (response.statusCode()) {
            case 401 -> "проверьте логин и пароль";
            case 403 -> "у роли нет прав на действие";
            default -> "сервер вернул HTTP " + response.statusCode();
        });
        return response.body();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Desktop().setVisible(true));
    }
}
