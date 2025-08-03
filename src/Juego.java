import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class Juego extends JFrame implements ActionListener {
    private JButton[][] botones = new JButton[3][3];
    private char turno = 'X';
    private int puntosX = 0;
    private int puntosO = 0;
    private boolean contraIA = false;
    private boolean dificultadDificil = false;
    private Random random = new Random();

    private JLabel labelTurno;
    private JLabel labelPuntajeX;
    private JLabel labelPuntajeO;
    private JButton botonDificultad;

    public Juego() {
        setTitle("Tres en Raya con Puntajes");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(360, 540);
        setLayout(new BorderLayout());

        seleccionarModo();

        // Panel superior
        JPanel panelSuperior = new JPanel(new GridLayout(5, 1));
        JLabel titulo = new JLabel("🎮 Tres en Raya", SwingConstants.CENTER);
        titulo.setFont(new Font("Verdana", Font.BOLD, 18));
        titulo.setForeground(new Color(0, 102, 204));
        panelSuperior.add(titulo);

        labelTurno = new JLabel("Turno: Jugador X", SwingConstants.CENTER);
        labelPuntajeX = new JLabel("Puntaje X: 0", SwingConstants.CENTER);
        labelPuntajeO = new JLabel("Puntaje O: 0", SwingConstants.CENTER);

        panelSuperior.add(labelTurno);
        panelSuperior.add(labelPuntajeX);
        panelSuperior.add(labelPuntajeO);

        // Botón de dificultad (solo si es contra IA)
        botonDificultad = new JButton("Dificultad: Fácil");
        botonDificultad.setFocusPainted(false);
        botonDificultad.addActionListener(e -> {
            dificultadDificil = !dificultadDificil;
            botonDificultad.setText("Dificultad: " + (dificultadDificil ? "Difícil" : "Fácil"));
        });

        if (contraIA) panelSuperior.add(botonDificultad);

        add(panelSuperior, BorderLayout.NORTH);

        // Panel tablero
        JPanel panelTablero = new JPanel(new GridLayout(3, 3, 5, 5));
        panelTablero.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelTablero.setBackground(Color.LIGHT_GRAY);

        for (int fila = 0; fila < 3; fila++) {
            for (int col = 0; col < 3; col++) {
                botones[fila][col] = new JButton("");
                botones[fila][col].setFont(new Font("Arial", Font.BOLD, 40));
                botones[fila][col].setFocusPainted(false);
                botones[fila][col].setBackground(Color.WHITE);
                botones[fila][col].setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
                botones[fila][col].addActionListener(this);
                panelTablero.add(botones[fila][col]);
            }
        }

        add(panelTablero, BorderLayout.CENTER);

        // Botón reiniciar
        JButton botonReiniciar = new JButton("🔄 Reiniciar");
        botonReiniciar.setFont(new Font("Arial", Font.PLAIN, 16));
        botonReiniciar.setFocusPainted(false);
        botonReiniciar.addActionListener(e -> reiniciarJuego());
        add(botonReiniciar, BorderLayout.SOUTH);

        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        JButton boton = (JButton) e.getSource();
        if (!boton.getText().equals("")) return;

        boton.setText(String.valueOf(turno));
        aplicarEstilo(boton);

        if (verificarGanador()) {
            JOptionPane.showMessageDialog(this, "¡Jugador " + turno + " gana!");
            if (turno == 'X') puntosX++;
            else puntosO++;
            actualizarPuntajes();
            limpiarTablero();
            return;
        }

        if (esEmpate()) {
            JOptionPane.showMessageDialog(this, "¡Empate!");
            limpiarTablero();
            return;
        }

        turno = (turno == 'X') ? 'O' : 'X';
        labelTurno.setText("Turno: Jugador " + turno);

        if (contraIA && turno == 'O') {
            jugarIA();
        }
    }

    private void aplicarEstilo(JButton boton) {
        if (turno == 'X') {
            boton.setForeground(Color.BLUE);
            boton.setBackground(new Color(210, 230, 255));
        } else {
            boton.setForeground(Color.MAGENTA);
            boton.setBackground(new Color(255, 220, 240));
        }
    }

    private void seleccionarModo() {
        Object[] opciones = {"Jugador vs Jugador", "Jugador vs IA"};
        int seleccion = JOptionPane.showOptionDialog(
                null,
                "Selecciona el modo de juego:",
                "Modo de Juego",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]
        );
        contraIA = (seleccion == 1);
    }

    private void jugarIA() {
        Timer timer = new Timer(500, e -> {
            if (dificultadDificil) {
                // Estrategia simple: gana o bloquea
                if (!intentarGanarBloquear("O")) {
                    if (!intentarGanarBloquear("X")) {
                        moverAleatorio();
                    }
                }
            } else {
                moverAleatorio();
            }

            if (verificarGanador()) {
                JOptionPane.showMessageDialog(this, "¡Jugador O (IA) gana!");
                puntosO++;
                actualizarPuntajes();
                limpiarTablero();
                return;
            }

            if (esEmpate()) {
                JOptionPane.showMessageDialog(this, "¡Empate!");
                limpiarTablero();
                return;
            }

            turno = 'X';
            labelTurno.setText("Turno: Jugador " + turno);
        });
        timer.setRepeats(false);
        timer.start();
    }

    private boolean intentarGanarBloquear(String simbolo) {
        for (int i = 0; i < 3; i++) {
            // Filas
            if (revisarLinea(botones[i][0], botones[i][1], botones[i][2], simbolo)) return true;
            // Columnas
            if (revisarLinea(botones[0][i], botones[1][i], botones[2][i], simbolo)) return true;
        }
        // Diagonales
        if (revisarLinea(botones[0][0], botones[1][1], botones[2][2], simbolo)) return true;
        if (revisarLinea(botones[0][2], botones[1][1], botones[2][0], simbolo)) return true;
        return false;
    }

    private boolean revisarLinea(JButton b1, JButton b2, JButton b3, String simbolo) {
        JButton[] linea = {b1, b2, b3};
        int count = 0;
        JButton vacio = null;

        for (JButton b : linea) {
            if (b.getText().equals(simbolo)) count++;
            else if (b.getText().equals("")) vacio = b;
        }

        if (count == 2 && vacio != null) {
            vacio.setText("O");
            aplicarEstilo(vacio);
            return true;
        }
        return false;
    }

    private void moverAleatorio() {
        int fila, col;
        do {
            fila = random.nextInt(3);
            col = random.nextInt(3);
        } while (!botones[fila][col].getText().equals(""));

        botones[fila][col].setText("O");
        aplicarEstilo(botones[fila][col]);
    }

    private boolean verificarGanador() {
        for (int i = 0; i < 3; i++) {
            if (comparar(botones[i][0], botones[i][1], botones[i][2])) return true;
            if (comparar(botones[0][i], botones[1][i], botones[2][i])) return true;
        }
        return comparar(botones[0][0], botones[1][1], botones[2][2]) ||
               comparar(botones[0][2], botones[1][1], botones[2][0]);
    }

    private boolean comparar(JButton b1, JButton b2, JButton b3) {
        String t = String.valueOf(turno);
        return b1.getText().equals(t) && b2.getText().equals(t) && b3.getText().equals(t);
    }

    private boolean esEmpate() {
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                if (botones[i][j].getText().equals(""))
                    return false;
        return true;
    }

    private void limpiarTablero() {
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++) {
                botones[i][j].setText("");
                botones[i][j].setBackground(Color.WHITE);
            }
        turno = 'X';
        labelTurno.setText("Turno: Jugador " + turno);
    }

    private void reiniciarJuego() {
        puntosX = 0;
        puntosO = 0;
        actualizarPuntajes();
        limpiarTablero();
        seleccionarModo();
        if (contraIA && botonDificultad != null) {
            botonDificultad.setVisible(true);
        } else if (botonDificultad != null) {
            botonDificultad.setVisible(false);
        }
    }

    private void actualizarPuntajes() {
        labelPuntajeX.setText("Puntaje X: " + puntosX);
        labelPuntajeO.setText("Puntaje O: " + puntosO);
    }

    public static void main(String[] args) {
        new Juego();
    }
}
