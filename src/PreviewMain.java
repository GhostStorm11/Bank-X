import javax.swing.SwingUtilities;
import view.*;

public class  PreviewMain {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}