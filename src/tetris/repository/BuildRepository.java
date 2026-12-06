package tetris.repository;

import tetris.domain.TetrisBuild;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class BuildRepository {

    public Map<String, String> selectCategories() throws Exception {
        Map<String, String> map = new LinkedHashMap<>();
        String sql = "SELECT category_id, category_name FROM build_category ORDER BY category_id";

        Connection conn = JDBCConnector.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql);
        ResultSet rs = pstmt.executeQuery();

        while (rs.next()) {
            map.put(rs.getString("category_name"), rs.getString("category_id"));
        }

        rs.close();
        pstmt.close();
        conn.close();
        return map;
    }

    public ArrayList<TetrisBuild> selectAllBuilds() throws Exception {
        ArrayList<TetrisBuild> list = new ArrayList<>();
        String sql = "SELECT b.build_id, b.category_id, c.category_name, b.title, " +
                "b.difficulty, b.key_sequence, b.summary, b.created_at " +
                "FROM tetris_build b, build_category c " +
                "WHERE b.category_id = c.category_id " +
                "ORDER BY b.build_id";

        Connection conn = JDBCConnector.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql);
        ResultSet rs = pstmt.executeQuery();

        while (rs.next()) {
            list.add(new TetrisBuild(
                    rs.getString("build_id"),
                    rs.getString("category_id"),
                    rs.getString("category_name"),
                    rs.getString("title"),
                    rs.getString("difficulty"),
                    rs.getString("key_sequence"),
                    rs.getString("summary"),
                    rs.getDate("created_at")
            ));
        }

        rs.close();
        pstmt.close();
        conn.close();
        return list;
    }

    public ArrayList<String[]> selectStepsByBuildId(String buildId) throws Exception {
        ArrayList<String[]> steps = new ArrayList<>();
        String sql = "SELECT step_id, step_no, mino_type, rotation_dir, action_guide " +
                "FROM build_step WHERE build_id = ? ORDER BY step_no";

        Connection conn = JDBCConnector.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setString(1, buildId);
        ResultSet rs = pstmt.executeQuery();

        while (rs.next()) {
            steps.add(new String[]{
                    rs.getString("step_id"),
                    String.valueOf(rs.getInt("step_no")),
                    rs.getString("mino_type"),
                    rs.getString("rotation_dir"),
                    rs.getString("action_guide")
            });
        }

        rs.close();
        pstmt.close();
        conn.close();
        return steps;
    }

    public int insertBuild(TetrisBuild build) throws Exception {
        String sql = "INSERT INTO tetris_build(build_id, category_id, title, difficulty, key_sequence, summary, created_at) " +
                "VALUES(?, ?, ?, ?, ?, ?, SYSDATE)";

        Connection conn = JDBCConnector.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql);

        pstmt.setString(1, build.getBuildId());
        pstmt.setString(2, build.getCategoryId());
        pstmt.setString(3, build.getTitle());
        pstmt.setString(4, build.getDifficulty());
        pstmt.setString(5, build.getKeySequence());
        pstmt.setString(6, build.getSummary());

        int result = pstmt.executeUpdate();

        pstmt.close();
        conn.close();
        return result;
    }

    public int updateBuild(TetrisBuild build) throws Exception {
        String sql = "UPDATE tetris_build SET category_id = ?, title = ?, difficulty = ?, " +
                "key_sequence = ?, summary = ? WHERE build_id = ?";

        Connection conn = JDBCConnector.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql);

        pstmt.setString(1, build.getCategoryId());
        pstmt.setString(2, build.getTitle());
        pstmt.setString(3, build.getDifficulty());
        pstmt.setString(4, build.getKeySequence());
        pstmt.setString(5, build.getSummary());
        pstmt.setString(6, build.getBuildId());

        int result = pstmt.executeUpdate();

        pstmt.close();
        conn.close();
        return result;
    }

    public int deleteBuild(String buildId) throws Exception {
        String deleteStepSql = "DELETE FROM build_step WHERE build_id = ?";
        String deleteBuildSql = "DELETE FROM tetris_build WHERE build_id = ?";

        Connection conn = JDBCConnector.getConnection();

        PreparedStatement psStep = conn.prepareStatement(deleteStepSql);
        psStep.setString(1, buildId);
        psStep.executeUpdate();
        psStep.close();

        PreparedStatement psBuild = conn.prepareStatement(deleteBuildSql);
        psBuild.setString(1, buildId);
        int result = psBuild.executeUpdate();
        psBuild.close();

        conn.close();
        return result;
    }

    public ArrayList<TetrisBuild> searchBuilds(String buildId, String categoryId, String title,
                                               String difficulty, String keySequence, String summary,
                                               boolean filterCategory) throws Exception {
        ArrayList<TetrisBuild> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT b.build_id, b.category_id, c.category_name, b.title, " +
                        "b.difficulty, b.key_sequence, b.summary, b.created_at " +
                        "FROM tetris_build b, build_category c " +
                        "WHERE b.category_id = c.category_id "
        );

        ArrayList<Object> params = new ArrayList<>();

        if (buildId != null && !buildId.isEmpty()) {
            sql.append("AND b.build_id LIKE ? ");
            params.add("%" + buildId + "%");
        }
        if (filterCategory && categoryId != null && !categoryId.isEmpty()) {
            sql.append("AND b.category_id = ? ");
            params.add(categoryId);
        }
        if (title != null && !title.isEmpty()) {
            sql.append("AND b.title LIKE ? ");
            params.add("%" + title + "%");
        }
        if (difficulty != null && !difficulty.isEmpty() && !"전체".equals(difficulty)) {
            sql.append("AND b.difficulty = ? ");
            params.add(difficulty);
        }
        if (keySequence != null && !keySequence.isEmpty()) {
            sql.append("AND b.key_sequence LIKE ? ");
            params.add("%" + keySequence + "%");
        }
        if (summary != null && !summary.isEmpty()) {
            sql.append("AND b.summary LIKE ? ");
            params.add("%" + summary + "%");
        }

        sql.append("ORDER BY b.build_id");

        Connection conn = JDBCConnector.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql.toString());

        for (int i = 0; i < params.size(); i++) {
            pstmt.setObject(i + 1, params.get(i));
        }

        ResultSet rs = pstmt.executeQuery();

        while (rs.next()) {
            list.add(new TetrisBuild(
                    rs.getString("build_id"),
                    rs.getString("category_id"),
                    rs.getString("category_name"),
                    rs.getString("title"),
                    rs.getString("difficulty"),
                    rs.getString("key_sequence"),
                    rs.getString("summary"),
                    rs.getDate("created_at")
            ));
        }

        rs.close();
        pstmt.close();
        conn.close();
        return list;
    }
}