import javax.swing.*;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * Zadanie 1 — Ankieta preferencji czytelniczych
 * Utwórz aplikację AnkietaPreferencji , w której użytkownik:
 * • Wpisuje swoje imię i nazwisko w JTextField
 * • Wybiera ulubiony gatunek literacki za pomocą JRadioButton (minimum 5 gatunków: Fantasy,
 * Kryminał, Romans, Science-Fiction, Horror)
 * • Zatwierdza wybór przyciskiem JButton
 * Wynik (imię + wybrany gatunek) powinien być zapisywany do pliku tekstowego ankieta.txt. Dodaj przycisk
 * wczytujący ostatni wynik z pliku i przywracający odpowiedni stan przycisków radiowych. Obsłuż wyjątki
 * IOException.
 */

public class AnkietaPreferencji extends JFrame {
    // Grupa przycisków radiowych zapewniająca wzajemne wykluczanie wyboru
    private final ButtonGroup buttonGroup = new ButtonGroup();
    // Lista przechowująca przyciski radiowe dla ułatwienia operacji na nich
    private final List<JRadioButton> radioButtons = new ArrayList<>();
    // Etykieta wyświetlająca wynik wyboru użytkownika
    private final JLabel resultLabel = new JLabel("Ulubiony gatunek literacki:");
    // Przycisk zatwierdzający wybór i zapisujący wynik do pliku
    private final JButton submitButton = new JButton("Zatwierdź");
    // Przycisk wczytujący poprzednio zapisany wynik z pliku
    private final JButton wczytajButton = new JButton("Wczytaj wynik");
    // Pole tekstowe do wpisania imienia użytkownika
    private final JTextField nameField = new JTextField(5);
    private final JTextField surnameField = new JTextField(5);
    // Nazwa pliku, do którego zapisywane są wyniki ankiety
    private static final String FILE_NAME = "ankieta.txt";


    public AnkietaPreferencji() {
        setTitle("Ankieta preferencji czytelniczych");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(420, 320);
        //setResizable(false);
        setLocationRelativeTo(null);

        String[] gatunki = {"Fantasy", "Kryminał", "Romans", "Science-Fiction", "Horror"};

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        panel.add(new JLabel("Imię:"));
        panel.add(nameField);
        panel.add(new JLabel("Nazwisko:"));
        panel.add(surnameField);
        //panel.add(Box.createVerticalStrut(10));
        panel.add(new JLabel("Wybierz ulubiony gatunek literacki:"));

        // Dynamiczne tworzenie przycisków radiowych i dodawanie ich do grupy oraz panelu
        for(String gatunek : gatunki) {
            JRadioButton radioButton = new JRadioButton(gatunek);
            radioButton.setActionCommand(gatunek);
            buttonGroup.add(radioButton);
            radioButtons.add(radioButton);
            panel.add(radioButton);
        };

        panel.add(Box.createVerticalStrut(10));
        panel.add(resultLabel);
        panel.add(Box.createVerticalStrut(5));

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(submitButton);
        buttonPanel.add(wczytajButton);
        panel.add(buttonPanel);

        add(panel);

        submitButton.addActionListener(e -> {
            String name = nameField.getText();
            String surname = surnameField.getText();
            if (name.isEmpty() || surname.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Podaj imię i nazwisko!",
                        "Błąd", JOptionPane.ERROR_MESSAGE);
                return;
            }
            ButtonModel buttonModel = buttonGroup.getSelection();
            if (buttonModel == null) {
                JOptionPane.showMessageDialog(this, "Wybierz ulubiony gatunek literacki!",
                        "Błąd", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String resGatunek = buttonModel.getActionCommand();
            resultLabel.setText("Wybrano: " + resGatunek);

            try (BufferedWriter zapisywaczx = new BufferedWriter(new FileWriter(FILE_NAME))) {
                zapisywaczx.write(name + " " + surname + " - " + resGatunek);
                JOptionPane.showMessageDialog(this, "Wynik zapisany do pliku: " + FILE_NAME,
                        "Sukces", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Błąd podczas zapisu do pliku: " + ex.getMessage(),
                        "Błąd", JOptionPane.ERROR_MESSAGE);
            }
        });

        wczytajButton.addActionListener(e -> {
            try (BufferedReader czytnik = new BufferedReader(new FileReader(FILE_NAME))) {
                String line = czytnik.readLine();
                if (line != null) {
                    String[] parts = line.split(" - ");
                    if (parts.length == 2) {
//                        String[] nameParts = parts[0].split(" ");
//                        if (nameParts.length >= 2) {
//                            nameField.setText(nameParts[0]);
//                            surnameField.setText(nameParts[1]);
//                        }
                       // String gatunek = parts[1];
                        nameField.setText(parts[0]);
                        for (JRadioButton radioButton : radioButtons) {
                            if (radioButton.getActionCommand().equals(parts[1])) {
                                radioButton.setSelected(true);
                                break;
                            }
                        }
                        resultLabel.setText("Wczytano: " + parts[0] + " - " + parts[1]);
                    }
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Błąd podczas wczytywania z pliku: " + ex.getMessage(),
                        "Błąd", JOptionPane.ERROR_MESSAGE);

            }
        });

    }

    public static void main(String[] args) {
        // Standardowe wywołanie konstruktora okna aplikacji i ustawienie jego widoczności
        // SwingUtilities.invokeLater(() -> {
            AnkietaPreferencji ankieta = new AnkietaPreferencji();
            ankieta.setVisible(true);
        // });

    }
}
