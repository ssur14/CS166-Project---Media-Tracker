import java.awt.BorderLayout;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import org.postgresql.util.PSQLException;
import org.postgresql.util.ServerErrorMessage;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;



// shared layout and database helpers for all the forms
public class BaseForm extends JFrame {
    private final JPanel fields = new JPanel(new GridLayout(0, 4, 5, 5));
    private final JPanel buttons = new JPanel(new GridLayout(0, 5, 5, 5));
    private final JTable table = new JTable();
    private final List<JTextField> allFields = new ArrayList<>();

    public BaseForm(String title) {
        setTitle(title);
        
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1100, screen.width), Math.min(700, screen.height));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        add(fields, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    // helper funcs
    protected JTextField field(String label) {
        JTextField field = new JTextField(12);
        fields.add(new JLabel(label));
        fields.add(field);
        allFields.add(field);
        return field;
    }

    // empties every box, so text left from a previous action can't change the next one
    protected void clearFields() {
        for (JTextField box : allFields) {
            box.setText("");
        }
    }

    protected void button(String label, Runnable action) {
    JButton newButton = new JButton(label);
    newButton.addActionListener(new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                action.run();
            } catch (NumberFormatException ex) {
                message("IDs, years, units, progress and ratings must be numbers.");
            }
        }
    });
    buttons.add(newButton);
}

    protected String text(JTextField field) {
        String value = field.getText().trim();
        if (value.isEmpty()) {
            return null;
        }
        return value;
    }

    protected Integer number(JTextField field) {
        String value = text(field);
        if (value == null) {
            return null;
        }
        return Integer.valueOf(value);
    }

    protected PreparedStatement prepare(Connection conn, String sql, Object[] values) throws SQLException {
        PreparedStatement stmt = conn.prepareStatement(sql);
        for (int i = 0; i < values.length; i++) {
            if (values[i] == null) stmt.setNull(i + 1, Types.OTHER);
            else stmt.setObject(i + 1, values[i]);
        }
        return stmt;
    }

    protected void change(String sql, Object... values) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = prepare(conn, sql, values)) {

            int rowsChanged = stmt.executeUpdate();
            if (rowsChanged > 0) {
                message("Success.");
            } else {
                message("Nothing changed: not found, still in use, or not allowed.");
            }
        } catch (SQLException ex) {
            message(explain(ex));
        }
    }

    protected void show(String sql, Object... values) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = prepare(conn, sql, values);
             ResultSet rs = stmt.executeQuery()) {

            ResultSetMetaData meta = rs.getMetaData();
            int columnCount = meta.getColumnCount();
            DefaultTableModel model = new DefaultTableModel();

            for (int i = 1; i <= columnCount; i++) {
                model.addColumn(meta.getColumnLabel(i));
            }

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                for (int i = 1; i <= columnCount; i++) {
                    row.add(rs.getObject(i));
                }
                model.addRow(row);
            }

            table.setModel(model);
            if (model.getRowCount() == 0) {
                message("No records found.");
            }
        } catch (SQLException ex) {
            message(explain(ex));
        }
    }

    // runs a query that returns one number (like a COUNT) so a form can check before it changes anything
    // returns -1 if the query fails
    protected int count(String sql, Object... values) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = prepare(conn, sql, values);
             ResultSet rs = stmt.executeQuery()) {

            rs.next();
            return rs.getInt(1);
        } catch (SQLException ex) {
            message(explain(ex));
            return -1;
        }
    }

    // true if the query's count is above 0, otherwise shows the given message and returns false
    protected boolean exists(String notFoundMessage, String sql, Object... values) {
        int found = count(sql, values);
        if (found == 0) {
            message(notFoundMessage);
        }
        return found > 0;
    }

    // yes/no popup, returns true if the user clicks yes
    protected boolean askYesNo(String question) {
        int answer = JOptionPane.showConfirmDialog(this, question, "Confirm", JOptionPane.YES_NO_OPTION);
        return answer == JOptionPane.YES_OPTION;
    }

    protected void message(String text) {
        JOptionPane.showMessageDialog(this, text);
    }


    // checks in each method utside this file are more descriptive, but thisi is a fail safe for errors
    private String explain(SQLException e) {
        String code = String.valueOf(e.getSQLState());

        if (code.equals("23505")) {
            return "That record already exists.";
        }
        
        if (code.equals("23503")) {
            return "A referenced record does not exist, or this record is still in use.";
        }

        if (code.equals("23502")) {
            return "A required field is missing.";
        }

        if (code.equals("23514")) {
            return "A value is outside the allowed range or choices.";
        }

        // P0001 is a rule raised by one of our triggers, its message is already written for the user
        if (code.equals("P0001") && e instanceof PSQLException) {
            ServerErrorMessage server = ((PSQLException) e).getServerErrorMessage();
            if (server != null) {
                return server.getMessage();
            }
        }
        return "Database error: " + e.getMessage();
    }



    // removes some input options from regular user's view"
    protected void hide(JTextField field) {
        int i = java.util.Arrays.asList(fields.getComponents()).indexOf(field);
        fields.remove(i);      // text box
        fields.remove(i - 1);  // label
    }

}