package screens;

import dao.ProductDAO;
import dao.ShelfDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import model.Product;
import util.Theme;
import util.UiHelper;

public class Sheft_map extends javax.swing.JPanel implements util.Refreshable {

    
    // Creates sheft_map with the supplied values and prepares its required state.
    public Sheft_map() {
        initComponents();
        setup();
    }

    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    // Builds the form controls managed by the NetBeans Swing Form Editor.
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jPanel1 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jLabel18 = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jLabel19 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jLabel20 = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        jLabel21 = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();
        jLabel22 = new javax.swing.JLabel();
        jPanel11 = new javax.swing.JPanel();
        jLabel23 = new javax.swing.JLabel();
        jPanel12 = new javax.swing.JPanel();
        jLabel24 = new javax.swing.JLabel();
        jPanel13 = new javax.swing.JPanel();
        jLabel25 = new javax.swing.JLabel();
        jPanel14 = new javax.swing.JPanel();
        jLabel26 = new javax.swing.JLabel();
        jPanel15 = new javax.swing.JPanel();
        jLabel27 = new javax.swing.JLabel();
        jPanel16 = new javax.swing.JPanel();
        jLabel28 = new javax.swing.JLabel();
        jPanel17 = new javax.swing.JPanel();
        jLabel29 = new javax.swing.JLabel();
        jPanel18 = new javax.swing.JPanel();
        jLabel30 = new javax.swing.JLabel();
        jPanel19 = new javax.swing.JPanel();
        jLabel31 = new javax.swing.JLabel();
        jPanel20 = new javax.swing.JPanel();
        jLabel32 = new javax.swing.JLabel();
        jPanel21 = new javax.swing.JPanel();
        jLabel33 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jCheckBox1 = new javax.swing.JCheckBox();
        jCheckBox2 = new javax.swing.JCheckBox();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jTextField2 = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        jTextField3 = new javax.swing.JTextField();
        jButton1 = new javax.swing.JButton();

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(51, 51, 51));
        jLabel1.setText("Shelf map");

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setForeground(new java.awt.Color(255, 255, 255));
        jPanel4.setLayout(new java.awt.GridLayout(4, 4, 5, 5));

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));
        jPanel5.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(204, 204, 204), null));

        jLabel18.setText("jLabel18");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel18, javax.swing.GroupLayout.DEFAULT_SIZE, 97, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addContainerGap(75, Short.MAX_VALUE)
                .addComponent(jLabel18)
                .addContainerGap())
        );

        jPanel4.add(jPanel5);

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(204, 204, 204), null));

        jLabel19.setText("jLabel19");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel19, javax.swing.GroupLayout.DEFAULT_SIZE, 97, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                .addContainerGap(75, Short.MAX_VALUE)
                .addComponent(jLabel19)
                .addContainerGap())
        );

        jPanel4.add(jPanel6);

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));
        jPanel7.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(204, 204, 204), null));

        jLabel20.setText("jLabel20");

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel20, javax.swing.GroupLayout.DEFAULT_SIZE, 97, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                .addContainerGap(75, Short.MAX_VALUE)
                .addComponent(jLabel20)
                .addContainerGap())
        );

        jPanel4.add(jPanel7);

        jPanel9.setBackground(new java.awt.Color(255, 255, 255));
        jPanel9.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(204, 204, 204), null));

        jLabel21.setText("jLabel21");

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel21, javax.swing.GroupLayout.DEFAULT_SIZE, 97, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel9Layout.createSequentialGroup()
                .addContainerGap(75, Short.MAX_VALUE)
                .addComponent(jLabel21)
                .addContainerGap())
        );

        jPanel4.add(jPanel9);

        jPanel10.setBackground(new java.awt.Color(255, 255, 255));
        jPanel10.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(204, 204, 204), null));

        jLabel22.setText("jLabel22");

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel22, javax.swing.GroupLayout.DEFAULT_SIZE, 97, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel10Layout.createSequentialGroup()
                .addContainerGap(75, Short.MAX_VALUE)
                .addComponent(jLabel22)
                .addContainerGap())
        );

        jPanel4.add(jPanel10);

        jPanel11.setBackground(new java.awt.Color(255, 255, 255));
        jPanel11.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(204, 204, 204), null));

        jLabel23.setText("jLabel23");

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel23, javax.swing.GroupLayout.DEFAULT_SIZE, 97, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel11Layout.createSequentialGroup()
                .addContainerGap(75, Short.MAX_VALUE)
                .addComponent(jLabel23)
                .addContainerGap())
        );

        jPanel4.add(jPanel11);

        jPanel12.setBackground(new java.awt.Color(255, 255, 255));
        jPanel12.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(204, 204, 204), null));

        jLabel24.setText("jLabel24");

        javax.swing.GroupLayout jPanel12Layout = new javax.swing.GroupLayout(jPanel12);
        jPanel12.setLayout(jPanel12Layout);
        jPanel12Layout.setHorizontalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel12Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel24, javax.swing.GroupLayout.DEFAULT_SIZE, 97, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel12Layout.setVerticalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel12Layout.createSequentialGroup()
                .addContainerGap(75, Short.MAX_VALUE)
                .addComponent(jLabel24)
                .addContainerGap())
        );

        jPanel4.add(jPanel12);

        jPanel13.setBackground(new java.awt.Color(255, 255, 255));
        jPanel13.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(204, 204, 204), null));

        jLabel25.setText("jLabel25");

        javax.swing.GroupLayout jPanel13Layout = new javax.swing.GroupLayout(jPanel13);
        jPanel13.setLayout(jPanel13Layout);
        jPanel13Layout.setHorizontalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel13Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel25, javax.swing.GroupLayout.DEFAULT_SIZE, 97, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel13Layout.setVerticalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel13Layout.createSequentialGroup()
                .addContainerGap(75, Short.MAX_VALUE)
                .addComponent(jLabel25)
                .addContainerGap())
        );

        jPanel4.add(jPanel13);

        jPanel14.setBackground(new java.awt.Color(255, 255, 255));
        jPanel14.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(204, 204, 204), null));

        jLabel26.setText("jLabel26");

        javax.swing.GroupLayout jPanel14Layout = new javax.swing.GroupLayout(jPanel14);
        jPanel14.setLayout(jPanel14Layout);
        jPanel14Layout.setHorizontalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel14Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel26, javax.swing.GroupLayout.DEFAULT_SIZE, 97, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel14Layout.setVerticalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel14Layout.createSequentialGroup()
                .addContainerGap(75, Short.MAX_VALUE)
                .addComponent(jLabel26)
                .addContainerGap())
        );

        jPanel4.add(jPanel14);

        jPanel15.setBackground(new java.awt.Color(255, 255, 255));
        jPanel15.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(204, 204, 204), null));

        jLabel27.setText("jLabel27");

        javax.swing.GroupLayout jPanel15Layout = new javax.swing.GroupLayout(jPanel15);
        jPanel15.setLayout(jPanel15Layout);
        jPanel15Layout.setHorizontalGroup(
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel15Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel27, javax.swing.GroupLayout.DEFAULT_SIZE, 97, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel15Layout.setVerticalGroup(
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel15Layout.createSequentialGroup()
                .addContainerGap(75, Short.MAX_VALUE)
                .addComponent(jLabel27)
                .addContainerGap())
        );

        jPanel4.add(jPanel15);

        jPanel16.setBackground(new java.awt.Color(255, 255, 255));
        jPanel16.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(204, 204, 204), null));

        jLabel28.setText("jLabel28");

        javax.swing.GroupLayout jPanel16Layout = new javax.swing.GroupLayout(jPanel16);
        jPanel16.setLayout(jPanel16Layout);
        jPanel16Layout.setHorizontalGroup(
            jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel16Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel28, javax.swing.GroupLayout.DEFAULT_SIZE, 97, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel16Layout.setVerticalGroup(
            jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel16Layout.createSequentialGroup()
                .addContainerGap(75, Short.MAX_VALUE)
                .addComponent(jLabel28)
                .addContainerGap())
        );

        jPanel4.add(jPanel16);

        jPanel17.setBackground(new java.awt.Color(255, 255, 255));
        jPanel17.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(204, 204, 204), null));

        jLabel29.setText("jLabel29");

        javax.swing.GroupLayout jPanel17Layout = new javax.swing.GroupLayout(jPanel17);
        jPanel17.setLayout(jPanel17Layout);
        jPanel17Layout.setHorizontalGroup(
            jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel17Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel29, javax.swing.GroupLayout.DEFAULT_SIZE, 97, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel17Layout.setVerticalGroup(
            jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel17Layout.createSequentialGroup()
                .addContainerGap(75, Short.MAX_VALUE)
                .addComponent(jLabel29)
                .addContainerGap())
        );

        jPanel4.add(jPanel17);

        jPanel18.setBackground(new java.awt.Color(255, 255, 255));
        jPanel18.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(204, 204, 204), null));

        jLabel30.setText("jLabel30");

        javax.swing.GroupLayout jPanel18Layout = new javax.swing.GroupLayout(jPanel18);
        jPanel18.setLayout(jPanel18Layout);
        jPanel18Layout.setHorizontalGroup(
            jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel18Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel30, javax.swing.GroupLayout.DEFAULT_SIZE, 97, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel18Layout.setVerticalGroup(
            jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel18Layout.createSequentialGroup()
                .addContainerGap(75, Short.MAX_VALUE)
                .addComponent(jLabel30)
                .addContainerGap())
        );

        jPanel4.add(jPanel18);

        jPanel19.setBackground(new java.awt.Color(255, 255, 255));
        jPanel19.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(204, 204, 204), null));

        jLabel31.setText("jLabel31");

        javax.swing.GroupLayout jPanel19Layout = new javax.swing.GroupLayout(jPanel19);
        jPanel19.setLayout(jPanel19Layout);
        jPanel19Layout.setHorizontalGroup(
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel19Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel31, javax.swing.GroupLayout.DEFAULT_SIZE, 97, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel19Layout.setVerticalGroup(
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel19Layout.createSequentialGroup()
                .addContainerGap(75, Short.MAX_VALUE)
                .addComponent(jLabel31)
                .addContainerGap())
        );

        jPanel4.add(jPanel19);

        jPanel20.setBackground(new java.awt.Color(255, 255, 255));
        jPanel20.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(204, 204, 204), null));

        jLabel32.setText("jLabel32");

        javax.swing.GroupLayout jPanel20Layout = new javax.swing.GroupLayout(jPanel20);
        jPanel20.setLayout(jPanel20Layout);
        jPanel20Layout.setHorizontalGroup(
            jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel20Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel32, javax.swing.GroupLayout.DEFAULT_SIZE, 97, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel20Layout.setVerticalGroup(
            jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel20Layout.createSequentialGroup()
                .addContainerGap(75, Short.MAX_VALUE)
                .addComponent(jLabel32)
                .addContainerGap())
        );

        jPanel4.add(jPanel20);

        jPanel21.setBackground(new java.awt.Color(255, 255, 255));
        jPanel21.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(204, 204, 204), null));

        jLabel33.setText("jLabel33");

        javax.swing.GroupLayout jPanel21Layout = new javax.swing.GroupLayout(jPanel21);
        jPanel21.setLayout(jPanel21Layout);
        jPanel21Layout.setHorizontalGroup(
            jPanel21Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel21Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel33, javax.swing.GroupLayout.DEFAULT_SIZE, 97, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel21Layout.setVerticalGroup(
            jPanel21Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel21Layout.createSequentialGroup()
                .addContainerGap(75, Short.MAX_VALUE)
                .addComponent(jLabel33)
                .addContainerGap())
        );

        jPanel4.add(jPanel21);

        jLabel10.setText("Level 1");

        jLabel11.setText("Level 2");

        jLabel12.setText("Level 3");

        jLabel13.setText("Level 4");

        jLabel14.setText("Rack A");

        jLabel15.setText("Rack B");

        jLabel16.setText("Rack C");

        jLabel17.setText("Rack D");

        jCheckBox1.setText("Select medicine");

        jCheckBox2.setText("Other items");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(127, 127, 127)
                .addComponent(jLabel14)
                .addGap(88, 88, 88)
                .addComponent(jLabel15)
                .addGap(81, 81, 81)
                .addComponent(jLabel16)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel17)
                .addGap(65, 65, 65))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jCheckBox1)
                        .addGap(18, 18, 18)
                        .addComponent(jCheckBox2))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(jLabel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel12, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addComponent(jLabel13))
                        .addGap(30, 30, 30)
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, 467, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(11, 11, 11)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel14)
                            .addComponent(jLabel15)
                            .addComponent(jLabel16)
                            .addComponent(jLabel17))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(74, 74, 74)
                        .addComponent(jLabel10)
                        .addGap(94, 94, 94)
                        .addComponent(jLabel11)
                        .addGap(85, 85, 85)
                        .addComponent(jLabel12)
                        .addGap(94, 94, 94)
                        .addComponent(jLabel13)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 85, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jCheckBox1)
                    .addComponent(jCheckBox2))
                .addContainerGap())
        );

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        jLabel2.setText("Found");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setText("Cetirizine 10 mg");

        jLabel4.setText("Antihistamine");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel5.setText("Rack B, Level 2");

        jLabel6.setText("Stock: 100 · Price: ₱6.00");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(27, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, 216, Short.MAX_VALUE)
                    .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel6)
                .addContainerGap(10, Short.MAX_VALUE))
        );

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel7.setText("Set location");

        jLabel8.setText("Rack");

        jLabel9.setText("Shelf level");

        jButton1.setBackground(new java.awt.Color(0, 153, 51));
        jButton1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("Save location");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jTextField2)
                    .addComponent(jTextField3)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel9)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(28, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 819, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                        .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 845, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(19, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(21, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    /** One interactive card in the shelf grid. */
    private static class Cell extends JPanel {
        final ShelfDAO.Shelf shelf;
        boolean highlight;
        boolean chosen;
        boolean occupied;
        int itemCount;
        final JLabel codeLabel = new JLabel("", JLabel.CENTER);
        final JLabel statusLabel = new JLabel("", JLabel.CENTER);
        final JLabel countLabel = new JLabel("", JLabel.CENTER);

        // Creates cell with the supplied values and prepares its required state.
        Cell(ShelfDAO.Shelf shelf) {
            super(new BorderLayout(0, 2));
            this.shelf = shelf;
            setOpaque(false);
            setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 8, 8, 8));
            codeLabel.setFont(Theme.font(java.awt.Font.BOLD, 16));
            statusLabel.setFont(Theme.font(java.awt.Font.BOLD, 10));
            countLabel.setFont(Theme.font(java.awt.Font.PLAIN, 11));
            JPanel mid = Theme.clear(new java.awt.GridLayout(0, 1, 0, 2));
            mid.add(codeLabel);
            mid.add(statusLabel);
            mid.add(countLabel);
            add(mid, BorderLayout.CENTER);
            setPreferredSize(new java.awt.Dimension(108, 92));
            setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            updateLabels();
        }

        // Updates the shelf's occupied state and refreshes its visible labels.
        void setOccupancy(int count) {
            this.itemCount = count;
            this.occupied = count > 0;
            updateLabels();
            repaint();
        }

        // Handles the update labels operation for this screen.
        private void updateLabels() {
            codeLabel.setText(shelf.getCode());
            codeLabel.setForeground(Theme.TEXT);
            if (occupied) {
                statusLabel.setText("OCCUPIED");
                statusLabel.setForeground(Theme.GREEN);
                countLabel.setText(itemCount + (itemCount == 1 ? " medicine" : " medicines"));
                countLabel.setForeground(Theme.MUTED);
            } else {
                statusLabel.setText("EMPTY");
                statusLabel.setForeground(Theme.MUTED);
                countLabel.setText("No items");
                countLabel.setForeground(Theme.MUTED);
            }
        }

        // Draws the custom component using its current state.
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fill;
            Color edge;
            if (highlight) {
                fill = new Color(Theme.GREEN.getRed(), Theme.GREEN.getGreen(), Theme.GREEN.getBlue(), 40);
                edge = Theme.GREEN;
            } else if (chosen) {
                fill = Theme.SURFACE;
                edge = Theme.GREEN;
            } else if (occupied) {
                fill = Theme.SURFACE;
                edge = new Color(Theme.GREEN.getRed(), Theme.GREEN.getGreen(), Theme.GREEN.getBlue(), 160);
            } else {
                fill = Theme.PAGE;
                edge = Theme.LINE;
            }
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.setColor(edge);
            g2.setStroke(new java.awt.BasicStroke(chosen || highlight ? 2.2f : occupied ? 1.6f : 1f));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 14, 14);
            // status badge pill at top-right
            String badge = occupied ? "●" : "○";
            g2.setFont(Theme.font(java.awt.Font.BOLD, 10));
            g2.setColor(occupied ? Theme.GREEN : Theme.MUTED);
            g2.drawString(badge, getWidth() - 16, 14);
            g2.dispose();
        }
    }

    private final java.util.Map<String, Cell> cells = new java.util.LinkedHashMap<>();
    private List<ShelfDAO.Shelf> shelves = new ArrayList<>();
    private final JPanel gridHolder = Theme.clear(new BorderLayout());
    private JScrollPane gridScroll;
    private JScrollPane shelfListScroll;
    private String chosenShelf = null;
    private final javax.swing.JTextField finder = new javax.swing.JTextField();
    private final JComboBox<Product> matches = new JComboBox<>();
    private final JComboBox<ShelfDAO.Shelf> shelfBox = new JComboBox<>();
    private final JLabel foundName = new JLabel("Nothing selected");
    private final JLabel foundCategory = new JLabel(" ");
    private final JLabel foundWhere = new JLabel(" ");
    private final JLabel foundStock = new JLabel(" ");
    private final javax.swing.DefaultListModel<String> shelfList = new javax.swing.DefaultListModel<>();
    private final JLabel shelfTitle = new JLabel("Click a shelf to see what is on it");
    private List<Product> products = new ArrayList<>();

    // Updates p with the supplied value.
    private void setup() {
        Theme.search(finder, "Search medicine", this::fillMatches);
        Theme.combo(matches);
        Theme.combo(shelfBox);
        Theme.primary(jButton1).setText("Save location");
        jButton1.addActionListener(e -> saveLocation());
        matches.addActionListener(e -> showFound());

        gridScroll = new JScrollPane(gridHolder);
        gridHolder.setOpaque(false);
        Theme.scroll(gridScroll);
        gridScroll.setBackground(Theme.SURFACE);
        gridScroll.getViewport().setOpaque(true);
        gridScroll.getViewport().setBackground(Theme.SURFACE);
        JPanel gridCard = Theme.card(new BorderLayout());
        gridCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        gridCard.add(gridScroll);

        // right side
        JPanel find = Theme.card(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new java.awt.Insets(3, 0, 3, 0);
        find.add(heading("Find a medicine"), c);
        find.add(finder, c);
        find.add(matches, c);
        foundName.setFont(Theme.font(java.awt.Font.BOLD, 15));
        foundWhere.setFont(Theme.font(java.awt.Font.BOLD, 13));
        foundWhere.setForeground(Theme.GREEN);
        foundCategory.setForeground(Theme.MUTED);
        foundStock.setForeground(Theme.MUTED);
        c.insets = new java.awt.Insets(10, 0, 2, 0);
        find.add(foundName, c);
        c.insets = new java.awt.Insets(1, 0, 1, 0);
        find.add(foundCategory, c);
        find.add(foundWhere, c);
        find.add(foundStock, c);

        JPanel place = Theme.card(new GridBagLayout());
        c.insets = new java.awt.Insets(3, 0, 3, 0);
        place.add(heading("Put it on shelf"), c);
        place.add(shelfBox, c);
        place.add(jButton1, c);

        shelfTitle.setFont(Theme.font(java.awt.Font.BOLD, 12));
        shelfTitle.setForeground(Theme.MUTED);
        javax.swing.JList<String> list = new javax.swing.JList<>(shelfList);
        JPanel onShelf = Theme.card(new BorderLayout(0, 6));
        onShelf.add(shelfTitle, BorderLayout.NORTH);
        shelfListScroll = new JScrollPane(list);
        Theme.list(list, shelfListScroll);
        onShelf.add(shelfListScroll);

        JPanel top = Theme.clear(new GridBagLayout());
        GridBagConstraints stack = new GridBagConstraints();
        stack.gridx = 0;
        stack.weightx = 1;
        stack.fill = GridBagConstraints.HORIZONTAL;
        stack.insets = new java.awt.Insets(0, 0, 10, 0);
        top.add(find, stack);
        top.add(place, stack);
        JPanel right = Theme.clear(new BorderLayout(0, 0));
        right.add(top, BorderLayout.NORTH);
        right.add(onShelf);
        right.setPreferredSize(new java.awt.Dimension(280, 0));

        JPanel body = Theme.clear(new BorderLayout(14, 0));
        body.add(gridCard);
        body.add(right, BorderLayout.EAST);

        javax.swing.JButton add = Theme.primary(new javax.swing.JButton("Add shelf"));
        add.addActionListener(e -> addShelf());
        javax.swing.JButton remove = Theme.secondary(new javax.swing.JButton("Remove shelf"));
        remove.addActionListener(e -> removeShelf());
        // Shelf removal is an Admin-only control; Staff/clients can still view and use the shelf map.
        javax.swing.JComponent shelfActions = util.Session.isAdmin()
                ? UiHelper.row(remove, add)
                : UiHelper.row(add);
        Theme.page(this, jLabel1, "Every shelf has a name like A1, A2 or B3. Find a medicine or set where it goes",
                shelfActions, body, null);

        applyShelfTheme();
        util.AppSettings.get().addListener(this::applyShelfTheme);
    }

    /** Refresh every shelf-map control when Light/Dark Mode changes. */
    private void applyShelfTheme() {
        setOpaque(true);
        setBackground(Theme.PAGE);
        finder.setBackground(Theme.SURFACE);
        finder.setForeground(Theme.TEXT);
        finder.setCaretColor(Theme.TEXT);
        Theme.combo(matches);
        Theme.combo(shelfBox);
        Theme.primary(jButton1);

        jLabel1.setForeground(Theme.TEXT);
        foundName.setForeground(Theme.TEXT);
        foundCategory.setForeground(Theme.MUTED);
        foundWhere.setForeground(Theme.GREEN);
        foundStock.setForeground(Theme.MUTED);
        shelfTitle.setForeground(Theme.MUTED);

        if (gridScroll != null) {
            Theme.scroll(gridScroll);
            gridScroll.setBackground(Theme.SURFACE);
            gridScroll.getViewport().setOpaque(true);
            gridScroll.getViewport().setBackground(Theme.SURFACE);
        }
        if (shelfListScroll != null) {
            Theme.list((javax.swing.JList<?>) shelfListScroll.getViewport().getView(), shelfListScroll);
            shelfListScroll.setBackground(Theme.SURFACE);
            shelfListScroll.getViewport().setOpaque(true);
            shelfListScroll.getViewport().setBackground(Theme.SURFACE);
        }

        Theme.restyleTree(this);

        // Reapply the shelf screen's live palette after the recursive pass.
        // The generic tree restyler also touches custom cards and scroll panes.
        setBackground(Theme.PAGE);
        finder.setOpaque(true);
        finder.setBackground(Theme.SURFACE);
        finder.setForeground(Theme.TEXT);
        finder.setCaretColor(Theme.TEXT);
        Theme.combo(matches);
        Theme.combo(shelfBox);
        Theme.primary(jButton1);
        jLabel1.setForeground(Theme.TEXT);
        foundName.setForeground(Theme.TEXT);
        foundCategory.setForeground(Theme.MUTED);
        foundWhere.setForeground(Theme.GREEN);
        foundStock.setForeground(Theme.MUTED);
        shelfTitle.setForeground(Theme.MUTED);

        // restyleTree also visits scroll panes; reapply the intended card surface
        // after the recursive pass so the shelf canvas never flashes white.
        if (gridScroll != null) {
            gridScroll.setBorder(javax.swing.BorderFactory.createEmptyBorder());
            gridScroll.setOpaque(false);
            gridScroll.getViewport().setOpaque(true);
            gridScroll.getViewport().setBackground(Theme.SURFACE);
            gridHolder.setOpaque(false);
        }
        if (shelfListScroll != null) {
            shelfListScroll.setBorder(javax.swing.BorderFactory.createEmptyBorder());
            shelfListScroll.setOpaque(false);
            shelfListScroll.getViewport().setOpaque(true);
            shelfListScroll.getViewport().setBackground(Theme.SURFACE);
        }

        // Custom-painted shelf cells read the live palette; refresh their text too.
        for (Cell cell : cells.values()) {
            cell.updateLabels();
            cell.repaint();
        }
        revalidate();
        repaint();
    }

    // Handles the heading operation for this screen.
    private JLabel heading(String text) {
        JLabel label = new JLabel(text, JLabel.CENTER);
        label.setFont(Theme.font(java.awt.Font.BOLD, 12));
        label.setForeground(Theme.MUTED);
        return label;
    }

    /** Builds one box for each shelf, a row for each rack letter. */

    private void buildGrid() {
        cells.clear();
        JPanel grid = Theme.clear(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new java.awt.Insets(4, 4, 4, 4);
        g.anchor = GridBagConstraints.NORTHWEST;
        int row = -1;
        int col = 0;
        String lastRack = "";
        for (ShelfDAO.Shelf shelf : shelves) {
            if (!shelf.getRack().equals(lastRack)) {
                lastRack = shelf.getRack();
                row++;
                col = 0;
            }
            Cell cell = new Cell(shelf);
            cell.addMouseListener(new java.awt.event.MouseAdapter() {
                // Handles the mouse clicked operation for this screen.
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    chooseCell(shelf.getCode());
                }
            });
            g.gridx = col++;
            g.gridy = row;
            grid.add(cell, g);
            cells.put(shelf.getCode(), cell);
        }
        // pushes the boxes to the top left
        g.gridx = 99;
        g.gridy = 99;
        g.weightx = 1;
        g.weighty = 1;
        grid.add(new JLabel(), g);
        gridHolder.removeAll();
        gridHolder.add(grid);
        gridHolder.revalidate();
        gridHolder.repaint();
    }

    // Reloads the latest data and refreshes the displayed controls.
    @Override
    public void refresh() {
        try {
            shelves = new ShelfDAO().findAll();
            products = new ProductDAO().search("");
        } catch (SQLException e) {
            UiHelper.error(this, e);
            return;
        }
        buildGrid();
        Object keep = shelfBox.getSelectedItem();
        shelfBox.removeAllItems();
        for (ShelfDAO.Shelf shelf : shelves) {
            shelfBox.addItem(shelf);
        }
        for (Cell cell : cells.values()) {
            List<Product> here = productsAt(cell.shelf);
            cell.setOccupancy(here.size());
            cell.chosen = cell.shelf.getCode().equals(chosenShelf);
            cell.updateLabels();
        }
        if (chosenShelf != null && cells.containsKey(chosenShelf)) {
            chooseCell(chosenShelf);
        } else {
            chosenShelf = null;
            shelfList.clear();
            shelfTitle.setText("Click a shelf to see what is on it");
        }
        fillMatches();
    }

    // Handles the products at operation for this screen.
    private List<Product> productsAt(ShelfDAO.Shelf shelf) {
        List<Product> list = new ArrayList<>();
        for (Product p : products) {
            if (shelf.getRack().equals(p.getRack()) && p.getShelfLevel() == shelf.getNumber()) {
                list.add(p);
            }
        }
        return list;
    }

    // Handles the fill matches operation for this screen.
    private void fillMatches() {
        Product keep = (Product) matches.getSelectedItem();
        String typed = finder.getText();
        java.awt.event.ActionListener[] listeners = matches.getActionListeners();
        for (java.awt.event.ActionListener l : listeners) {
            matches.removeActionListener(l);
        }
        matches.removeAllItems();
        for (Product p : products) {
            if (Theme.matchesAll(p.getName() + " " + p.getCategory() + " " + p.getLocation(), typed)) {
                matches.addItem(p);
                if (keep != null && keep.getId() == p.getId() && typed.trim().isEmpty()) {
                    matches.setSelectedItem(p);
                }
            }
        }
        for (java.awt.event.ActionListener l : listeners) {
            matches.addActionListener(l);
        }
        showFound();
    }

    /** Called from the Medicines screen: open with this medicine already found. */

    public void show(Product product) {
        refresh();
        finder.setText("");
        for (int i = 0; i < matches.getItemCount(); i++) {
            if (matches.getItemAt(i).getId() == product.getId()) {
                matches.setSelectedIndex(i);
            }
        }
        showFound();
    }

    // Displays the requested information to the user.
    private void showFound() {
        for (Cell cell : cells.values()) {
            cell.highlight = false;
        }
        Product p = (Product) matches.getSelectedItem();
        if (p == null) {
            foundName.setText(finder.getText().trim().isEmpty() ? "Nothing selected" : "Not found");
            foundCategory.setText(" ");
            foundWhere.setText(" ");
            foundStock.setText(" ");
        } else {
            foundName.setText(p.getName());
            foundCategory.setText(p.getCategory());
            foundWhere.setText(p.getRack() == null ? "Shelf not set yet" : "Shelf " + p.getLocation());
            foundStock.setText("Stock: " + p.getStock() + " · Price: ₱" + p.getPrice());
            Cell cell = p.getRack() == null ? null : cells.get(p.getLocation());
            if (cell != null) {
                cell.highlight = true;
                for (int i = 0; i < shelfBox.getItemCount(); i++) {
                    if (shelfBox.getItemAt(i).getCode().equals(p.getLocation())) {
                        shelfBox.setSelectedIndex(i);
                    }
                }
            }
        }
        repaint();
    }

    // Handles the choose cell operation for this screen.
    private void chooseCell(String code) {
        for (Cell cell : cells.values()) {
            cell.chosen = false;
        }
        Cell cell = cells.get(code);
        if (cell == null) {
            return;
        }
        chosenShelf = code;
        cell.chosen = true;
        List<Product> here = productsAt(cell.shelf);
        if (here.isEmpty()) {
            shelfTitle.setText("Shelf " + code + " · empty");
            shelfList.clear();
            shelfList.addElement("Nothing stored on this shelf yet");
        } else {
            shelfTitle.setText("Shelf " + code + " · " + here.size()
                    + (here.size() == 1 ? " medicine" : " medicines"));
            shelfList.clear();
            dao.BatchDAO batches = new dao.BatchDAO();
            int nearDays = util.AppSettings.get().getNearExpiryDays();
            for (Product p : here) {
                String expiryNote = expiryStatus(batches, p, nearDays);
                shelfList.addElement(p.getName() + "  ·  stock " + p.getStock() + "  ·  " + expiryNote);
            }
        }
        repaint();
    }

    /** Nearest sellable batch expiry label for a product on the shelf list. */

    private static String expiryStatus(dao.BatchDAO batches, Product p, int nearDays) {
        try {
            java.time.LocalDate nearest = null;
            boolean anyExpired = false;
            for (model.Batch b : batches.findByProduct(p.getId())) {
                if (b.getQuantity() <= 0) {
                    continue;
                }
                if (b.isExpired()) {
                    anyExpired = true;
                    continue;
                }
                if (b.getExpiryDate() == null) {
                    continue;
                }
                if (nearest == null || b.getExpiryDate().isBefore(nearest)) {
                    nearest = b.getExpiryDate();
                }
            }
            if (nearest != null) {
                long days = java.time.temporal.ChronoUnit.DAYS.between(java.time.LocalDate.now(), nearest);
                if (days <= nearDays) {
                    return "near expiry (" + nearest + ")";
                }
                return "expires " + nearest;
            }
            if (anyExpired && p.getStock() <= 0) {
                return "expired stock only";
            }
            return p.requiresExpiry() ? "no sellable batch" : "no expiry";
        } catch (SQLException e) {
            return "stock " + p.getStock();
        }
    }

    // Saves the supplied values to the configured data store.
    private void saveLocation() {
        Product p = (Product) matches.getSelectedItem();
        ShelfDAO.Shelf shelf = (ShelfDAO.Shelf) shelfBox.getSelectedItem();
        if (p == null || shelf == null) {
            UiHelper.warn(this, "Find and choose a medicine first.");
            return;
        }
        try {
            new ProductDAO().setLocation(p.getId(), shelf.getRack(), shelf.getNumber());
            UiHelper.info(this, p.getName() + " is now on shelf " + shelf.getCode() + ".");
            int id = p.getId();
            refresh();
            for (int i = 0; i < matches.getItemCount(); i++) {
                if (matches.getItemAt(i).getId() == id) {
                    matches.setSelectedIndex(i);
                }
            }
            showFound();
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    /** Asks for a rack letter and a number, then adds that shelf, for example C5. */

    private void addShelf() {
        String rackDefault = chosenShelf == null ? "A" : chosenShelf.substring(0, 1);
        javax.swing.JTextField rack = new javax.swing.JTextField(rackDefault, 3);
        Theme.field(rack, null);
        javax.swing.JSpinner number = new javax.swing.JSpinner(new javax.swing.SpinnerNumberModel(nextNumber(rackDefault), 1, 99, 1));
        Theme.spinner(number);
        rack.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {

            // Handles the update operation for this screen.
            private void update() {
                String letter = rack.getText().trim().toUpperCase();
                if (letter.length() == 1 && Character.isLetter(letter.charAt(0))) {
                    number.setValue(nextNumber(letter));
                }
            }
            // Handles the insert update operation for this screen.
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) { update(); }
            // Removes the selected record while enforcing the applicable rules.
            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) { update(); }
            // Handles the changed update operation for this screen.
            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) { update(); }
        });
        JPanel form = new JPanel(new java.awt.GridLayout(0, 2, 10, 8));
        form.add(new JLabel("Rack letter (A-Z)"));
        form.add(rack);
        form.add(new JLabel("Shelf number"));
        form.add(number);
        int answer = javax.swing.JOptionPane.showConfirmDialog(this, form, "Add shelf",
                javax.swing.JOptionPane.OK_CANCEL_OPTION, javax.swing.JOptionPane.PLAIN_MESSAGE);
        if (answer != javax.swing.JOptionPane.OK_OPTION) {
            return;
        }
        String letter = rack.getText().trim().toUpperCase();
        if (letter.length() != 1 || !Character.isLetter(letter.charAt(0)) || letter.charAt(0) > 'Z') {
            UiHelper.warn(this, "Rack must be one letter from A to Z.");
            return;
        }
        int n = (Integer) number.getValue();
        try {
            if (new ShelfDAO().add(letter, n)) {
                chosenShelf = letter + n;
                refresh();
                UiHelper.info(this, "Shelf " + letter + n + " added.");
            } else {
                UiHelper.warn(this, "Shelf " + letter + n + " already exists.");
            }
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    /** The next free number on a rack, so A4 is followed by A5. */

    private int nextNumber(String rackLetter) {
        int max = 0;
        for (ShelfDAO.Shelf shelf : shelves) {
            if (shelf.getRack().equalsIgnoreCase(rackLetter)) {
                max = Math.max(max, shelf.getNumber());
            }
        }
        return Math.min(max + 1, 99);
    }

    // Removes the selected record while enforcing the applicable rules.
    private void removeShelf() {
        if (chosenShelf == null) {
            UiHelper.warn(this, "Click the shelf you want to remove first.");
            return;
        }
        if (!UiHelper.confirm(this, "Remove shelf " + chosenShelf + "?")) {
            return;
        }
        try {
            if (new ShelfDAO().remove(chosenShelf.substring(0, 1), Integer.parseInt(chosenShelf.substring(1)))) {
                chosenShelf = null;
                refresh();
            } else {
                UiHelper.warn(this, "Shelf " + chosenShelf + " still has medicines on it. Move them to another shelf first.");
            }
        } catch (SecurityException e) {
            UiHelper.warn(this, "Only an Admin can remove shelves. Log in using an Admin account.");
        } catch (SQLException e) {
            UiHelper.error(this, e);
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JCheckBox jCheckBox1;
    private javax.swing.JCheckBox jCheckBox2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel16;
    private javax.swing.JPanel jPanel17;
    private javax.swing.JPanel jPanel18;
    private javax.swing.JPanel jPanel19;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel20;
    private javax.swing.JPanel jPanel21;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    // End of variables declaration//GEN-END:variables
}
