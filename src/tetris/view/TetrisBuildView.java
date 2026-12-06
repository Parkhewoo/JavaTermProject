package tetris.view;

import tetris.controller.TetrisController;
import tetris.domain.TetrisBuild;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class TetrisBuildView extends JFrame {

    private final TetrisController controller;
    private final Map<String, String> categoryMap = new LinkedHashMap<>();

    private final JTextField txtBuildId = new JTextField(10);
    private final JComboBox<String> cmbCategory = new JComboBox<>();
    private final JTextField txtTitle = new JTextField(18);
    private final JComboBox<String> cmbDifficulty = new JComboBox<>(new String[]{"전체", "초급", "중급", "고급"});
    private final JTextField txtKeySequence = new JTextField(20);
    private final JTextArea txtSummary = new JTextArea(2, 30);

    private final DefaultTableModel buildModel;
    private final JTable buildTable;

    private final DefaultTableModel stepModel;
    private final JTable stepTable;

    private final JCheckBox chkCategory = new JCheckBox("분류 조건 적용");

    public TetrisBuildView(TetrisController controller) {
        this.controller = controller;

        setTitle("테트리스 빌드 관리 시스템");
        setSize(960, 640);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        add(createTopPanel(), BorderLayout.NORTH);

        buildModel = new DefaultTableModel(
                new String[]{"빌드ID", "분류ID", "분류명", "빌드명", "난이도", "키 시퀀스", "요약"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        buildTable = new JTable(buildModel);
        buildTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        buildTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selectRowToForm();
            }
        });

        stepModel = new DefaultTableModel(
                new String[]{"단계ID", "순서", "미노", "회전방향", "배치 가이드"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        stepTable = new JTable(stepModel);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(buildTable),
                new JScrollPane(stepTable)
        );
        splitPane.setDividerLocation(300);
        add(splitPane, BorderLayout.CENTER);

        add(createBottomPanel(), BorderLayout.SOUTH);

        loadCategoryCombo();
        refreshBuilds();
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("빌드 입력 / 수정"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("빌드ID:"), gbc);
        gbc.gridx = 1;
        panel.add(txtBuildId, gbc);

        gbc.gridx = 2;
        panel.add(new JLabel("분류:"), gbc);
        gbc.gridx = 3;
        panel.add(cmbCategory, gbc);

        gbc.gridx = 4;
        panel.add(new JLabel("난이도:"), gbc);
        gbc.gridx = 5;
        panel.add(cmbDifficulty, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("빌드명:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        panel.add(txtTitle, gbc);

        gbc.gridx = 3; gbc.gridwidth = 1;
        panel.add(new JLabel("키 시퀀스:"), gbc);
        gbc.gridx = 4; gbc.gridwidth = 2;
        panel.add(txtKeySequence, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 1;
        panel.add(new JLabel("요약:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 5;
        panel.add(new JScrollPane(txtSummary), gbc);

        return panel;
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));

        JButton btnInsert = new JButton("등록");
        JButton btnSelect = new JButton("조회");
        JButton btnUpdate = new JButton("수정");
        JButton btnDelete = new JButton("삭제");
        JButton btnClear = new JButton("초기화");

        btnInsert.addActionListener(e -> handleInsert());
        btnSelect.addActionListener(e -> refreshBuilds());
        btnUpdate.addActionListener(e -> handleUpdate());
        btnDelete.addActionListener(e -> handleDelete());
        btnClear.addActionListener(e -> clearForm());

        panel.add(btnInsert);
        panel.add(btnSelect);
        panel.add(btnUpdate);
        panel.add(btnDelete);
        panel.add(btnClear);
        return panel;
    }

    private void loadCategoryCombo() {
        try {
            cmbCategory.removeAllItems();
            categoryMap.clear();
            categoryMap.putAll(controller.getCategories());
            for (String name : categoryMap.keySet()) {
                cmbCategory.addItem(name);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "분류 불러오기 실패: " + e.getMessage());
        }
    }

    private void refreshBuilds() {
        try {
            buildModel.setRowCount(0);
            stepModel.setRowCount(0);

            String buildId = txtBuildId.getText().trim();
            String catName = (String) cmbCategory.getSelectedItem();
            String catId = categoryMap.get(catName);
            String title = txtTitle.getText().trim();
            String difficulty = (String) cmbDifficulty.getSelectedItem();
            String keySeq = txtKeySequence.getText().trim();
            String summary = txtSummary.getText().trim();
            boolean filterCategory = chkCategory.isSelected();

            ArrayList<TetrisBuild> list = controller.searchBuilds(
                    buildId, catId, title, difficulty, keySeq, summary, filterCategory
            );

            for (TetrisBuild b : list) {
                buildModel.addRow(new Object[]{
                        b.getBuildId(),
                        b.getCategoryId(),
                        b.getCategoryName(),
                        b.getTitle(),
                        b.getDifficulty(),
                        b.getKeySequence(),
                        b.getSummary()
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "빌드 조회 실패: " + e.getMessage());
        }
    }

    private void handleInsert() {
        String buildId = txtBuildId.getText().trim();
        String catName = (String) cmbCategory.getSelectedItem();
        String catId = categoryMap.get(catName);
        String title = txtTitle.getText().trim();
        String difficulty = (String) cmbDifficulty.getSelectedItem();
        String keySeq = txtKeySequence.getText().trim();
        String summary = txtSummary.getText().trim();

        if (buildId.isEmpty() || catId == null || title.isEmpty() || keySeq.isEmpty()) {
            JOptionPane.showMessageDialog(this, "빌드ID, 분류, 빌드명, 키 시퀀스를 입력하세요.");
            return;
        }

        try {
            TetrisBuild build = new TetrisBuild(buildId, catId, catName, title, difficulty, keySeq, summary, null);
            if (controller.addBuild(build)) {
                JOptionPane.showMessageDialog(this, "등록 완료");
                refreshBuilds();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "등록 실패");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "등록 오류: " + e.getMessage());
        }
    }

    private void handleUpdate() {
        String buildId = txtBuildId.getText().trim();
        if (buildId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "수정할 빌드를 선택하거나 빌드ID를 입력하세요.");
            return;
        }

        String catName = (String) cmbCategory.getSelectedItem();
        String catId = categoryMap.get(catName);
        String title = txtTitle.getText().trim();
        String difficulty = (String) cmbDifficulty.getSelectedItem();
        String keySeq = txtKeySequence.getText().trim();
        String summary = txtSummary.getText().trim();

        try {
            TetrisBuild build = new TetrisBuild(buildId, catId, catName, title, difficulty, keySeq, summary, null);
            if (controller.modifyBuild(build)) {
                JOptionPane.showMessageDialog(this, "수정 완료");
                refreshBuilds();
            } else {
                JOptionPane.showMessageDialog(this, "수정 실패 (해당 빌드ID가 있는지 확인하세요.)");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "수정 오류: " + e.getMessage());
        }
    }

    private void handleDelete() {
        String buildId = txtBuildId.getText().trim();
        if (buildId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "삭제할 빌드를 선택하거나 빌드ID를 입력하세요.");
            return;
        }

        int ans = JOptionPane.showConfirmDialog(this, buildId + " 빌드를 삭제할까요?", "삭제 확인", JOptionPane.YES_NO_OPTION);
        if (ans != JOptionPane.YES_OPTION) return;

        try {
            if (controller.removeBuild(buildId)) {
                JOptionPane.showMessageDialog(this, "삭제 완료");
                refreshBuilds();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "삭제 실패");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "삭제 오류: " + e.getMessage());
        }
    }

    private void selectRowToForm() {
        int row = buildTable.getSelectedRow();
        if (row < 0) return;

        try {
            String buildId = String.valueOf(buildModel.getValueAt(row, 0));
            txtBuildId.setText(buildId);
            cmbCategory.setSelectedItem(String.valueOf(buildModel.getValueAt(row, 2)));
            txtTitle.setText(String.valueOf(buildModel.getValueAt(row, 3)));
            cmbDifficulty.setSelectedItem(String.valueOf(buildModel.getValueAt(row, 4)));
            txtKeySequence.setText(String.valueOf(buildModel.getValueAt(row, 5)));
            Object summary = buildModel.getValueAt(row, 6);
            txtSummary.setText(summary != null ? summary.toString() : "");

            stepModel.setRowCount(0);
            for (String[] s : controller.getSteps(buildId)) {
                stepModel.addRow(s);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "상세 단계 조회 오류: " + e.getMessage());
        }
    }

    private void clearForm() {
        txtBuildId.setText("");
        if (cmbCategory.getItemCount() > 0) cmbCategory.setSelectedIndex(0);
        txtTitle.setText("");
        cmbDifficulty.setSelectedIndex(0);
        txtKeySequence.setText("");
        txtSummary.setText("");
        buildTable.clearSelection();
        stepModel.setRowCount(0);
    }
}