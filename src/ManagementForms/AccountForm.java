import javax.swing.JTextField;

public class AccountForm extends BaseForm {
    private final JTextField emailField = field("New email:");
    private final JTextField passwordField = field("New password:");

    public AccountForm(int userID) {
        super("My Account");

        button("View Account", new Runnable() {
            @Override
            public void run() {
                String sql = "SELECT username, email, joinDate, role " 
                            + "FROM appUser WHERE userID = ?";
                show(sql, userID);
            }
        });

        button("Update Account", new Runnable() {
            @Override
            public void run() {
                String newEmail = text(emailField);
                String newPassword = text(passwordField);

                String sql = "UPDATE appUser "
                            + "SET email = COALESCE(?, email), password = COALESCE(?, password) "
                            + "WHERE userID = ?";
                change(sql, newEmail, newPassword, userID);
            }
        });
    }
}