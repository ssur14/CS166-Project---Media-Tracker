import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MediaManagementForm extends JFrame {
    public MediaManagementForm(int userID, boolean admin) {
        setTitle("Media Tracker");
        setSize(350, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(0, 1, 5, 5));


        // works button
        JButton worksButton = new JButton("Works");
        worksButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                WorkManagementForm form = new WorkManagementForm(userID, admin);
                form.setVisible(true);
            }
        });
        add(worksButton);


        // lists button
        JButton listsButton = new JButton("Lists");
        listsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ListManagementForm form = new ListManagementForm(userID);
                form.setVisible(true);
            }
        });
        add(listsButton);


        // reports button
        JButton reportsButton = new JButton("Stats and Recommendations");
        reportsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ReportForm form = new ReportForm(userID);
                form.setVisible(true);
            }
        });
        add(reportsButton);


        // my account button
        JButton accountButton = new JButton("My Account");
        accountButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                AccountForm form = new AccountForm(userID);
                form.setVisible(true);
            }
        });
        add(accountButton);


        // admin button
        if (admin) {
            JButton adminButton = new JButton("Admin");
            adminButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    AdminForm form = new AdminForm(userID);
                    form.setVisible(true);
                }
            });
            add(adminButton);
        }
    }
}