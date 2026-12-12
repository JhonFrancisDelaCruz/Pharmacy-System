package main;
public class Main {
    public static void main(String[] args) {
        util.Theme.install();
        java.awt.EventQueue.invokeLater(() -> new screens.LoginFrame().setVisible(true));
    }
    
}
