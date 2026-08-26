import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Zadanie 1 — Ankieta preferencji czytelniczych Łatwe
 * Utwórz aplikację AnkietaPreferencji , w której użytkownik:
 * • Wpisuje swoje imię i nazwisko w JTextField
 * • Wybiera ulubiony gatunek literacki za pomocą JRadioButton (minimum 5 gatunków: Fantasy,
 * Kryminał, Romans, Science-Fiction, Horror)
 * • Zatwierdza wybór przyciskiem JButton
 * Wynik (imię + wybrany gatunek) powinien być zapisywany do pliku tekstowego ankieta.txt. Dodaj przycisk
 * wczytujący ostatni wynik z pliku i przywracający odpowiedni stan przycisków radiowych. Obsłuż wyjątki
 * IOException.
 */

// Klasa glowna reprezentujaca okno ankiety preferencji czytelniczych
public class AnkietaPreferencji extends JFrame {
    // Definiowanie kontrolek oraz elementow skladowych interfejsu
    private final ButtonGroup grupaGatunkow = new ButtonGroup();
    private final List<JRadioButton> przyciskiRadiowe = new ArrayList<>();
    private final JLabel etykietaWyniku = new JLabel("Wybierz gatunek literacki:");
    private final JButton przyciskZatwierdz = new JButton("Zatwierdź");
    private final JButton przyciskWczytaj = new JButton("Wczytaj wynik");
    private final JTextField poleDane = new JTextField(20);
    private static final String NAZWA_PLIKU = "ankieta.txt";

    // Konstruktor konfigurujacy okno i rozmieszczajacy elementy
    public AnkietaPreferencji() {
        // Ustawienie parametrow poczatkowych ramki
        setTitle("Ankieta preferencji czytelniczych");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(420, 350);
        setLocationRelativeTo(null);

        String[] gatunki = {"Fantasy", "Kryminał", "Romans", "Science-Fiction", "Horror"};

        // Inicjalizacja panelu glownego o ukladzie pionowym
        JPanel panelGlowny = new JPanel();
        panelGlowny.setLayout(new BoxLayout(panelGlowny, BoxLayout.Y_AXIS));
        panelGlowny.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // Dodanie pola tekstowego wraz z etykieta opisujaca
        JLabel etykietaImie = new JLabel("Imię i nazwisko:");
        etykietaImie.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelGlowny.add(etykietaImie);
        panelGlowny.add(Box.createVerticalStrut(5));

        poleDane.setAlignmentX(Component.CENTER_ALIGNMENT);
        poleDane.setMaximumSize(new Dimension(300, 25));
        panelGlowny.add(poleDane);
        panelGlowny.add(Box.createVerticalStrut(15));

        JLabel etykietaPytanie = new JLabel("Wybierz ulubiony gatunek literacki:");
        etykietaPytanie.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelGlowny.add(etykietaPytanie);
        panelGlowny.add(Box.createVerticalStrut(10));

        // Dodanie panelu z przyciskami radiowymi gatunkow
        JPanel panelRadio = new JPanel();
        panelRadio.setLayout(new BoxLayout(panelRadio, BoxLayout.Y_AXIS));
        panelRadio.setOpaque(false);
        panelRadio.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelRadio.setBorder(BorderFactory.createEmptyBorder(0, 130, 0, 50));

        for (String gatunek : gatunki) {
            JRadioButton pr = new JRadioButton(gatunek);
            pr.setActionCommand(gatunek);
            grupaGatunkow.add(pr);
            przyciskiRadiowe.add(pr);
            panelRadio.add(pr);
            panelRadio.add(Box.createVerticalStrut(5));
        }

        panelGlowny.add(panelRadio);
        panelGlowny.add(Box.createVerticalStrut(10));

        etykietaWyniku.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelGlowny.add(etykietaWyniku);
        panelGlowny.add(Box.createVerticalStrut(10));

        // Dodanie panelu przyciskow akcji na samym dole
        JPanel panelPrzyciskow = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        panelPrzyciskow.setOpaque(false);
        panelPrzyciskow.add(przyciskZatwierdz);
        panelPrzyciskow.add(przyciskWczytaj);
        panelPrzyciskow.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelGlowny.add(panelPrzyciskow);

        add(panelGlowny);

        // Rejestracja sluchaczy zdarzen dla przyciskow akcji
        przyciskZatwierdz.addActionListener(e -> zapiszWynik());
        przyciskWczytaj.addActionListener(e -> wczytajWynik());
    }

    // Zapisywanie imienia oraz wybranego gatunku do pliku
    private void zapiszWynik() {
        String imie = poleDane.getText().trim();
        if (imie.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Podaj imię!", "Błąd", JOptionPane.ERROR_MESSAGE);
            return;
        }

        ButtonModel wybranyModel = grupaGatunkow.getSelection();
        if (wybranyModel == null) {
            JOptionPane.showMessageDialog(this, "Nie wybrano gatunku!", "Błąd", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String wybranyGatunek = wybranyModel.getActionCommand();
        etykietaWyniku.setText("Wybrano: " + wybranyGatunek);

        try (BufferedWriter zapisywacz = new BufferedWriter(new FileWriter(NAZWA_PLIKU))) {
            zapisywacz.write(imie + ";" + wybranyGatunek);
            JOptionPane.showMessageDialog(this, "Zapisano do pliku: " + NAZWA_PLIKU);
        } catch (IOException wyjatek) {
            JOptionPane.showMessageDialog(this, "Błąd zapisu: " + wyjatek.getMessage(), "Błąd", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Odczytywanie danych z pliku i przywracanie stanu
    private void wczytajWynik() {
        try (BufferedReader czytnik = new BufferedReader(new FileReader(NAZWA_PLIKU))) {
            String linia = czytnik.readLine();
            if (linia != null) {
                String[] czesci = linia.split(";");
                if (czesci.length == 2) {
                    poleDane.setText(czesci[0]);
                    for (JRadioButton pr : przyciskiRadiowe) {
                        if (pr.getActionCommand().equals(czesci[1])) {
                            pr.setSelected(true);
                            break;
                        }
                    }
                    etykietaWyniku.setText("Wczytano: " + czesci[0] + " wybrał(a) " + czesci[1]);
                }
            }
        } catch (FileNotFoundException wyjatek) {
            JOptionPane.showMessageDialog(this, "Plik nie istnieje.", "Info", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException wyjatek) {
            JOptionPane.showMessageDialog(this, "Błąd odczytu: " + wyjatek.getMessage(), "Błąd", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Uruchomienie watku graficznego aplikacji
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new AnkietaPreferencji().setVisible(true);
        });
    }
}
