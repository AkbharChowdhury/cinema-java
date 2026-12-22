import enums.MovieTable;

import java.awt.BorderLayout;
import java.awt.Checkbox;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.WindowConstants;

import models.ButtonFactory;
import models.Genre;
import models.GenreSelectionUtils;
import models.Messages;
import models.MovieFormValidator;
import models.PanelFactory;


public class EditMovieForm extends JFrame {
    private final MainMenu mainMenu;
    private final int MOVIE_ID;
    private final MovieDatabase db;
    private final List<String> initialSelectedGenres;
    private final String MOVIE_TITLE;
    private final List<Genre> genres;
    private final JTextField txtTitle = new JTextField(40);
    private final JButton btnUpdateMovie = ButtonFactory.createButton("Update Movie", _ -> updateMovieAction());
    private final JButton btnUndoGenre = ButtonFactory.createButton("Undo Genre", _ -> undoGenreSelection());
    private final JButton btnUndoTitle;
    private final List<Checkbox> genreCheckboxes;

    private List<Checkbox> createGenreCheckboxes() {
        return genres.stream()
                .map(this::createCheckbox)
                .toList();
    }

    private Checkbox createCheckbox(Genre genre) {
        Checkbox checkbox = new Checkbox(genre.name());
        checkbox.setState(initialSelectedGenres.contains(genre.name()));
        return checkbox;

    }

    public EditMovieForm(MainMenu mainMenuForm, int movieId) {
        mainMenu = mainMenuForm;
        db = MovieDatabase.getInstance();
        genres = db.fetchAllGenres();

        MOVIE_ID = movieId;
        MOVIE_TITLE = db.fetchMovieTitle(MOVIE_ID).orElse("Movie title not found");
        btnUndoTitle = ButtonFactory.createButton("Undo title", _ -> txtTitle.setText(MOVIE_TITLE));

        initialSelectedGenres = List.copyOf(db.fetchMovieGenres(MOVIE_ID));
        txtTitle.setText(MOVIE_TITLE);

        JPanel panel = new JPanel();

        JPanel top = PanelFactory.leftFlowPanelWithPadding();
        JPanel middle = new JPanel();
        JPanel bottom = new JPanel();

        panel.setLayout(new BorderLayout());

        top.add(new JLabel("Movie"));
        top.add(txtTitle);
        top.add(btnUndoTitle);
        top.add(btnUndoGenre);

        middle.setLayout(new GridLayout(genres.size(), 2));
        bottom.add(btnUpdateMovie);

        genreCheckboxes = createGenreCheckboxes();
        genreCheckboxes.forEach(middle::add);

        panel.add(top, BorderLayout.NORTH);
        panel.add(middle, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        setContentPane(panel);

        configureWindow();
        configureToolTips();
        displayInitialSelectedGenres();

    }

    private void configureToolTips() {
        btnUpdateMovie.setToolTipText("Save changes to the movie");
        btnUndoGenre.setToolTipText("Undo changes to genres");
        btnUndoTitle.setToolTipText("Undo changes to the title");

    }

    private void configureWindow() {
        setTitle("Edit Movie");
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setSize(800, 400);
    }

    private void undoGenreSelection() {
        resetGenreSelection();
        displayInitialSelectedGenres();
    }

    private void resetGenreSelection() {
        genreCheckboxes.forEach(cb -> cb.setState(false));
    }

    private void displayInitialSelectedGenres() {
        genreCheckboxes.forEach(checkbox ->
                checkbox.setState(initialSelectedGenres.contains(checkbox.getLabel()))
        );
    }

    private void updateMovieAction() {
        if (!MovieFormValidator.validateForm(txtTitle, genreCheckboxes))
            return;
        updateMovie();
    }


    private void updateMovie() {

        db.updateMovieTitle(txtTitle.getText().trim(), MOVIE_ID);

        var params = new DeleteMovieParams(MovieTable.MOVIE_GENRES, MOVIE_ID, db);
        MovieSchema.deleteMovie(params);
        List<Genre> selectedGenres = GenreSelectionUtils.getSelectedGenres(genreCheckboxes, genres);
        List<Integer> selectedGenreIds = GenreSelectionUtils.getSelectedGenreIds(selectedGenres);
        db.addGenresToMovie(MOVIE_ID, selectedGenreIds);
        Messages.message.accept("Movie updated");
        WindowUtils.openMainMenu(this, mainMenu);
    }

    void main() {
        new EditMovieForm(mainMenu, 0);
    }
}

