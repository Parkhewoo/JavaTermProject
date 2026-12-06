package tetris.controller;

import tetris.domain.TetrisBuild;
import tetris.repository.BuildRepository;
import tetris.view.TetrisBuildView;

import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.Map;

public class TetrisController {

    private final BuildRepository repository = new BuildRepository();

    public Map<String, String> getCategories() throws Exception {
        return repository.selectCategories();
    }

    public ArrayList<TetrisBuild> getAllBuilds() throws Exception {
        return repository.selectAllBuilds();
    }

    public ArrayList<String[]> getSteps(String buildId) throws Exception {
        return repository.selectStepsByBuildId(buildId);
    }

    public boolean addBuild(TetrisBuild build) throws Exception {
        return repository.insertBuild(build) > 0;
    }

    public boolean modifyBuild(TetrisBuild build) throws Exception {
        return repository.updateBuild(build) > 0;
    }

    public boolean removeBuild(String buildId) throws Exception {
        return repository.deleteBuild(buildId) > 0;
    }

    public ArrayList<TetrisBuild> searchBuilds(String buildId, String categoryId, String title,
                                               String difficulty, String keySequence, String summary,
                                               boolean filterCategory) throws Exception {
        return repository.searchBuilds(buildId, categoryId, title, difficulty, keySequence, summary, filterCategory);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TetrisController controller = new TetrisController();
            new TetrisBuildView(controller).setVisible(true);
        });
    }
}