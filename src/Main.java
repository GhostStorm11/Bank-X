import javax.swing.SwingUtilities;

import database.DatabaseConnection;
import view.LoginFrame;

public class
Main {
    public static void main(String[] args) {
        DatabaseConnection.initializeDatabase();
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}
