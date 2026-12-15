package dao;

import db.DBconnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Looks for medicines in the cart that should not be sold together without a pharmacist check. */
public class InteractionDAO {

    /** One conflicting pair: indexes into the list that was checked, plus the warning. */
    public static class Conflict {
        public final int first;
        public final int second;
        public final String warning;

        // Creates conflict with the supplied values and prepares its required state.
        Conflict(int first, int second, String warning) {
            this.first = first;
            this.second = second;
            this.warning = warning;
        }
    }

    /** Checks every pair of medicine names against the drug_interactions table. */

    public List<Conflict> check(List<String> names) throws SQLException {
        List<Conflict> found = new ArrayList<>();
        if (names.size() < 2) {
            return found;
        }
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement("SELECT drug_a, drug_b, warning FROM drug_interactions");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String a = rs.getString(1).toLowerCase();
                String b = rs.getString(2).toLowerCase();
                for (int i = 0; i < names.size(); i++) {
                    for (int j = i + 1; j < names.size(); j++) {
                        String x = names.get(i).toLowerCase();
                        String y = names.get(j).toLowerCase();
                        if ((x.contains(a) && y.contains(b)) || (x.contains(b) && y.contains(a))) {
                            found.add(new Conflict(i, j, rs.getString(3)));
                        }
                    }
                }
            }
        }
        return found;
    }
}
