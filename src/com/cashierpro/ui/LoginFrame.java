package com.cashierpro.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import com.cashierpro.model.*;

public class LoginFrame extends JFrame {
    private final JTextField txtUser;
    private final JPasswordField txtPass;

    public LoginFrame() {
        setTitle(Theme.APP_NAME + " • Login Kasir");
        setSize(440, 410);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG_CANVAS);

        // Header Identitas Kafe
        JPanel headerWrap = new JPanel(new BorderLayout());
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 4));
        header.setBackground(Theme.BRAND_PRIMARY);
        header.setBorder(new EmptyBorder(22, 26, 20, 26));

        JLabel lblBrand = new JLabel(Theme.APP_NAME, SwingConstants.CENTER);
        lblBrand.setFont(new Font(Theme.FONT_TITLE.getFamily(), Font.BOLD, 20));
        lblBrand.setForeground(Theme.SURFACE);

        JLabel lblSub = new JLabel("Sistem kasir kafe",  SwingConstants.CENTER);
        lblSub.setFont(Theme.FONT_REGULAR);
        lblSub.setForeground(Theme.TEXT_ON_DARK);

        header.add(lblBrand);
        header.add(lblSub);

        JPanel accentBar = new JPanel();
        accentBar.setBackground(Theme.BRAND_ACCENT);
        accentBar.setPreferredSize(new Dimension(0, 4));

        headerWrap.add(header, BorderLayout.CENTER);
        headerWrap.add(accentBar, BorderLayout.SOUTH);
        root.add(headerWrap, BorderLayout.NORTH);

        // Form Login
        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(Theme.SURFACE);
        formCard.setBorder(new EmptyBorder(24, 30, 18, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 5, 0);
        JLabel lblUser = new JLabel("Username / ID Kasir");
        lblUser.setFont(Theme.FONT_BOLD);
        lblUser.setForeground(Theme.TEXT_PRIMARY);
        formCard.add(lblUser, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 14, 0);
        txtUser = Theme.createInputField("admin");
        formCard.add(txtUser, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 5, 0);
        JLabel lblPass = new JLabel("PIN / Password");
        lblPass.setFont(Theme.FONT_BOLD);
        lblPass.setForeground(Theme.TEXT_PRIMARY);
        formCard.add(lblPass, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 20, 0);
        txtPass = Theme.createPasswordField("admin");
        txtPass.addActionListener(e -> doLogin());
        formCard.add(txtPass, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 0, 0);
        JButton btnLogin = Theme.createButton("Buka Shift / Masuk", Theme.BRAND_PRIMARY);
        btnLogin.setFont(Theme.FONT_SUBTITLE);
        btnLogin.setBorder(new EmptyBorder(11, 16, 11, 16));
        btnLogin.addActionListener(e -> doLogin());
        formCard.add(btnLogin, gbc);

        root.add(formCard, BorderLayout.CENTER);

        // Footer Quick-Fill Akun Demo
        JPanel footer = new JPanel(new BorderLayout(8, 0));
        footer.setBackground(Theme.BG_CANVAS);
        footer.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 0, 0, Theme.BORDER_COLOR),
                new EmptyBorder(10, 20, 10, 20)
        ));

        JLabel lblDemo = new JLabel("Demo: admin/admin • kasir/1234");
        lblDemo.setFont(Theme.FONT_SMALL);
        lblDemo.setForeground(Theme.TEXT_MUTED);

        JPanel quickBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        quickBtns.setOpaque(false);

        JButton btnAdmin = Theme.createOutlineButton("Admin", Theme.BRAND_PRIMARY);
        btnAdmin.setFont(Theme.FONT_SMALL_BOLD);
        btnAdmin.setBorder(new CompoundBorder(new LineBorder(Theme.INPUT_BORDER, 1, true), new EmptyBorder(4, 10, 4, 10)));
        btnAdmin.addActionListener(e -> {
            txtUser.setText("admin");
            txtPass.setText("admin");
        });

        JButton btnKasir = Theme.createOutlineButton("Kasir", Theme.BRAND_ACCENT);
        btnKasir.setFont(Theme.FONT_SMALL_BOLD);
        btnKasir.setBorder(new CompoundBorder(new LineBorder(Theme.INPUT_BORDER, 1, true), new EmptyBorder(4, 10, 4, 10)));
        btnKasir.addActionListener(e -> {
            txtUser.setText("kasir");
            txtPass.setText("1234");
        });

        quickBtns.add(btnAdmin);
        quickBtns.add(btnKasir);

        footer.add(lblDemo, BorderLayout.WEST);
        footer.add(quickBtns, BorderLayout.EAST);
        root.add(footer, BorderLayout.SOUTH);

        add(root);
    }

    private void doLogin() {
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword()).trim();

        User loggedInUser = null;
        if (user.equalsIgnoreCase("admin") && pass.equals("admin")) {
            loggedInUser = new AdminUser("Admin");
        } else if (user.equalsIgnoreCase("kasir") && pass.equals("1234")) {
            loggedInUser = new CashierUser("Kasir");
        }

        if (loggedInUser != null) {
            dispose();
            new MainFrame(loggedInUser).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Username atau password tidak sesuai.",
                    "Login Gagal",
                    JOptionPane.ERROR_MESSAGE);
            txtPass.selectAll();
            txtPass.requestFocusInWindow();
        }
    }
}