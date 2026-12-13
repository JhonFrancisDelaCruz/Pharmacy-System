/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package screens;

import dao.UserDAO;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import javax.swing.JButton;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import util.AccountForm;
import util.UiHelper;
import util.Validator;

public class SignUp extends javax.swing.JPanel {
    public SignUp() {
        initComponents();
        setup();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents


    private final JTextField fullName = new JTextField();
    private final JTextField username = new JTextField();
    private final JPasswordField password = new JPasswordField();
    private final JPasswordField confirm = new JPasswordField();
    private final JButton create = new JButton("Create account");

    private void setup() {
        AccountForm.build(this, "Create account",
                new String[]{"Full name", "Username", "Password (at least 8 characters)", "Confirm password"},
                new JTextField[]{fullName, username, password, confirm}, create);
        create.addActionListener(e -> createAccount());
    }

    public JButton getSubmitButton() {
        return create;
    }

    private void createAccount() {
        try {
            new UserDAO().signUp(
                    Validator.required(fullName.getText(), "Full name"),
                    Validator.username(username.getText()),
                    Validator.newPassword(new String(password.getPassword()), new String(confirm.getPassword())));
            UiHelper.info(this, "Account created. You can log in now.");
            javax.swing.SwingUtilities.getWindowAncestor(this).dispose();
        } catch (IllegalArgumentException e) {
            UiHelper.warn(this, e.getMessage());
        } catch (dao.AccountException e) {
            UiHelper.warn(this, e.getMessage());
        } catch (SQLIntegrityConstraintViolationException e) {
            UiHelper.warn(this, "That username is already taken.");
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
