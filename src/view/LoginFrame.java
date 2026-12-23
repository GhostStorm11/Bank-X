package view;

import javax.swing.JFrame;

public class LoginFrame extends JFrame {

    public LoginFrame() {
        setTitle("Bank-X | Giriş");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(new LoginPanel());
        pack();
        setLocationRelativeTo(null);
        setResizable(false);
    }
}